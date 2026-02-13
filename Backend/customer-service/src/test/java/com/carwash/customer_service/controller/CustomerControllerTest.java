package com.carwash.customer_service.controller;

import com.carwash.customer_service.dto.*;
import com.carwash.customer_service.model.*;
import com.carwash.customer_service.model.Order;
import com.carwash.customer_service.service.CustomerService;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.*;
import org.springframework.test.web.servlet.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Test
    void registerCustomer_shouldReturnOk() throws Exception {
        CustomerDTO dto = new CustomerDTO("user", "Name", "email@mail.com", "pass", "123", "img.png");
        when(customerService.registerCustomer(any())).thenReturn(dto);

        mockMvc.perform(post("/api/v1/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "userName": "user",
                            "fullName": "Name",
                            "email": "email@mail.com",
                            "password": "pass",
                            "phoneNumber": "123",
                            "profileImageUrl": "img.png"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void getAllCustomers_shouldReturnOk() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(new Customer()));
        mockMvc.perform(get("/api/v1"))
                .andExpect(status().isOk());
    }

    @Test
    void getCustomerByUsername_found() throws Exception {
        when(customerService.getCustomerByUsername("user")).thenReturn(Optional.of(new Customer()));
        mockMvc.perform(get("/api/v1/user"))
                .andExpect(status().isOk());
    }

    @Test
    void deactivateCustomer_shouldReturnNoContent() throws Exception {
        doNothing().when(customerService).deactivateCustomer("user");
        mockMvc.perform(put("/api/v1/deactivate/user"))
                .andExpect(status().isNoContent());
    }

    @Test
    void activateCustomer_shouldReturnNoContent() throws Exception {
        doNothing().when(customerService).activateCustomer("user");
        mockMvc.perform(put("/api/v1/activate/user"))
                .andExpect(status().isNoContent());
    }


    @Test
    void updateCustomer_shouldReturnUpdatedCustomer() throws Exception {
        Customer updated = new Customer(); updated.setUserName("user");
        when(customerService.updateCustomer(eq("user"), any())).thenReturn(updated);

        mockMvc.perform(put("/api/v1/update/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                      "userName": "user",
                      "fullName": "Updated",
                      "email": "new@mail.com",
                      "password": "pass",
                      "phoneNumber": "111",
                      "profileImageUrl": "new.png"
                    }
                    """))
                .andExpect(status().isOk());
    }

    @Test
    void getAllPlans_shouldReturnOk() throws Exception {
        when(customerService.getAllPlans()).thenReturn(List.of(new Plan()));
        mockMvc.perform(get("/api/v1/plans")).andExpect(status().isOk());
    }

    @Test
    void getAddOnById_shouldReturnOk() throws Exception {
        AddOn addOn = new AddOn(); addOn.setId(1L);
        when(customerService.getAddOnById(1L)).thenReturn(addOn);
        mockMvc.perform(get("/api/v1/addon/1")).andExpect(status().isOk());
    }

    @Test
    void getAllAddOns_shouldReturnOk() throws Exception {
        when(customerService.getAllAddOns()).thenReturn(List.of(new AddOn()));
        mockMvc.perform(get("/api/v1/all/addons")).andExpect(status().isOk());
    }

    @Test
    void getWasher_shouldReturnWasher() throws Exception {
        when(customerService.getWasherByUsername("washer")).thenReturn(new WasherDTO());
        mockMvc.perform(get("/api/v1/washer/washer")).andExpect(status().isOk());
    }


}
