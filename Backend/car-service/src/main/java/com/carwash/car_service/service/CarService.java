package com.carwash.car_service.service;

import com.carwash.car_service.dto.CarDTO;
import com.carwash.car_service.model.Car;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface CarService {
    Car addCar(Car car);
    List<Car> getAllCarsByCustomerUsername(String username);
    Optional<Car> getCarByCustomerUsernameAndCarID(String customerUsername, Long carID);
    Car updateCarByCustomerUsernameAndCarID(Long carID, String customerUsername, CarDTO carDTO);
    void deleteCarByCustomerUsernameAndCarID(Long carID, String customerUsername );

    List<Car> getAllCars();
}
