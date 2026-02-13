package com.carwash.payment_service.config;

import com.carwash.payment_service.model.Order;
import com.carwash.payment_service.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name ="order-service",contextId = "OrderServiceClient",path = "/api/v1/orders")
public interface OrderServiceClient {

    @GetMapping("/{id}")
    public ResponseEntity<Order> getByOrderId(@PathVariable Long id);

    @Operation(summary = "Update order status by orderID", description = "Update order status by orderID.")
    @PutMapping("/order/{orderID}")
    public ResponseEntity<Boolean> updateOrderStatus(
            @Parameter(description = "OrderID") @PathVariable Long orderID,@RequestBody OrderStatus orderStatus) ;

}

