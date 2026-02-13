package com.carwash.customer_service.config;

import com.carwash.customer_service.dto.CarDTO;

import com.carwash.customer_service.model.Car;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@FeignClient(name = "car-service",contextId = "CarServiceClient",path = "/api/v1/")
public interface CarServiceClient
{

        @PostMapping("/add")
        public ResponseEntity<Car> addCar(@RequestBody CarDTO carDTO);


        @GetMapping("/get/customer/{customerUsername}/all")
        public ResponseEntity<List<Car>> getAllCarsByCustomerUsername(
                @Parameter(description = "Username of the customer") @PathVariable String customerUsername);

        @Operation(summary = "Get a specific car by customer Username and car ID", description = "Retrieves a specific car for a given customer.")
        @GetMapping("/get/customer/{customerUsername}/car/{carID}")
        public ResponseEntity<Optional<Car>> getCarsByCustomerUsernameAndCarID(
                @Parameter(description = "Username of the customer") @PathVariable String customerUsername ,
                @Parameter(description = "ID of the car") @PathVariable long carID);

        @Operation(summary = "Update a car", description = "Updates the details of a specific car for a given customer.")
        @PutMapping("/edit/customer/{customerUsername}/car/{carID}")
        public ResponseEntity<Car> updateCarByCustomerUsernameAndCarID(
                @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
                @Parameter(description = "ID of the car") @PathVariable long carID,
                @RequestBody CarDTO carDTO);

        @Operation(summary = "Delete a car", description = "Deletes a specific car for a given customer.")
        @DeleteMapping("/delete/customer/{customerUsername}/car/{carID}")
        public ResponseEntity<Void> deleteCar(
                @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
                @Parameter(description = "ID of the car") @PathVariable long carID);
}
