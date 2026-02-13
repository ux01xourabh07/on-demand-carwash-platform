package com.carwash.washer_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car
{
    private Long carID;

    private String brand;
    private String model;
    private String licensePlate;

    private String color;

    private String image;

    private String customerUsername;

}
