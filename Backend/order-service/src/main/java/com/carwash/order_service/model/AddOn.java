package com.carwash.order_service.model;

import com.carwash.order_service.dto.AddOnDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddOn
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private double price;
    private boolean active=true;

    public AddOn(AddOnDTO addOn)
    {
        this.id= addOn.getId();
        this.name=addOn.getName();
        this.description=addOn.getDescription();
        this.price=addOn.getPrice();
    }
}
