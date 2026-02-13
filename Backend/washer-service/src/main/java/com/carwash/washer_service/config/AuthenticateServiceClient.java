package com.carwash.washer_service.config;

import com.carwash.washer_service.dto.WasherDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "authenticate-service",contextId = "AuthenticateServiceClient",path = "/api/v1/washer")
public interface AuthenticateServiceClient {
    @PutMapping("/update/washer")
    public ResponseEntity<WasherDTO> updateUser(@RequestBody WasherDTO washerDTO);

}
