package com.carwash.admin_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRecord {

    private Long id;

    private Long orderId;
    private String transactionId;
    private BigDecimal amount;
    private String status;
    private String paymentMethod;
    private String customerUsername;
    private LocalDateTime paidAt;
}
