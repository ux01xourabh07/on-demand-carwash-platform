package com.carwash.payment_service.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddOn
{

    private Long id;
    private String name;
    private String description;
    private double price;
    private boolean isActive;
}
