package com.carwash.customer_service.config;

import com.carwash.customer_service.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "authenticate-service",contextId = "AuthenticateServiceClient",path = "/api/v1/customer")
public interface AuthenticateServiceClient {
    @PutMapping("/update/customer")
    public ResponseEntity<CustomerDTO> updateUser(@RequestBody CustomerDTO customerDTO);
}
