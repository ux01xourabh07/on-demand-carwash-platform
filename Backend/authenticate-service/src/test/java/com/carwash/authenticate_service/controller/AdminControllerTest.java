//package com.carwash.authenticate_service.controller;
//
//import com.carwash.authenticate_service.dto.WasherDTO;
//import com.carwash.authenticate_service.model.User;
//import com.carwash.authenticate_service.model.Role;
//import com.carwash.authenticate_service.service.AuthenticatationService;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Import;
//import org.springframework.context.annotation.Primary;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.Collections;
//
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(AdminController.class)
//@Import(AdminControllerTest.MockConfig.class)
//class AdminControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private AuthenticatationService authService;
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Test
//    @WithMockUser(username = "admin", roles = {"ADMIN"})
//    void testSayHello() throws Exception {
//        mockMvc.perform(get("/api/v1/admin"))
//                .andExpect(status().isOk())
//                .andExpect(content().string("Hello I am Admin"));
//    }
//
//    @Test
//    @WithMockUser(username = "admin", roles = {"ADMIN"})
//    void testCreateWasher() throws Exception {
//        WasherDTO dto = new WasherDTO();
//        dto.setEmail("test@washer.com");
//
//        when(authService.createWasher(Mockito.any())).thenReturn(dto);
//
//        mockMvc.perform(post("/api/v1/admin/create/washer")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(dto)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.email").value("test@washer.com"));
//    }
//
//    @Test
//    @WithMockUser(username = "admin", roles = {"ADMIN"})
//    void testGetAllWasher() throws Exception {
//        User washer = new User();
//        washer.setEmail("washer@test.com");
//
//        when(authService.getTheAllUsersByRole(Role.WASHER))
//                .thenReturn(Collections.singletonList(washer));
//
//        mockMvc.perform(get("/api/v1/admin/get/all/washer"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].email").value("washer@test.com"));
//    }
//
//    @Configuration
//    static class MockConfig {
//        @Bean
//        @Primary
//        public AuthenticatationService authService() {
//            return mock(AuthenticatationService.class);
//        }
//    }
//}
