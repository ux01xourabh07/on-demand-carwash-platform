package com.carwash.order_service.dto;

import com.carwash.order_service.model.AddOn;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddOnDTO
{
    public Long id;
    public String name;
    public String description;
    public double price;

    public AddOnDTO(AddOn addOn)
    {
        this.id= addOn.getId();
        this.name=addOn.getName();
        this.description=addOn.getDescription();
        this.price=addOn.getPrice();
    }
}
