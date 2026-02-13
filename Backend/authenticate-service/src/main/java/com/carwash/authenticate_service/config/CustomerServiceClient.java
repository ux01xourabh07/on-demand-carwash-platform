package com.carwash.authenticate_service.config;


import com.carwash.authenticate_service.dto.CustomerDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name ="customer-service",contextId = "OrderServiceClient",path = "/api/v1")
public interface CustomerServiceClient {

    @PostMapping("/register")
    public ResponseEntity<CustomerDTO> register(@RequestBody CustomerDTO customerDTO);

}
