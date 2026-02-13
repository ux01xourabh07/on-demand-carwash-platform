package com.carwash.customer_service.model;


import com.carwash.customer_service.dto.PlanDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Plan {


    private Long id;

    private String planName;
    private String description;
    private Double price;
    private String createdBy;


    public Plan(PlanDTO dto) {
        this.planName = dto.getPlanName();
        this.description = dto.getDescription();
        this.price = dto.getPrice();
        this.createdBy = dto.getCreatedBy();
    }

}
