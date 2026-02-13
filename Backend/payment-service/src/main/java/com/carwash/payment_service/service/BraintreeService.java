package com.carwash.payment_service.service;

import com.braintreegateway.*;
import com.carwash.payment_service.dao.PaymentDAO;
import com.carwash.payment_service.config.*;
import com.carwash.payment_service.exception.ReceiptGenerationException;
import com.carwash.payment_service.model.*;
import com.carwash.payment_service.model.AddOn;
import com.carwash.payment_service.model.Plan;
import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.*;
import com.carwash.payment_service.exception.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiConsumer;

@Service
public class BraintreeService {

    @Autowired
    BraintreeGateway braintreeGateway;

    @Autowired
    OrderServiceClient orderServiceClient;

    @Autowired
    PlanClient planClient;

    @Autowired
    private PaymentDAO paymentDAO;

    private Order order;
    Plan plan;
    Result<Transaction> result;

    public String generateClientToken() {
        try {
            return braintreeGateway.clientToken().generate();
        } catch (Exception e) {
            throw new PaymentProcessingException("Failed to generate client token", e);
        }
    }

    public Result<Transaction> processPayment(String paymentMethodNonce, Long orderId) {
        try {
            order = getOrderById(orderId);
            if (order == null) throw new ResourceFetchException("Order not found with ID: " + orderId);

            plan = getPlanById(order.getWashPlan().getId());
            if (plan == null) throw new ResourceFetchException("Plan not found for order ID: " + orderId);

            BigDecimal amount = BigDecimal.valueOf(order.getTotalPayment()).setScale(2, RoundingMode.HALF_UP);

            TransactionRequest request = new TransactionRequest()
                    .amount(amount)
                    .paymentMethodNonce(paymentMethodNonce)
                    .options().submitForSettlement(true).done();

           result = braintreeGateway.transaction().sale(request);

            if (result.isSuccess()) {
                Transaction tx = result.getTarget();

                // Save payment record
                PaymentRecord record = PaymentRecord.builder()
                        .orderId(orderId)
                        .transactionId(tx.getId())
                        .amount(tx.getAmount())
                        .status("SUCCESS")
                        .paymentMethod(tx.getPaymentInstrumentType())
                        .customerUsername(order.getCustomerUsername())
                        .paidAt(tx.getCreatedAt().getTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                        .build();

                paymentDAO.save(record);
                orderServiceClient.updateOrderStatus(order.getOrderID(), OrderStatus.PAID).getBody();
            } else {

                Transaction tx = result.getTarget();
                PaymentRecord record = PaymentRecord.builder()
                        .orderId(orderId)
                        .transactionId(tx.getId())
                        .amount(tx.getAmount())
                        .status("FAILED")
                        .paymentMethod(tx.getPaymentInstrumentType())
                        .customerUsername(order.getCustomerUsername())
                        .paidAt(tx.getCreatedAt().getTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                        .build();
                paymentDAO.save(record);
                orderServiceClient.updateOrderStatus(order.getOrderID(), OrderStatus.FAILED).getBody();
            }

            return result;

        } catch (Exception e) {
            Transaction tx = result.getTarget();
            PaymentRecord record = PaymentRecord.builder()
                    .orderId(orderId)
                    .transactionId(tx.getId())
                    .amount(tx.getAmount())
                    .status("FAILED")
                    .paymentMethod(tx.getPaymentInstrumentType())
                    .customerUsername(order.getCustomerUsername())
                    .paidAt(tx.getCreatedAt().getTime().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                    .build();
            paymentDAO.save(record);
            orderServiceClient.updateOrderStatus(orderId, OrderStatus.FAILED);
            throw new PaymentProcessingException("Failed to process payment", e);
        }
    }


    public Order getOrderById(long id) {
        try {
            return orderServiceClient.getByOrderId(id).getBody();
        } catch (Exception e) {
            throw new ResourceFetchException("Failed to fetch order with ID: " + id);
        }
    }

    public Plan getPlanById(long id) {
        try {
            return planClient.getByPlanId(id).getBody();
        } catch (Exception e) {
            throw new ResourceFetchException("Failed to fetch plan with ID: " + id);
        }
    }

    public String generateReceipt(Transaction transaction, Long orderId) {
        try {
            Order order = getOrderById(orderId);
            if (order == null) {
                throw new ResourceFetchException("Order not found for receipt generation");
            }

            StringBuilder receipt = new StringBuilder();
            receipt.append("===== Car Wash Payment Receipt =====\n")
                    .append("Order ID                    : ").append(order.getOrderID()).append("\n")
                    .append("Car ID                      : ").append(order.getCarID()).append("\n")
                    .append("Customer Username           : ").append(order.getCustomerUsername()).append("\n")
                    .append("Washer Username             : ").append(order.getWasherUsername()).append("\n");

            if (order.getWashPlan() != null) {
                receipt.append("Plan Name                   : ").append(plan.getPlanName()).append("\n")
                        .append("Plan Price                  : $").append(plan.getPrice()).append("\n")
                        .append("Plan description            : ").append(plan.getDescription()).append("\n");
            }

            if (order.getAddOns() != null) {
                int c=1;
                for (AddOn add : order.getAddOns()) {
                    receipt.append(c+". AddOn Name               : ").append(add.getName()).append("\n")
                            .append("   AddOn Price              : $").append(add.getPrice()).append("\n")
                            .append("   AddOn description        : ").append(add.getDescription()).append("\n");
                    c++;
                }
            }

            receipt.append("Scheduled Date              : ").append(order.getScheduledDate()).append("\n")
                    .append("Transaction ID              : ").append(transaction.getId()).append("\n")
                    .append("Amount Paid                 : $").append(transaction.getAmount()).append("\n")
                    .append("Status                      : ").append(transaction.getStatus()).append("\n")
                    .append("Paid At                     : ").append(transaction.getCreatedAt().getTime()).append("\n")
                    .append("====================================\n");

            return receipt.toString();
        } catch (Exception e) {
            throw new ReceiptGenerationException("Failed to generate receipt");
        }
    }

    public byte[] generateReceiptPdfAsByteArray(Long orderId) {
        try {
            PaymentRecord record = paymentDAO.findByOrderId(orderId)
                    .orElseThrow(() -> new ReceiptGenerationException("No payment record found for order ID: " + orderId));

            Order order = getOrderById(orderId);
            if (order == null) throw new ResourceFetchException("Order not found for receipt generation");

            // Create PDF in-memory
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12);

            document.add(new Paragraph("Car Wash Payment Receipt", titleFont));
            document.add(new Paragraph("Generated on: " + LocalDateTime.now()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            BiConsumer<String, String> addRow = (label, value) -> {
                table.addCell(new PdfPCell(new Phrase(label, headerFont)));
                table.addCell(new PdfPCell(new Phrase(value, normalFont)));
            };

            addRow.accept("Order ID", String.valueOf(order.getOrderID()));
            addRow.accept("Car ID", String.valueOf(order.getCarID()));
            addRow.accept("Customer Username", order.getCustomerUsername());
            addRow.accept("Washer Username", order.getWasherUsername() != null ? order.getWasherUsername() : "Not Assigned");

            if (order.getWashPlan() != null) {
                addRow.accept("Plan Name", order.getWashPlan().getPlanName());
                addRow.accept("Plan Price", "$" + order.getWashPlan().getPrice());
                addRow.accept("Plan Description", order.getWashPlan().getDescription());
            }

            if (order.getAddOns() != null) {
                int c = 1;
                for (AddOn add : order.getAddOns()) {
                    addRow.accept(c + ". AddOn Name", add.getName());
                    addRow.accept("    AddOn Price", "$" + add.getPrice());
                    addRow.accept("    AddOn Description", add.getDescription());
                    c++;
                }
            }

            addRow.accept("Scheduled Date", String.valueOf(order.getScheduledDate()));
            addRow.accept("Transaction ID", record.getTransactionId());
            addRow.accept("Amount Paid", "$" + record.getAmount());
            addRow.accept("Status", record.getStatus());
            addRow.accept("Paid At", record.getPaidAt().toString());

            document.add(table);
            document.add(new Paragraph("Thank you for choosing i-Transform Car Wash!", normalFont));
            document.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new ReceiptGenerationException("Failed to generate PDF receipt");
        }
    }


    public List<PaymentRecord> getAllPayment() {
        return paymentDAO.findAll();
    }
}
