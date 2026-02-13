package com.carwash.order_service.controller;

import com.carwash.order_service.dto.PlanDTO;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.service.PlanService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlanController.class)
public class PlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlanService planService;

    @Autowired
    private ObjectMapper objectMapper;

    private PlanDTO getSamplePlanDTO() {
        PlanDTO dto = new PlanDTO();
        dto.setPlanName("Premium Wash");
        dto.setDescription("Includes interior and exterior cleaning");
        dto.setPrice(499.0);
        dto.setCreatedBy("admin");
        return dto;
    }

    private Plan getSamplePlan() {
        Plan plan = new Plan(getSamplePlanDTO());
        plan.setId(1L);
        return plan;
    }

    @Test
    void testCreatePlan() throws Exception {
        Mockito.when(planService.createPlan(any(PlanDTO.class))).thenReturn(true);

        mockMvc.perform(post("/api/v1/plans/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(getSamplePlanDTO())))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testCreateMultiplePlans() throws Exception {
        List<PlanDTO> plans = Arrays.asList(getSamplePlanDTO());
        Mockito.when(planService.createPlans(any())).thenReturn(true);

        mockMvc.perform(post("/api/v1/plans/create/all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(plans)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testGetAllPlans() throws Exception {
        List<Plan> plans = Arrays.asList(getSamplePlan());
        Mockito.when(planService.getAllPlans()).thenReturn(plans);

        mockMvc.perform(get("/api/v1/plans/all/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].planName").value("Premium Wash"));
    }

    @Test
    void testGetPlanById() throws Exception {
        Plan plan = getSamplePlan();
        Mockito.when(planService.getPlanById(1L)).thenReturn(plan);

        mockMvc.perform(get("/api/v1/plans/id/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Includes interior and exterior cleaning"));
    }

    @Test
    void testUpdatePlan() throws Exception {
        Plan updatedPlan = getSamplePlan();
        updatedPlan.setPrice(599.0);

        Mockito.when(planService.updatePlan(any(Plan.class))).thenReturn(updatedPlan);

        mockMvc.perform(put("/api/v1/plans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedPlan)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(599.0));
    }

    void testDeletePlanById() throws Exception {
        Mockito.when(planService.deletePlanByID(1L)).thenReturn("Deleted");

        mockMvc.perform(delete("/api/v1/plans/id/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted"));
    }
}
