package com.carwash.payment_service.service;

import com.braintreegateway.*;
import com.carwash.payment_service.config.OrderServiceClient;
import com.carwash.payment_service.config.PlanClient;
import com.carwash.payment_service.exception.PaymentProcessingException;
import com.carwash.payment_service.exception.ReceiptGenerationException;
import com.carwash.payment_service.model.AddOn;
import com.carwash.payment_service.model.Order;
import com.carwash.payment_service.model.OrderStatus;
import com.carwash.payment_service.model.Plan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BraintreeServiceTest {

    private BraintreeService service;
    private BraintreeGateway gateway;
    private OrderServiceClient orderClient;
    private PlanClient planClient;

    @BeforeEach
    void setUp() {
        service = new BraintreeService();
        gateway = mock(BraintreeGateway.class);
        orderClient = mock(OrderServiceClient.class);
        planClient = mock(PlanClient.class);

        service.braintreeGateway = gateway;
        service.orderServiceClient = orderClient;
        service.planClient = planClient;
    }

    @Test
    void testGenerateClientToken() {
        ClientTokenGateway tokenGateway = mock(ClientTokenGateway.class);
        when(gateway.clientToken()).thenReturn(tokenGateway);
        when(tokenGateway.generate()).thenReturn("mock-token");

        String token = service.generateClientToken();
        assertEquals("mock-token", token);
    }


    void testProcessPaymentSuccess() {
        Order order = new Order();
        order.setOrderID(1L);
        order.setTotalPayment(BigDecimal.valueOf(599.0));
        Plan plan = new Plan();
        plan.setId(101L);
        plan.setPrice(499.0);
        order.setWashPlan(plan);

        Result<Transaction> result = mock(Result.class);
        when(result.isSuccess()).thenReturn(true);
        when(result.getTarget()).thenReturn(mock(Transaction.class));

        TransactionGateway txGateway = mock(TransactionGateway.class);
        when(gateway.transaction()).thenReturn(txGateway);
        when(txGateway.sale(any(TransactionRequest.class))).thenReturn(result);

        when(orderClient.getByOrderId(1L)).thenReturn(ResponseEntity.ok(order));
        when(planClient.getByPlanId(101L)).thenReturn(ResponseEntity.ok(plan));
        when(orderClient.updateOrderStatus(1L, OrderStatus.PAID)).thenReturn(ResponseEntity.ok(true));

        Result<Transaction> response = service.processPayment("fake-valid-nonce", 1L);
        assertTrue(response.isSuccess());
    }

    @Test
    void testProcessPaymentFailure() {
        Order order = new Order();
        order.setOrderID(1L);
        order.setTotalPayment(BigDecimal.valueOf(599.0));
        Plan plan = new Plan();
        plan.setId(101L);
        plan.setPrice(499.0);
        order.setWashPlan(plan);

        when(orderClient.getByOrderId(1L)).thenReturn(ResponseEntity.ok(order));
        when(planClient.getByPlanId(101L)).thenReturn(ResponseEntity.ok(plan));
        when(orderClient.updateOrderStatus(1L, OrderStatus.FAILED)).thenReturn(ResponseEntity.ok(true));

        TransactionGateway txGateway = mock(TransactionGateway.class);
        when(gateway.transaction()).thenReturn(txGateway);
        when(txGateway.sale(any(TransactionRequest.class))).thenThrow(new RuntimeException("Payment error"));

        assertThrows(PaymentProcessingException.class, () -> service.processPayment("nonce", 1L));
    }

    @Test
    void testGenerateReceiptSuccess() {
        Order order = new Order();
        order.setOrderID(1L);
        order.setCarID(101L);
        order.setCustomerUsername("gourav123");
        order.setWasherUsername("washer01");
        order.setScheduledDate(LocalDateTime.now());
        order.setAddOns(List.of(new AddOn(1L,"Perfume", "Fresh scent", 50.0,true)));

        Plan plan = new Plan();
        plan.setPlanName("Premium");
        plan.setPrice(499.0);
        plan.setDescription("Full interior + exterior");

        Transaction tx = mock(Transaction.class);
        when(tx.getId()).thenReturn("txn123");
        when(tx.getAmount()).thenReturn(BigDecimal.valueOf(549.0));
        when(tx.getStatus()).thenReturn(Transaction.Status.SETTLED);
        when(tx.getCreatedAt()).thenReturn(new java.util.GregorianCalendar());

        service.plan = plan;
        service = spy(service);
        doReturn(order).when(service).getOrderById(1L);
        doNothing().when(service).generatePdfReceipt(any(), any(), any());

        String receipt = service.generateReceipt(tx, 1L);
        assertTrue(receipt.contains("Order ID"));
        assertTrue(receipt.contains("Download PDF"));
    }

    @Test
    void testGenerateReceiptFailure() {
        Transaction tx = mock(Transaction.class);
        BraintreeService spyService = spy(service);
        doThrow(new RuntimeException("fail")).when(spyService).getOrderById(1L);

        assertThrows(ReceiptGenerationException.class, () -> spyService.generateReceipt(tx, 1L));
    }
}
