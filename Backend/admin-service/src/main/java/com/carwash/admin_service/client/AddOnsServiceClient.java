package com.carwash.admin_service.client;

import com.carwash.admin_service.dto.AddOnDTO;
import com.carwash.admin_service.model.AddOn;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "order-service",contextId = "AddOnsServiceClient", path = "/api/v1/addons")
public interface AddOnsServiceClient {

    @Operation(summary = "Get all add-ons", description = "Retrieve a list of all available add-ons.")
    @GetMapping
    public List<AddOn> getAllAddOns();

    @Operation(summary = "Create multiple add-ons", description = "Create a list of new add-ons in bulk.")
    @PostMapping("/create/all")
    public ResponseEntity<List<AddOnDTO>> createAllAddon(
            @RequestBody List<AddOnDTO> addOnDTOs);

    @Operation(summary = "Create a single add-on", description = "Create a new add-on.")
    @PostMapping("/create")
    public ResponseEntity<AddOnDTO> createAddon(
            @RequestBody AddOnDTO addOnDTOs) ;


    @Operation(summary = "Get add-on by ID", description = "Retrieve a specific add-on by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<AddOn> getAddOnById(
            @Parameter(description = "ID of the add-on to retrieve") @PathVariable Long id);


    @Operation(summary = "Update add-on", description = "Update an existing add-on by its ID.")
    @PutMapping("/{id}")
    public ResponseEntity<AddOnDTO> updateAddOn(
            @Parameter(description = "ID of the add-on to update") @PathVariable Long id,
            @RequestBody AddOn addOnDetails);

    @Operation(summary = "Toggle active status of a plan")
    @PutMapping("/{id}/toggle-active")
    public ResponseEntity<Boolean> toggleAddonActiveStatus(@PathVariable Long id);
}
