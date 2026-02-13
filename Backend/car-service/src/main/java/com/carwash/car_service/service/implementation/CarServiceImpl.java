package com.carwash.car_service.service.implementation;

import com.carwash.car_service.dto.CarDTO;
import com.carwash.car_service.exception.*;
import com.carwash.car_service.model.Car;
import com.carwash.car_service.repository.CarDAO;
import com.carwash.car_service.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class CarServiceImpl implements CarService {

    @Autowired
    public CarDAO carRepository;

    @Override
    public Car addCar(Car car) {
        try {
            return carRepository.save(car);
        } catch (Exception e) {
            throw new CarOperationException("Failed to add car", e);
        }
    }

    @Override
    public List<Car> getAllCarsByCustomerUsername(String username) {
        return carRepository.findAllByCustomerUsername(username);
    }

    @Override
    public Optional<Car> getCarByCustomerUsernameAndCarID(String customerUsername, Long carID){
        return carRepository.findByCustomerUsernameAndCarID(customerUsername,carID);
    }


    @Override
    public Car updateCarByCustomerUsernameAndCarID(Long carId, String customerUsername, CarDTO carDTO) {
        Car car = carRepository.findByCarIDAndCustomerUsernameAndLicensePlate(carId, customerUsername,carDTO.licensePlate)
                .orElseThrow(() -> new CarNotFoundException("Car not found with Car ID: " + carId + " for customer Username: " + customerUsername));
        car.setBrand(carDTO.getBrand());
        car.setModel(carDTO.getModel());
        car.setColor(carDTO.getColor());
        car.setImage(carDTO.getImage());
        return carRepository.save(car);
    }

    @Override
    public void deleteCarByCustomerUsernameAndCarID(Long carID, String customerUsername) {
        Car car = carRepository.findByCarIDAndCustomerUsername(carID, customerUsername)
                .orElseThrow(() -> new CarNotFoundException("Car not found with ID: " + carID + " for customer ID: " + customerUsername));
        carRepository.delete(car);
    }

    @Override
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }
}
