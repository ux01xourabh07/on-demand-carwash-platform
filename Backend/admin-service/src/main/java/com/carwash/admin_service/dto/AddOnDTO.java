package com.carwash.admin_service.dto;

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

}
