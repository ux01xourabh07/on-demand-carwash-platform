package com.carwash.customer_service.config;

import com.carwash.customer_service.dto.PlanDTO;
import com.carwash.customer_service.model.Plan;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
@FeignClient(name = "order-service",contextId = "PlanServiceClient",path = "/api/v1/plans")
public interface PlanServiceClient {

    @Operation(summary = "Get all plans")
    @GetMapping("/all/plans/active")
    public ResponseEntity<List<Plan>> getAllActive();

    @GetMapping("/id/{id}")
    public ResponseEntity<Plan> getById(@PathVariable Long id);
}
