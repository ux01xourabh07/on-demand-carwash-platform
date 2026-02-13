package com.carwash.customer_service.controller;

import com.carwash.customer_service.dto.*;
import com.carwash.customer_service.service.CustomerService;
import com.carwash.customer_service.model.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;

    }

    @Operation(summary = "Register a new customer")
    @PostMapping("/register")
    public ResponseEntity<CustomerDTO> register(@RequestBody CustomerDTO customerDTO) {
        return ResponseEntity.ok(customerService.registerCustomer(customerDTO));
    }

    @Operation(summary = "Get all customers")
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @Operation(summary = "Get customer by Username")
    @GetMapping("/{username}")
    public ResponseEntity<Customer> getCustomerByUsername(@PathVariable String username) {
        return customerService.getCustomerByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Update customer by Username")
    @PutMapping("/update/{username}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable String username,
            @RequestBody CustomerDTO customerDTO) {
        return ResponseEntity.ok(customerService.updateCustomer(username, customerDTO));
    }


    @Operation(summary = "Deactivate customer by Username")
    @PutMapping("/deactivate/{username}")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable String username) {
        customerService.deactivateCustomer(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate customer by Username")
    @PutMapping("/activate/{username}")
    public ResponseEntity<Void> activateCustomer(@PathVariable String username) {
        customerService.activateCustomer(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add a car to a customer")
    @PostMapping("/customer/{customerUsername}/cars/add")
    public ResponseEntity<Boolean> addCarToCustomer(@PathVariable String customerUsername, @RequestBody CarDTO carDTO) {
        carDTO.setCustomerUsername(customerUsername);
        customerService.addCarToCustomer(carDTO);
        return ResponseEntity.ok(true);
    }

    @Operation(summary = "Get all cars for a customer by Username")
    @GetMapping("/customer/{customerUsername}/cars")
    public ResponseEntity<List<Car>> getAllCars(@PathVariable String customerUsername) {
        return customerService.getAllCars(customerUsername);
    }

    @Operation(summary = "Get a specific car by Username for a customer")
    @GetMapping("/customer/{customerUsername}/cars/{carId}")
    public ResponseEntity<Optional<Car>> getCarById(@PathVariable String customerUsername, @PathVariable Long carId) {
        return customerService.getCarById(customerUsername, carId);
    }

    @Operation(summary = "Update a car for a customer")
    @PutMapping("/customer/{customerUsername}/cars/{carId}")
    public ResponseEntity<Car> updateCar(@PathVariable String customerUsername, @PathVariable Long carId, @RequestBody CarDTO carDTO) {
        return customerService.updateCar(customerUsername, carId, carDTO);
    }

    @Operation(summary = "Delete a car for a customer")
    @DeleteMapping("/customer/{customerUsername}/cars/{carId}")
    public Customer deleteCar(@PathVariable String customerUsername, @PathVariable Long carId) {
        return customerService.deleteCar(customerUsername, carId);
    }

    @Operation(summary = "Get all available plans")
    @GetMapping("/plans")
    public ResponseEntity<List<Plan>> getAllPlans() {
        return ResponseEntity.ok(customerService.getAllPlans());
    }

    @Operation(summary = "Get plan by ID")
    @GetMapping("/plans/{id}")
    public ResponseEntity<Plan> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getPlanById(id));
    }

    @Operation(summary = "Get all available AddOns")
    @GetMapping("/all/addons")
    public ResponseEntity<List<AddOn>> getAllAddOns() {
        return ResponseEntity.ok(customerService.getAllAddOns());
    }

    @Operation(summary = "Get AddOn by ID")
    @GetMapping("/addon/{id}")
    public ResponseEntity<AddOn> getAddOnById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getAddOnById(id));
    }

    @Operation(summary = "Create a new order for a customer")
    @PostMapping("/{customerUsername}/orders/create")
    public ResponseEntity<Order> createOrder(@PathVariable String customerUsername, @RequestBody OrderDTO orderDTO) {
        orderDTO.setCustomerUsername(customerUsername);
        return ResponseEntity.ok(customerService.createOrder(orderDTO));
    }

    @Operation(summary = "Get order by ID for a customer")
    @GetMapping("/{customerUsername}/orders/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable String customerUsername, @PathVariable Long orderId) {
        return customerService.getOrderById(customerUsername, orderId);
    }

    @Operation(summary = "Get all orders for a customer")
    @GetMapping("/{customerUsername}/orders")
    public ResponseEntity<List<Order>> getAllOrders(@PathVariable String customerUsername) {
        return customerService.getAllOrdersByCustomerUsername(customerUsername);
    }

    @Operation(summary = "Get Washer by Username")
    @GetMapping("/washer/{username}")
    public ResponseEntity<WasherDTO> getWasher(@PathVariable String username) {
        return ResponseEntity.ok(customerService.getWasherByUsername(username));
    }
}
