//package com.carwash.authenticate_service.controller;
//
//import com.carwash.authenticate_service.dto.JWTAuthenticationResponse;
//import com.carwash.authenticate_service.dto.SignInRequest;
//import com.carwash.authenticate_service.dto.SignupRequest;
//import com.carwash.authenticate_service.dto.RefreshTokenRequest;
//import com.carwash.authenticate_service.model.User;
//import com.carwash.authenticate_service.service.AuthenticatationService;
//import com.carwash.authenticate_service.config.CustomerServiceClient;
//import com.carwash.authenticate_service.config.WasherServiceClient;
//
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(AuthController.class)
//class AuthControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private AuthenticatationService authService;
//
//    @MockBean
//    private CustomerServiceClient customerServiceClient;
//
//    @MockBean
//    private WasherServiceClient washerServiceClient;
//
//    private final ObjectMapper mapper = new ObjectMapper();
//
//    @Test
//    void testSignup() throws Exception {
//        SignupRequest request = new SignupRequest();
//        request.setUserName("test");
//        request.setEmail("test@user.com");
//        request.setPassword("password");
//
//        User response = new User();
//        response.setEmail("test@user.com");
//
//        Mockito.when(authService.signup(Mockito.any())).thenReturn(response);
//
//        mockMvc.perform(post("/api/v1/signup")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(mapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.email").value("test@user.com"));
//    }
//
//    @Test
//    void testSignin() throws Exception {
//        SignInRequest request = new SignInRequest();
//        request.setUsernameOrEmail("user@test.com");
//        request.setPassword("password");
//
//        JWTAuthenticationResponse response = new JWTAuthenticationResponse();
//        response.setToken("mock-token");
//
//        Mockito.when(authService.signin(Mockito.any())).thenReturn(response);
//
//        mockMvc.perform(post("/api/v1/signin")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(mapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.token").value("mock-token"));
//    }
//
//    @Test
//    void testRefreshToken() throws Exception {
//        RefreshTokenRequest request = new RefreshTokenRequest();
//        request.setToken("refresh");
//
//        JWTAuthenticationResponse response = new JWTAuthenticationResponse();
//        response.setToken("new-token");
//
//        Mockito.when(authService.refreshToken(Mockito.any())).thenReturn(response);
//
//        mockMvc.perform(post("/api/v1/refresh")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(mapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.token").value("new-token"));
//    }
//}
