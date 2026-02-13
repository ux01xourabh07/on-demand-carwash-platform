package com.carwash.admin_service.client;

import com.carwash.admin_service.model.Order;
import com.carwash.admin_service.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name ="order-service",contextId = "OrderServiceClient",path = "/api/v1/orders")
public interface OrderServiceClient {




    @Operation(summary = "Get order by ID", description = "Retrieve a specific order by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(
            @Parameter(description = "ID of the order to retrieve") @PathVariable Long id);

    @Operation(summary = "Get all orders", description = "Retrieve a list of all orders.")
    @GetMapping
    public ResponseEntity<List<Order>> getAll() ;


    @Operation(summary = "Get order by customer ID and order ID", description = "Retrieve a specific order for a given customer.")
    @GetMapping("/customer/{customerUsername}/order/{orderID}")
    public ResponseEntity<Order> getByCustomerUsernameAndOrderID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
            @Parameter(description = "ID of the order") @PathVariable Long orderID) ;

    @Operation(summary = "Get all orders by customer Username", description = "Retrieve all orders placed by a specific customer.")
    @GetMapping("/customer/{customerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByCustomerUsername(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername);


    @Operation(summary = "Update order status by orderID", description = "Update order status by orderID.")
    @PutMapping("/order/{orderID}")
    public ResponseEntity<Boolean> updateOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID,@RequestBody OrderStatus orderStatus);
}
