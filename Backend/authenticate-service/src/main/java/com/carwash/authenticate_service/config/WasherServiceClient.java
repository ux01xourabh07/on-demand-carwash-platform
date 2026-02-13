package com.carwash.authenticate_service.config;


import com.carwash.authenticate_service.dto.WasherDTO;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name ="washer-service",contextId = "WasherServiceClient",path = "/api/v1")
public interface WasherServiceClient {

    @PostMapping("/create")
    public WasherDTO createWasher(@RequestBody @Valid WasherDTO washerDTO);

}
