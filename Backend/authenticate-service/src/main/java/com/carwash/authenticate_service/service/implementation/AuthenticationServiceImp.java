package com.carwash.authenticate_service.service.implementation;

import com.carwash.authenticate_service.config.CustomerServiceClient;
import com.carwash.authenticate_service.config.WasherServiceClient;
import com.carwash.authenticate_service.dto.*;
import com.carwash.authenticate_service.exception.InvalidCredentialsException;
import com.carwash.authenticate_service.exception.UserAlreadyExistsException;
import com.carwash.authenticate_service.exception.UserNotExistsException;
import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.model.Role;
import com.carwash.authenticate_service.repository.AuthUserDAO;
import com.carwash.authenticate_service.service.AuthenticatationService;
import com.carwash.authenticate_service.service.JWTService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImp implements AuthenticatationService {

    private final AuthUserDAO authUserDAO;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JWTService jwtService;

    private final WasherServiceClient washerServiceClient;

    private final CustomerServiceClient customerServiceClient;

    @Override
    public JWTAuthenticationResponse signup(SignupRequest signupRequest) {
        if (authUserDAO.existsByUsernameOrEmail(signupRequest.getUserName(), signupRequest.getEmail())) {
            throw new UserAlreadyExistsException("User already exists with username or email");
        }

        User user = new User();
        user.setUsername(signupRequest.getUserName());
        user.setFullName(signupRequest.getFullName());
        user.setEmail(signupRequest.getEmail());
        user.setPhoneNumber(signupRequest.getPhoneNumber());
        user.setRole(Role.CUSTOMER);
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
        user.setProfileImageUrl(signupRequest.getProfileImageUrl());

        authUserDAO.save(user);
        registerCustomer(user);
        
        // Generate JWT token for the new user
        String jwt = jwtService.generateToken(user);
        
        JWTAuthenticationResponse response = new JWTAuthenticationResponse();
        response.setToken(jwt);
        return response;
    }

    @Override
    public JWTAuthenticationResponse signin(SignInRequest signinRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signinRequest.getUsernameOrEmail(),
                            signinRequest.getPassword()
                    )
            );
        } catch (Exception e) {
            authUserDAO.findByUsernameOrEmailAndActiveIsTrue(signinRequest.getUsernameOrEmail())
                    .orElseThrow(() -> new InvalidCredentialsException("User is not Active"));

            throw new InvalidCredentialsException("Invalid username/email or password");
        }

        User user = authUserDAO.findByUsernameOrEmailAndActiveIsTrue(signinRequest.getUsernameOrEmail())
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        String jwt = jwtService.generateToken(user);

        JWTAuthenticationResponse response = new JWTAuthenticationResponse();
        response.setToken(jwt);
        return response;
    }




    public void registerCustomer(User user)
    {
        CustomerDTO customerDTO = new CustomerDTO(user);
        customerServiceClient.register(customerDTO).getBody();
    }

    public WasherDTO registerWasher(User user)
    {
        WasherDTO washerDTO = new WasherDTO(user);
        return washerServiceClient.createWasher(washerDTO);
    }

    public boolean addAdmin(SignupRequest signupRequest)
    {
        boolean isAdminExist = authUserDAO.existsByUsernameOrEmail(signupRequest.getUserName(),signupRequest.getEmail());
        User user;

        if(!isAdminExist)
        {
            user = new User();

            user.setUsername(signupRequest.getUserName());
            user.setFullName(signupRequest.getFullName());
            user.setEmail(signupRequest.getEmail());
            user.setRole(Role.ADMIN);
            user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));
            user.setPhoneNumber(signupRequest.getPhoneNumber());
            user.setProfileImageUrl(signupRequest.getProfileImageUrl());

            authUserDAO.save(user);
            return true;

        }
        return false;
    }



    @Override
    public WasherDTO createWasher(SignupRequest washer)
    {
        User user = new User();
        user.setUsername(washer.getUserName());
        user.setFullName(washer.getFullName());
        user.setEmail(washer.getEmail());
        user.setPhoneNumber(washer.getPhoneNumber());
        user.setRole(Role.WASHER);
        user.setPassword(passwordEncoder.encode(washer.getPassword()));
        user.setProfileImageUrl(washer.getProfileImageUrl());

         authUserDAO.save(user);
         return registerWasher(user);

    }

    @Override
    public JWTAuthenticationResponse refreshToken(RefreshTokenRequest refreshTokenRequest)
    {
        String usernameOrEmail= jwtService.extractUserName(refreshTokenRequest.getToken());
        User user = authUserDAO.findByUsernameOrEmailAndActiveIsTrue(usernameOrEmail).orElseThrow();
        if(jwtService.isTokenValid(refreshTokenRequest.getToken(), user))
        {
            var jwt= jwtService.generateToken(user);

            JWTAuthenticationResponse JWTAuthenticationResponse = new JWTAuthenticationResponse();
            JWTAuthenticationResponse.setToken(jwt);
            return JWTAuthenticationResponse;
        }
        return null;
    }


    @Override
    public User updateUser(User updatedUser) {
        Optional<User> existingUserOpt = authUserDAO.findByUsernameOrEmail(updatedUser.getUsername(), updatedUser.getEmail());

        if (existingUserOpt.isEmpty()) {
            throw new UserNotExistsException("User not found with username : " + updatedUser.getUsername());
        }

        User existingUser = existingUserOpt.get();

        // Update fields
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        existingUser.setProfileImageUrl(updatedUser.getProfileImageUrl());

        return authUserDAO.save(existingUser);
    }

    @Override
    public ResponseEntity<String> deactivateUser(String username)
    {
        Optional<User> existingUser = authUserDAO.findByUsernameOrEmail(username, username);

        if (existingUser.isEmpty()) {
            throw new UserNotExistsException("User not found with username : " + username);
        }
        existingUser.ifPresent(ex->ex.setActive(false));
        authUserDAO.save(existingUser.get());
        return ResponseEntity.ok("User with username "+username+" have been deactivated");

    }

    @Override
    public ResponseEntity<String> activateUser(String username)
    {
        Optional<User> existingUser = authUserDAO.findByUsernameOrEmail(username, username);

        if (existingUser.isEmpty()) {
            throw new UserNotExistsException("User not found with username : " + username);
        }
        existingUser.ifPresent(ex->ex.setActive(true));
        authUserDAO.save(existingUser.get());
        return ResponseEntity.ok("User with username "+username+" have been activated");

    }

    @Override
    public ResponseEntity<String> deleteUser(User user){
        Optional<User> existingUserOpt = authUserDAO.findByUsernameOrEmailAndActiveIsTrue(user.getUsername());

        if (existingUserOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found with username or email: " + user.getUsername());
        }

        User existingUser = existingUserOpt.get();

        authUserDAO.delete(existingUser);

        return ResponseEntity.ok("User delete successfully");
    }

    @Override
    public List<User> getTheAllUsersByRole(Role role) {
        return authUserDAO.findByRole(role);
    }

    @Override
    public  Boolean ActiveOrReactiveAdmin(String username){

        Optional<User> existingUser = authUserDAO.findByUsernameOrEmail(username, username);

        if (existingUser.isEmpty()) {
            throw new UserNotExistsException("User not found with username : " + username);
        }
        existingUser.ifPresent(ex->ex.setActive(!ex.isActive()));
        authUserDAO.save(existingUser.get());
        return existingUser.get().isActive();
    }

    @Override
    public ResponseEntity<?> verifyPassword(PasswordVerificationRequest request) {
        Optional<User> userOpt = authUserDAO.findByUsernameOrEmail(request.getUsername(), request.getUsername());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = userOpt.get();
        boolean matches = passwordEncoder.matches(request.getCurrentPassword(), user.getPassword());

        if (matches) {
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            authUserDAO.save(user);
            return ResponseEntity.ok("Password verified and Updated");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect password");
        }
    }

    @Override
    public Boolean changePassword(String username, String password) {
        Optional<User> userOpt = authUserDAO.findByUsernameOrEmail(username,username);

        if (userOpt.isEmpty()) {
            return false;
        }
        userOpt.get().setPassword(passwordEncoder.encode(password));
        authUserDAO.save(userOpt.get());
        return true;
    }

}
