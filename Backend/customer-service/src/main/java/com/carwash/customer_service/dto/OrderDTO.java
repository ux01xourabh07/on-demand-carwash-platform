package com.carwash.customer_service.dto;

import com.carwash.customer_service.model.OrderStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {

    @NotNull
    private String customerUsername;

    private String washerUsername;

    @NotNull
    private Long carID;

    @NotNull
    private Long packageID;

    private List<Long> addOnIDs;

    private OrderStatus status;

    @Future(message = "Scheduled date must be in the future")
    private LocalDateTime scheduledDate;

    @NotNull
    private String location;

}
