package com.carwash.order_service.model;


import com.carwash.order_service.dto.OrderDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderID;

    private String customerUsername;

    private String washerUsername;

    private Long carID;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan washPlan;

    @Enumerated(EnumType.STRING)
    private OrderStatus status; // Use Enum for status

    private LocalDateTime scheduledDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToMany
    @JoinTable(
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "addon_id")
    )
    private List<AddOn> addOns;

    @Column(precision = 6, scale = 2)
    private BigDecimal totalPayment;

    @NotNull
    private String location;


    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Order(OrderDTO dto, Plan washPlan, List<AddOn> addOns) {
        this.customerUsername = dto.getCustomerUsername();
        this.washerUsername = dto.getWasherUsername();
        this.carID=dto.getCarID();
        this.washPlan = washPlan;
        this.addOns=addOns;
        this.status = dto.getStatus() != null ? dto.getStatus() : OrderStatus.PENDING;
        this.scheduledDate = dto.getScheduledDate();
        this.totalPayment= BigDecimal.valueOf(getTotalPayment());
        this.location= dto.getLocation();
    }

    public double getTotalPayment() {
        double payment=washPlan.getPrice();
        for(AddOn add:addOns)
        {
            payment+=add.getPrice();
        }
        return payment;
    }
}
