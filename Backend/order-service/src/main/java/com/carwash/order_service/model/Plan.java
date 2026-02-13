package com.carwash.order_service.model;


import com.carwash.order_service.dto.PlanDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "plans")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String planName;
    private String description;
    private Double price;
    private String createdBy; // Admin

    private boolean active=true;

    // Inside Plan.java

    public Plan(PlanDTO dto) {
        this.planName = dto.getPlanName();
        this.description = dto.getDescription();
        this.price = dto.getPrice();
        this.createdBy = dto.getCreatedBy();
    }
}
