package com.carwash.order_service.controller;

import com.carwash.order_service.dto.AddOnDTO;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.service.AddOnService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AddOnController.class)
public class AddOnControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddOnService addOnService;

    @Autowired
    private ObjectMapper objectMapper;

    private AddOnDTO getSampleAddOnDTO() {
        return new AddOnDTO(1L, "Interior Cleaning", "Thorough cleaning of car interiors", 299.0);
    }

    private AddOn getSampleAddOn() {
        AddOnDTO dto = getSampleAddOnDTO();
        return new AddOn(dto);
    }

    @Test
    void testGetAllAddOns() throws Exception {
        List<AddOn> addOns = Arrays.asList(getSampleAddOn());
        Mockito.when(addOnService.getAllAddOns()).thenReturn(addOns);

        mockMvc.perform(get("/api/v1/addons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Interior Cleaning"));
    }

    @Test
    void testCreateAllAddOns() throws Exception {
        List<AddOnDTO> addOns = Arrays.asList(getSampleAddOnDTO());
        Mockito.when(addOnService.createAllAddOn(any())).thenReturn(addOns);

        mockMvc.perform(post("/api/v1/addons/create/all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addOns)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(299.0));
    }

    @Test
    void testCreateSingleAddOn() throws Exception {
        AddOnDTO dto = getSampleAddOnDTO();
        Mockito.when(addOnService.createAddOn(any(AddOnDTO.class))).thenReturn(dto);

        mockMvc.perform(post("/api/v1/addons/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Thorough cleaning of car interiors"));
    }

    @Test
    void testGetAddOnById() throws Exception {
        AddOn dto = new AddOn(getSampleAddOnDTO());
        Mockito.when(addOnService.getAddOnById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/addons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Interior Cleaning"));
    }



    @Test
    void testUpdateAddOn() throws Exception {
        AddOn updatedAddOn = getSampleAddOn();
        updatedAddOn.setPrice(349.0);
        AddOnDTO updatedDTO = new AddOnDTO(updatedAddOn);

        Mockito.when(addOnService.updateAddOn(eq(1L), any(AddOn.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/v1/addons/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedAddOn)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(349.0));
    }

    void testDeleteAddOn() throws Exception {
        AddOnDTO deletedDTO = getSampleAddOnDTO();
        Mockito.when(addOnService.deleteAddOn(1L)).thenReturn(deletedDTO);

        mockMvc.perform(delete("/api/v1/addons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Interior Cleaning"));
    }
}
