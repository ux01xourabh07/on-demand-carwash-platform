package com.carwash.authenticate_service.service;

import com.carwash.authenticate_service.dto.*;
import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.model.Role;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface AuthenticatationService {
    JWTAuthenticationResponse signup(SignupRequest signupRequest);

    public WasherDTO createWasher(SignupRequest washer);

    JWTAuthenticationResponse signin(SignInRequest signinRequest);

    public boolean addAdmin(SignupRequest signupRequest);

    JWTAuthenticationResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
    
    User updateUser(User user);

    ResponseEntity<String> deactivateUser(String username);

    ResponseEntity<String> activateUser(String username);

    ResponseEntity<?> deleteUser(User user);

    List<User> getTheAllUsersByRole(Role role);

    Boolean ActiveOrReactiveAdmin(String username);

    ResponseEntity<?> verifyPassword(PasswordVerificationRequest request);

    Boolean changePassword(String username, String password);
}

