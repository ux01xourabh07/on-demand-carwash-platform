package com.carwash.customer_service.model;

import com.carwash.customer_service.dto.CarDTO;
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



    public Car(CarDTO carDTO) {
        this.brand = carDTO.brand;
        this.model = carDTO.model;
        this.licensePlate = carDTO.licensePlate;
        this.color = carDTO.color;
        this.image = carDTO.image;
        this.customerUsername= carDTO.getCustomerUsername();
    }

}
