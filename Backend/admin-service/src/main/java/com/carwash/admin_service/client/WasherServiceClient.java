package com.carwash.admin_service.client;

import com.carwash.admin_service.dto.WasherDTO;
import com.carwash.admin_service.model.Order;
import com.carwash.admin_service.model.Washer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "washer-service", path = "/api/v1")
public interface WasherServiceClient {

        @Operation(summary = "Create a new washer")
        @ApiResponses(value = {
                @ApiResponse(responseCode = "200", description = "Washer created successfully"),
                @ApiResponse(responseCode = "400", description = "Invalid washer data")
        })
        @PostMapping("/create")
        public WasherDTO createWasher(@RequestBody @Valid WasherDTO washerDTO);

        @Operation(summary = "Get all washers")
        @ApiResponse(responseCode = "200", description = "List of washers retrieved")
        @GetMapping("/all/washer")
        public List<Washer> getAllWashers();

        @Operation(summary = "Get washer by Username")
        @ApiResponses(value = {
                @ApiResponse(responseCode = "200", description = "Washer found"),
                @ApiResponse(responseCode = "404", description = "Washer not found")
        })
        @GetMapping("/username/{username}")
        public WasherDTO getWasherByUsername(@PathVariable String username);

        @Operation(summary = "Update washer details by Username")
        @ApiResponses(value = {
                @ApiResponse(responseCode = "200", description = "Washer updated"),
                @ApiResponse(responseCode = "404", description = "Washer not found")
        })
        @PutMapping("/update/username/{username}")
        public WasherDTO updateWasher(@PathVariable String username, @RequestBody @Valid WasherDTO washerDTO);

        @Operation(summary = "Deactivate Washer by username")
        @PutMapping("/deactivate/{username}")
        public ResponseEntity<Void> deactivateWasher(@PathVariable String username);

        @Operation(summary = "Activate customer by username")
        @PutMapping("/activate/{username}")
        public ResponseEntity<Void> activateWasher(@PathVariable String username);

        @Operation(summary = "Order accept by washer")
        @PutMapping("/orders/{orderID}/assign/{washerUsername}")
        public ResponseEntity<Order> acceptOrderByWasher(@PathVariable Long orderID, @PathVariable String washerUsername);

}
