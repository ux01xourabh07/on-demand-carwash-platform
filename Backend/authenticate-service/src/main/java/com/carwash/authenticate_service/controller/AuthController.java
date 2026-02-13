package com.carwash.authenticate_service.controller;


import com.carwash.authenticate_service.dto.*;
import com.carwash.authenticate_service.service.AuthenticatationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticatationService authenticatationService;

    @PostMapping("/signup")
    public ResponseEntity<JWTAuthenticationResponse> signup(@RequestBody SignupRequest signupRequest)
    {
        System.out.println("Received request"+ signupRequest.getUserName());
        return  ResponseEntity.ok(authenticatationService.signup(signupRequest));
    }

    @PostMapping("/signin")
    public ResponseEntity<JWTAuthenticationResponse> signin(@RequestBody SignInRequest signinRequest)
    {
        JWTAuthenticationResponse jwtAuthenticationResponse = null;

        jwtAuthenticationResponse = authenticatationService.signin(signinRequest);

        return ResponseEntity.ok(jwtAuthenticationResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<JWTAuthenticationResponse> refresh(@RequestBody RefreshTokenRequest refreshTokenRequest)
    {
        return ResponseEntity.ok(authenticatationService.refreshToken(refreshTokenRequest));
    }

    @PostMapping("/verify-password")
    public ResponseEntity<?> verifyPassword(@RequestBody PasswordVerificationRequest request) {
        return authenticatationService.verifyPassword(request);
    }

}