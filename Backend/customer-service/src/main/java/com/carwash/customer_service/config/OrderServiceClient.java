package com.carwash.customer_service.config;


import com.carwash.customer_service.dto.OrderDTO;
import com.carwash.customer_service.model.Order;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name ="order-service",contextId = "OrderServiceClient",path = "/api/v1/orders")
public interface OrderServiceClient {

    @Operation(summary = "Create a new order", description = "Create a new order using the provided order details.")
    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(
            @Parameter(description = "Order details") @Valid @RequestBody OrderDTO dto);

    @GetMapping("/customer/{customerUsername}/order/{orderID}")
    public ResponseEntity<Order> getByCustomerUsernameAndOrderID(@PathVariable String customerUsername, @PathVariable Long orderID);

    @GetMapping("/customer/{customerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByCustomerUsername(@PathVariable String customerUsername);

}