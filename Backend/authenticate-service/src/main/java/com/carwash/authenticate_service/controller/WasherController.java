package com.carwash.authenticate_service.controller;


import com.carwash.authenticate_service.dto.WasherDTO;
import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.service.AuthenticatationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/washer")
public class WasherController {

    private final AuthenticatationService authenticatationService;

    public WasherController(AuthenticatationService authenticatationService) {
        this.authenticatationService = authenticatationService;
    }

    @GetMapping
    public String sayHello()
    {
        return "Hello I am customer";
    }

    @PutMapping("/update/washer")
    public ResponseEntity<?> updateUser(@RequestBody WasherDTO washerDTO)
    {
        User user =new User(washerDTO);
        return ResponseEntity.ok(new WasherDTO(authenticatationService.updateUser(user)));
    }


}
