package com.carwash.admin_service.client;

import com.carwash.admin_service.dto.PlanDTO;
import com.carwash.admin_service.model.Plan;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "order-service",contextId = "PlanServiceClient", path = "/api/v1/plans")
public interface PlanServiceClient
{


    @Operation(summary = "Create a plan (Admin only)")
    @PostMapping("/create")
    public ResponseEntity<Boolean> create(@Valid @RequestBody PlanDTO dto) ;

    @Operation(summary = "Create multiple plans (Admin only)")
    @PostMapping("/create/all")
    public ResponseEntity<Boolean> create(@Valid @RequestBody List<PlanDTO> dtoList);


    @Operation(summary = "Get all plans")
    @GetMapping("/all/plans")
    public ResponseEntity<List<Plan>> getAll();

    @Operation(summary = "Get plans by ID")
    @GetMapping("/id/{id}")
    public ResponseEntity<Plan> getById(@PathVariable Long id);

    @Operation(summary = "Toggle active status of a plan")
    @PutMapping("/{id}/toggle-active")
    public ResponseEntity<Boolean> togglePlanActiveStatus(@PathVariable Long id);

    @PutMapping("/update")
    public ResponseEntity<Plan> update(@RequestBody Plan plan);
}
