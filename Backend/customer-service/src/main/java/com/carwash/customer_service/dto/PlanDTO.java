package com.carwash.customer_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanDTO {

    private Long id;

    @NotBlank
    private String planName;

    @NotBlank
    private String description;

    @NotNull
    @Positive
    private Double price;


    private String createdBy;
}
