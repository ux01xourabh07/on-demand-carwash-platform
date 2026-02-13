package com.carwash.car_service.model;

import com.carwash.car_service.dto.CarDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long carID;

    private String brand;
    private String model;
    @Column(unique = true)
    private String licensePlate;

    private String color;

    @Lob
    private String image;

    private String customerUsername;

    public Car(CarDTO carDTO) {
        this.brand = carDTO.brand;
        this.model = carDTO.model;
        this.licensePlate = carDTO.licensePlate;
        this.color = carDTO.color;
        this.image = carDTO.image;
        this.customerUsername=carDTO.getCustomerUsername();
    }

}
