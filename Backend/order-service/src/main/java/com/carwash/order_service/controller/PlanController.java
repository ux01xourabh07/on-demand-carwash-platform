package com.carwash.order_service.controller;


import com.carwash.order_service.dto.PlanDTO;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    final private PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @Operation(summary = "Create a plan (Admin only)")
    @PostMapping("/create")
    public ResponseEntity<Boolean> create(@Valid @RequestBody PlanDTO dto) {
        boolean isCreated = planService.createPlan(dto);
        if (isCreated) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @Operation(summary = "Create multiple plans (Admin only)")
    @PostMapping("/create/all")
    public ResponseEntity<Boolean> create(@Valid @RequestBody List<PlanDTO> dtoList) {
        boolean isCreated = planService.createPlans(dtoList);
        if (isCreated) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }


    @Operation(summary = "Get all plans")
    @GetMapping("/all/plans")
    public ResponseEntity<List<Plan>> getAll() {
        return ResponseEntity.ok(planService.getAllPlans());
    }

    @Operation(summary = "Get all plans")
    @GetMapping("/all/plans/active")
    public ResponseEntity<List<Plan>> getAllActive() {
        return ResponseEntity.ok(planService.getAllPlansActive());
    }


    @Operation(summary = "Get plans by ID")
    @GetMapping("/id/{id}")
    public ResponseEntity<Plan> getById(@PathVariable Long id) {
        return ResponseEntity.ok(planService.getPlanById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<Plan> update(@RequestBody Plan plan) {
        return ResponseEntity.ok(planService.updatePlan(plan));
    }


    @Operation(summary = "Toggle active status of a plan")
    @PutMapping("/{id}/toggle-active")
    public ResponseEntity<Boolean> togglePlanActiveStatus(@PathVariable Long id) {
        boolean newStatus = planService.toggleActiveStatus(id);
        return ResponseEntity.ok(newStatus);
    }


}
