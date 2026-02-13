package com.carwash.car_service.controller;

import com.carwash.car_service.dto.CarDTO;
import com.carwash.car_service.model.Car;
import com.carwash.car_service.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/")
@Tag(name = "Car Controller", description = "Operations related to car management")
public class CarController {

    @Autowired
    private CarService carService;

    @Operation(summary = "Add a new car", description = "Adds a new car to the system using the provided car details.")
    @PostMapping("/add")
    public ResponseEntity<Car> addCar(@RequestBody CarDTO carDTO) {
        Car car = new Car(carDTO);
        return new ResponseEntity<>(carService.addCar(car), HttpStatus.OK);
    }

    @Operation(summary = "Get all cars", description = "Retrieves a list of all cars in the system.")
    @GetMapping("/get/all")
    public ResponseEntity<List<Car>> getAllCars() {
        List<Car> cars = carService.getAllCars();
        return cars.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(cars);
    }

    @Operation(summary = "Get all cars by customer Username", description = "Retrieves all cars associated with a specific customer.")
    @GetMapping("/get/customer/{customerUsername}/all")
    public ResponseEntity<List<Car>> getAllCarsByCustomerUsername(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername) {
        List<Car> cars = carService.getAllCarsByCustomerUsername(customerUsername);
        return cars.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(cars);
    }

    @Operation(summary = "Get a specific car by customer Username and car ID", description = "Retrieves a specific car for a given customer.")
    @GetMapping("/get/customer/{customerUsername}/car/{carID}")
    public ResponseEntity<Optional<Car>> getCarsByCustomerUsernameAndCarID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername ,
            @Parameter(description = "ID of the car") @PathVariable long carID) {
        Optional<Car> car = carService.getCarByCustomerUsernameAndCarID(customerUsername , carID);
        return car.isPresent() ? ResponseEntity.ok(car) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Update a car", description = "Updates the details of a specific car for a given customer.")
    @PutMapping("/edit/customer/{customerUsername}/car/{carID}")
    public ResponseEntity<Car> updateCarByCustomerUsernameAndCarID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
            @Parameter(description = "ID of the car") @PathVariable long carID,
            @RequestBody CarDTO carDTO) {
        Car updatedCar = carService.updateCarByCustomerUsernameAndCarID(carID, customerUsername, carDTO);
        return ResponseEntity.ok(updatedCar);
    }

    @Operation(summary = "Delete a car", description = "Deletes a specific car for a given customer.")
    @DeleteMapping("/delete/customer/{customerUsername}/car/{carID}")
    public ResponseEntity<Void> deleteCar(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
            @Parameter(description = "ID of the car") @PathVariable long carID) {
        carService.deleteCarByCustomerUsernameAndCarID(carID,customerUsername);
        return ResponseEntity.noContent().build();
    }
}
