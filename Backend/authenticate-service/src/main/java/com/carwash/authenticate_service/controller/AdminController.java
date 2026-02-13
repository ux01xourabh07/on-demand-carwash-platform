package com.carwash.authenticate_service.controller;

import com.carwash.authenticate_service.config.CustomerServiceClient;
import com.carwash.authenticate_service.config.WasherServiceClient;
import com.carwash.authenticate_service.dto.CustomerDTO;
import com.carwash.authenticate_service.dto.SignupRequest;
import com.carwash.authenticate_service.dto.WasherDTO;
import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.model.Role;
import com.carwash.authenticate_service.service.AuthenticatationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AuthenticatationService authenticatationService;
    private final WasherServiceClient washerServiceClient;
    private final CustomerServiceClient customerServiceClient;


    @GetMapping
    public String sayHello()
    {
        return "Hello I am Admin";
    }

    @Operation(summary = "Create a new washer")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Washer created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid washer data")
    })
    @PostMapping("/create/washer")
    public WasherDTO createWasher(@RequestBody @Valid SignupRequest washer) {
        return authenticatationService.createWasher(washer);
    }

    @PutMapping("/change/password/username/{username}/password/{password}")
    public Boolean changePassword(@PathVariable String username, @PathVariable String password)
    {
        return authenticatationService.changePassword(username,password);
    }

    @GetMapping("get/all/washer")
    public List<WasherDTO> getAllWasher()
    {
        List<User> user= authenticatationService.getTheAllUsersByRole(Role.WASHER);
        List<WasherDTO> washerDTOList=new ArrayList<>();
        for (User a:user)
        {
            washerDTOList.add(new WasherDTO(a));
        }
        return washerDTOList;
    }



    @GetMapping("get/all/customer")
    public List<CustomerDTO> getAllCustomer()
    {
        List<User> user= authenticatationService.getTheAllUsersByRole(Role.WASHER);
        List<CustomerDTO> washerDTOList=new ArrayList<>();
        for (User a:user)
        {
            washerDTOList.add(new CustomerDTO(a));
        }
        return washerDTOList;
    }


    @PutMapping("/update/washer")
    public ResponseEntity<WasherDTO> updateUser(@RequestBody WasherDTO washerDTO)
    {
        User user =new User(washerDTO);
        return ResponseEntity.ok(new WasherDTO(authenticatationService.updateUser(user)));
    }

    @PutMapping("/update/customer")
    public ResponseEntity<CustomerDTO> updateUser(@RequestBody CustomerDTO customerDTO)
    {
        User user =new User(customerDTO);
        return ResponseEntity.ok(new CustomerDTO(authenticatationService.updateUser(user)));
    }


    @PutMapping("/activate/washer/{username}")
    public ResponseEntity<String> activateWasher(@PathVariable String username)
    {
        return  authenticatationService.activateUser(username);

    }

    @PutMapping("/activate/customer/{username}")
    public ResponseEntity<String> activateCustomer(@PathVariable String username)
    {
        return authenticatationService.activateUser(username);
    }
    @PutMapping("/deactivate/washer/{username}")
    public ResponseEntity<String> deactivateWasher(@PathVariable String username)
    {
        return  authenticatationService.deactivateUser(username);

    }

    @PutMapping("/deactivate/customer/{username}")
    public ResponseEntity<String> deactivateCustomer(@PathVariable String username)
    {
        return authenticatationService.deactivateUser(username);
    }

    @PostMapping("/add/admin")
    public boolean addAdmin(@RequestBody @Valid SignupRequest signupRequest)
    {
        return authenticatationService.addAdmin(signupRequest);
    }

    @Operation(summary = "Active Or Deactivate Admin by Username")
    @PutMapping("/{username}/toggle")
    public ResponseEntity<Boolean> ActiveOrReactiveAdmin(@PathVariable String username) {

        log.info("Active or Deactivate admin by username: {}", username);
        return ResponseEntity.ok(authenticatationService.ActiveOrReactiveAdmin(username));
    }


    @GetMapping("get/all/admins")
    public List<User> getAllAdmin()
    {
        return authenticatationService.getTheAllUsersByRole(Role.ADMIN);
    }


    @PutMapping("/update/admin")
    public ResponseEntity<User> updateUser(@RequestBody User user)
    {
        return ResponseEntity.ok(authenticatationService.updateUser(user));
    }
}
