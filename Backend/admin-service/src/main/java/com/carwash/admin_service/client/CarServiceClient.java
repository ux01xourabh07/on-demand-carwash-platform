package com.carwash.admin_service.client;

import com.carwash.admin_service.model.Car;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@FeignClient(name = "car-service",contextId = "CarServiceClient", path = "/api/v1")
public interface CarServiceClient {

    @Operation(summary = "Get all cars", description = "Retrieves a list of all cars in the system.")
    @GetMapping("/get/all")
    public ResponseEntity<List<Car>> getAllCars();

    @GetMapping("/get/customer/{customerUsername}/all")
    public ResponseEntity<List<Car>> getAllCarsByCustomerUsername(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername);

    @Operation(summary = "Get a specific car by customer Username and car ID", description = "Retrieves a specific car for a given customer.")
    @GetMapping("/get/customer/{customerUsername}/car/{carID}")
    public ResponseEntity<Optional<Car>> getCarsByCustomerUsernameAndCarID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername ,
            @Parameter(description = "ID of the car") @PathVariable long carID);


    }
