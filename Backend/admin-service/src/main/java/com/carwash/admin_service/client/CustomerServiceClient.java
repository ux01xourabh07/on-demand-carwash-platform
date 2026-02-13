package com.carwash.admin_service.client;

import com.carwash.admin_service.dto.CustomerDTO;
import com.carwash.admin_service.model.Customer;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "customer-service",contextId = "CustomerServiceClient", path = "/api/v1")
public interface CustomerServiceClient {

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers();

    @Operation(summary = "Get customer by Username")
    @GetMapping("/{username}")
    public ResponseEntity<Customer> getCustomerByUsername(@PathVariable String username) ;
    @Operation(summary = "Update customer by Username")
    @PutMapping("/update/{username}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable String username,
            @RequestBody CustomerDTO customerDTO);


    @Operation(summary = "Deactivate customer by Username")
    @PutMapping("/deactivate/{username}")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable String username);

    @Operation(summary = "Activate customer by Username")
    @PutMapping("/activate/{username}")
    public ResponseEntity<Void> activateCustomer(@PathVariable String username);
}
