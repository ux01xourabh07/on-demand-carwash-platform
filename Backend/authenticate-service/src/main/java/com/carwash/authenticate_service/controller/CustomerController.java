package com.carwash.authenticate_service.controller;

import com.carwash.authenticate_service.dto.CustomerDTO;
import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.service.AuthenticatationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer")
public class CustomerController {

    private final AuthenticatationService authenticatationService;

    public CustomerController(AuthenticatationService authenticatationService) {
        this.authenticatationService = authenticatationService;
    }

    @GetMapping
    public String sayHello()
    {
        return "Hello I am customer";
    }

    @PutMapping("/update/customer")
    public ResponseEntity<CustomerDTO> updateUser(@RequestBody CustomerDTO customerDTO)
    {
        User user =new User(customerDTO);
        return ResponseEntity.ok(new CustomerDTO(authenticatationService.updateUser(user)));
    }

}
