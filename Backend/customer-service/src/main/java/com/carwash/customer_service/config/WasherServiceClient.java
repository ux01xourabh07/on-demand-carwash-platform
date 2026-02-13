package com.carwash.customer_service.config;

import com.carwash.customer_service.dto.WasherDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "washer-service",contextId = "WasherServiceClient",path = "/api/v1")

public interface WasherServiceClient {

    @GetMapping("/id/{userName}")
    public WasherDTO getWasherByUsername(@PathVariable String username);
}
