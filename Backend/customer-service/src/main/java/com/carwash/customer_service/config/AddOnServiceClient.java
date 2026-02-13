package com.carwash.customer_service.config;

import com.carwash.customer_service.model.AddOn;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name ="order-service",contextId = "AddOnServiceClient",path = "/api/v1/addons")
public interface AddOnServiceClient {

    @Operation(summary = "Get all active add-ons", description = "Retrieve a list of all available add-ons.")
    @GetMapping("/all")
    public List<AddOn> getAllAddOnsActive();

    @GetMapping("/{id}")
    public ResponseEntity<AddOn> getAddOnById(@PathVariable Long id);
}
