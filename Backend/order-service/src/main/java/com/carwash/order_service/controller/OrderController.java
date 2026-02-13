package com.carwash.order_service.controller;

import com.carwash.order_service.dto.OrderDTO;
import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;
import com.carwash.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Order Controller", description = "Operations related to car wash orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @Operation(summary = "Get order by ID", description = "Retrieve a specific order by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<?> getByOrderId(
            @Parameter(description = "ID of the order to retrieve") @PathVariable Long id) {
        return ResponseEntity.ok(service.getOrderById(id));
    }


    @Operation(summary = "Get all orders", description = "Retrieve a list of all orders.")
    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        return ResponseEntity.ok(service.getAllOrders());
    }




    @Operation(summary = "Create a new order", description = "Create a new order using the provided order details.")
    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(
            @Parameter(description = "Order details") @Valid @RequestBody OrderDTO dto) {
        Order order = service.createOrder(dto);
        return ResponseEntity.ok(order);
    }

    @Operation(summary = "Get order by customer ID and order ID", description = "Retrieve a specific order for a given customer.")
    @GetMapping("/customer/{customerUsername}/order/{orderID}")
    public ResponseEntity<Order> getByCustomerUsernameAndOrderID(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername,
            @Parameter(description = "ID of the order") @PathVariable Long orderID) {
        return ResponseEntity.ok(service.getOrderByCustomerUsernameAndOrderID(customerUsername, orderID));
    }

    @Operation(summary = "Get all orders by customer Username", description = "Retrieve all orders placed by a specific customer.")
    @GetMapping("/customer/{customerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByCustomerUsername(
            @Parameter(description = "Username of the customer") @PathVariable String customerUsername) {
        return ResponseEntity.ok(service.getOrdersByCustomerUsername(customerUsername));
    }




    @Operation(summary = "Get all orders with paid status", description = "Retrieve a list of all orders.")
    @GetMapping("/all/paid")
    public ResponseEntity<List<Order>> getAllPaidOrder() {
        return ResponseEntity.ok(service.getAllPaidOrder());
    }

    @Operation(summary = "Update order status by orderID", description = "Update order status by orderID.")
    @PutMapping("/order/{orderID}")
    public ResponseEntity<Boolean> updateOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID, @RequestBody OrderStatus orderStatus) {
        return ResponseEntity.ok(service.updateOrderStatus(orderID, orderStatus));
    }


    @Operation(summary = "Assign order to washer status by orderID", description = "Update order status by orderID.")
    @PutMapping("/assign/{orderID}/washer/{washerUsername}")
    public ResponseEntity<Order> assignWasherOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID, @RequestBody OrderStatus orderStatus, @PathVariable String washerUsername) {
        return ResponseEntity.ok(service.assignWasherOrder(orderID, orderStatus,washerUsername));
    }

    @Operation(summary = "Get order by washer username and order ID", description = "Retrieve a specific order for a given washer.")
    @GetMapping("/washer/{washerUsername}/order/{orderID}")
    public ResponseEntity<Order> getByWasherUsernameAndOrderID(
            @Parameter(description = "Username of the washer") @PathVariable String washerUsername,
            @Parameter(description = "ID of the order") @PathVariable Long orderID) {
        return ResponseEntity.ok(service.getOrderByWasherUsernameAndOrderID(washerUsername, orderID));
    }

    @Operation(summary = "Get all orders by washer username", description = "Retrieve all orders assign to a specific washer.")
    @GetMapping("/washer/{washerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByWasherUsername(
            @Parameter(description = "Username of the customer") @PathVariable String washerUsername) {
        return ResponseEntity.ok(service.getOrdersByWasherUsername(washerUsername));
    }
}