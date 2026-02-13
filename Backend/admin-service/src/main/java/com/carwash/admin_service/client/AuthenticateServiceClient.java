package com.carwash.admin_service.client;

import com.carwash.admin_service.dto.CustomerDTO;
import com.carwash.admin_service.dto.SignupRequest;
import com.carwash.admin_service.dto.WasherDTO;
import com.carwash.admin_service.model.Washer;
import com.carwash.admin_service.model.User;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "authenticate-service", path = "/api/v1/admin", configuration = com.carwash.admin_service.config.FeignConfig.class)
public interface AuthenticateServiceClient {

    @PostMapping("/create/washer")
    public Washer createWasher(@RequestBody @Valid SignupRequest washer);
    @GetMapping("get/all/washer")
    public List<WasherDTO> getAllWasher();
    @GetMapping("get/all/customer")
    public List<CustomerDTO> getAllCustomer();


    @PutMapping("/update/washer")
    public ResponseEntity<WasherDTO> updateUser(@RequestBody WasherDTO washerDTO);

    @PutMapping("/update/customer")
    public ResponseEntity<CustomerDTO> updateUser(@RequestBody CustomerDTO customerDTO);

    @PutMapping("/activate/washer/{username}")
    public ResponseEntity<String> activateWasher(@PathVariable String username);

    @PutMapping("/activate/customer/{username}")
    public ResponseEntity<String> activateCustomer(@PathVariable String username);

    @PutMapping("/deactivate/washer/{username}")
    public ResponseEntity<String> deactivateWasher(@PathVariable String username);

    @PutMapping("/deactivate/customer/{username}")
    public ResponseEntity<String> deactivateCustomer(@PathVariable String username);

    @PostMapping("/add/admin")
    public boolean addAdmin(@RequestBody @Valid SignupRequest signupRequest);

    @Operation(summary = "Active Or Deactivate Plan by ID")
    @PutMapping("/{username}/toggle")
    public ResponseEntity<Boolean> ActiveOrReactiveAdmin(@PathVariable String username);


    @GetMapping("get/all/admins")
    public List<User> getAllAdmin();

    @PutMapping("/update/admin")
    public ResponseEntity<User> updateUser(@RequestBody User user);
}
