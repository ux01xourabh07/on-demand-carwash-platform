package com.carwash.order_service.controller;

import com.carwash.order_service.dto.AddOnDTO;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.service.AddOnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/addons")
@Tag(name = "Add-On Controller", description = "Operations related to car wash add-ons")
public class AddOnController {

    @Autowired
    AddOnService addOnService;

    @Operation(summary = "Get all add-ons", description = "Retrieve a list of all available add-ons.")
    @GetMapping
    public List<AddOn> getAllAddOns() {
        return addOnService.getAllAddOns();
    }

    @Operation(summary = "Get all active add-ons", description = "Retrieve a list of all available add-ons.")
    @GetMapping("/all")
    public List<AddOn> getAllAddOnsActive() {
        return addOnService.getAllAddOnsActive();
    }

    @Operation(summary = "Create multiple add-ons", description = "Create a list of new add-ons in bulk.")
    @PostMapping("/create/all")
    public ResponseEntity<List<AddOnDTO>> createAllAddon(
            @RequestBody List<AddOnDTO> addOnDTOs) {
        List<AddOnDTO> list = addOnService.createAllAddOn(addOnDTOs);
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Create a single add-on", description = "Create a new add-on.")
    @PostMapping("/create")
    public ResponseEntity<AddOnDTO> createAddon(
            @RequestBody AddOnDTO addOnDTOs) {
        return ResponseEntity.ok(addOnService.createAddOn(addOnDTOs));
    }

    @Operation(summary = "Get add-on by ID", description = "Retrieve a specific add-on by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<AddOn> getAddOnById(
            @Parameter(description = "ID of the add-on to retrieve") @PathVariable Long id) {
        AddOn addOn = addOnService.getAddOnById(id);
        return addOn != null ? ResponseEntity.ok(addOn) : ResponseEntity.notFound().build();
    }


    @Operation(summary = "Update add-on", description = "Update an existing add-on by its ID.")
    @PutMapping("/{id}")
    public ResponseEntity<AddOnDTO> updateAddOn(
            @Parameter(description = "ID of the add-on to update") @PathVariable Long id,
            @RequestBody AddOn addOnDetails) {
        AddOnDTO updatedAddOn = addOnService.updateAddOn(id, addOnDetails);
        return updatedAddOn != null ? ResponseEntity.ok(updatedAddOn) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Toggle active status of a plan")
    @PutMapping("/{id}/toggle-active")
    public ResponseEntity<Boolean> toggleAddonActiveStatus(@PathVariable Long id) {
        boolean newStatus = addOnService.toggleActiveStatus(id);
        return ResponseEntity.ok(newStatus);
    }
}
