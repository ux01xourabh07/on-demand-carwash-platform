package com.carwash.washer_service.config;


import com.carwash.washer_service.model.Order;
import com.carwash.washer_service.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name ="order-service",contextId = "OrderServiceClient",path = "/api/v1/orders")
public interface OrderServiceClient {

    @Operation(summary = "Get order by ID", description = "Retrieve a specific order by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<Order> getByOrderId(
            @Parameter(description = "ID of the order to retrieve") @PathVariable Long id);


    @Operation(summary = "Get all orders with paid status", description = "Retrieve a list of all orders.")
    @GetMapping("/all/paid")
    public ResponseEntity<List<Order>> getAllPaidOrder() ;

    @Operation(summary = "Update order status by orderID", description = "Update order status by orderID.")
    @PutMapping("/order/{orderID}")
    public ResponseEntity<Boolean> updateOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID, @RequestBody OrderStatus orderStatus) ;


    @Operation(summary = "Assign order to washer status by orderID", description = "Update order status by orderID.")
    @PutMapping("/assign/{orderID}/washer/{washerUsername}")
    public ResponseEntity<Order> assignWasherOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID, @RequestBody OrderStatus orderStatus,@PathVariable String washerUsername);

    @Operation(summary = "Get order by washer username and order ID", description = "Retrieve a specific order for a given washer.")
    @GetMapping("/washer/{washerUsername}/order/{orderID}")
    public ResponseEntity<Order> getByWasherUsernameAndOrderID(
            @Parameter(description = "Username of the washer") @PathVariable String washerUsername,
            @Parameter(description = "ID of the order") @PathVariable Long orderID);

    @Operation(summary = "Get all orders by washer username", description = "Retrieve all orders assign to a specific washer.")
    @GetMapping("/washer/{washerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByWasherUsername(
            @Parameter(description = "Username of the customer") @PathVariable String washerUsername) ;

}
