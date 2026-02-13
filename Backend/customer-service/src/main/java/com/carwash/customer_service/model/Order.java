package com.carwash.customer_service.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Order {


    private Long orderID;

    private String customerUsername;

    private String washerUsername;

    private Long carID;


    private Plan washPlan;

    private OrderStatus status; // Use Enum for status

    private LocalDateTime scheduledDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    private List<AddOn> addOns;

    @Column(precision = 6, scale = 2)
    private BigDecimal totalPayment;

    @NotNull
    private String location;



    public double getTotalPayment() {
        double payment=washPlan.getPrice();
        for(AddOn add:addOns)
        {
            payment+=add.getPrice();
        }
        return payment;
    }
}
