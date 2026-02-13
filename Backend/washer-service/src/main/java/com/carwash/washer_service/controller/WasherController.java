package com.carwash.washer_service.controller;

import com.carwash.washer_service.dto.WasherDTO;
import com.carwash.washer_service.model.Car;
import com.carwash.washer_service.model.Order;
import com.carwash.washer_service.model.Washer;
import com.carwash.washer_service.service.WasherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Washer Controller", description = "CRUD operations and profile/order management for Washers")
public class WasherController {

    @Autowired
    private WasherService washerService;

    @Operation(summary = "Create a new washer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Washer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid washer data")
    })
    @PostMapping("/create")
    public WasherDTO createWasher(@RequestBody @Valid WasherDTO washerDTO) {
        return washerService.createWasher(washerDTO);
    }

    @Operation(summary = "Get all washers")
    @ApiResponse(responseCode = "200", description = "List of washers retrieved")
    @GetMapping("/all/washer")
    public List<Washer> getAllWashers() {
        return washerService.getAllWashers();
    }

    @Operation(summary = "Get washer by Username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Washer found"),
            @ApiResponse(responseCode = "404", description = "Washer not found")
    })
    @GetMapping("/username/{username}")
    public Washer getWasherByUsername(@PathVariable String username) {
        return washerService.getWasherByUsername(username);
    }

    @Operation(summary = "Update washer details by Username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Washer updated"),
            @ApiResponse(responseCode = "404", description = "Washer not found")
    })
    @PutMapping("/update/username/{username}")
    public Washer updateWasher(@PathVariable String username, @RequestBody @Valid WasherDTO washerDTO) {
        return washerService.updateWasher(username, washerDTO);
    }

    @Operation(summary = "Deactivate Washer by username")
    @PutMapping("/deactivate/{username}")
    public ResponseEntity<Void> deactivateWasher(@PathVariable String username) {
        washerService.deactivateWasher(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate Washer by username")
    @PutMapping("/activate/{username}")
    public ResponseEntity<Void> activateWasher(@PathVariable String username) {
        washerService.activateWasher(username);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all paid orders")
    @GetMapping("/orders/all/available")
    public ResponseEntity<List<Order>> getAllPaidOrders() {
        return washerService.getAllPaidOrders();
    }


    @Operation(summary = "Order accept by washer")
    @PutMapping("/orders/{orderID}/assign/{washerUsername}")
    public ResponseEntity<Order> acceptOrderByWasher(
            @PathVariable Long orderID,
            @PathVariable String washerUsername) {
        return washerService.assignOrderToWasher(orderID, washerUsername);
    }

    @Operation(summary = "Order Ready by washer")
    @PutMapping("/orders/{orderID}/ready/{washerUsername}")
    public ResponseEntity<Boolean> orderReadyByWasher(
            @PathVariable Long orderID,
            @PathVariable String washerUsername) {
        return washerService.orderReadyByWasher(orderID, washerUsername);
    }

    @Operation(summary = "Order complete by washer")
    @PutMapping("/orders/{orderID}/complete/{washerUsername}")
    public ResponseEntity<Boolean> orderCompleteByWasher(
            @PathVariable Long orderID,
            @PathVariable String washerUsername) {
        return washerService.orderCompleteByWasher(orderID, washerUsername);
    }





    @Operation(summary = "Get a specific order by washer username and order ID")
    @GetMapping("/orders/{washerUsername}/{orderID}")
    public ResponseEntity<Order> getOrderByWasherAndOrderId(
            @PathVariable String washerUsername,
            @PathVariable Long orderID) {
        return washerService.getOrderByWasherAndOrderId(washerUsername, orderID);
    }

    @Operation(summary = "Get all orders assigned to a washer")
    @GetMapping("/orders/{washerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByWasherUsername(
            @PathVariable String washerUsername) {
        return washerService.getAllOrdersByWasherUsername(washerUsername);
    }

    @Operation(summary = "Get a specific car by customer Username and car ID", description = "Retrieves a specific car for a given customer.")
    @GetMapping("/get/car/customer/{customerUsername}/car/{carID}")
    public ResponseEntity<Optional<Car>> getCarsByCustomerUsernameAndCarID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername ,
            @Parameter(description = "ID of the car") @PathVariable long carID)
    {
        return ResponseEntity.ok(washerService.getCarsByCustomerUsernameAndCarID(customerUsername,carID));
    }


}
