package com.carwash.order_service.service;

import com.carwash.order_service.dto.PlanDTO;
import com.carwash.order_service.exception.BadRequestException;
import com.carwash.order_service.exception.InternalServiceException;
import com.carwash.order_service.exception.ResourceNotFoundException;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.repository.PlanDAO;
import com.carwash.order_service.service.implementation.PlanServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PlanServiceImpTest {

    private PlanDAO planDAO;
    private PlanServiceImp planService;

    @BeforeEach
    void setUp() {
        planDAO = mock(PlanDAO.class);
        planService = new PlanServiceImp(planDAO, mock(RabbitTemplate.class));
    }

    private PlanDTO getSampleDTO() {
        return new PlanDTO("Premium", "Full wash", 499.0, "admin");
    }

    private Plan getSamplePlan() {
        return new Plan(new PlanDTO( "Premium", "Full wash", 499.0, "admin"));
    }

    @Test
    void testCreatePlanSuccess() {
        when(planDAO.save(any())).thenReturn(getSamplePlan());
        assertTrue(planService.createPlan(getSampleDTO()));
    }

    @Test
    void testCreatePlanFailure() {
        when(planDAO.save(any())).thenThrow(new RuntimeException("DB error"));
        assertThrows(InternalServiceException.class, () -> planService.createPlan(getSampleDTO()));
    }

    @Test
    void testCreatePlansSuccess() {
        when(planDAO.save(any())).thenReturn(getSamplePlan());
        assertTrue(planService.createPlans(List.of(getSampleDTO())));
    }

    @Test
    void testCreatePlansEmptyList() {
        assertThrows(BadRequestException.class, () -> planService.createPlans(List.of()));
    }

    @Test
    void testCreatePlansFailure() {
        when(planDAO.save(any())).thenThrow(new RuntimeException("DB error"));
        assertThrows(InternalServiceException.class, () -> planService.createPlans(List.of(getSampleDTO())));
    }

    @Test
    void testGetAllPlans() {
        when(planDAO.findAll()).thenReturn(List.of(getSamplePlan()));
        assertEquals(1, planService.getAllPlans().size());
    }

    @Test
    void testGetPlanByIdSuccess() {
        when(planDAO.findById(1L)).thenReturn(Optional.of(getSamplePlan()));
        assertEquals("Premium", planService.getPlanById(1L).getPlanName());
    }

    @Test
    void testGetPlanByIdNotFound() {
        when(planDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> planService.getPlanById(1L));
    }

    @Test
    void testDeletePlanByIdSuccess() {
        when(planDAO.findById(1L)).thenReturn(Optional.of(getSamplePlan()));
        doNothing().when(planDAO).delete(any());
        String result = planService.deletePlanByID(1L);
        assertTrue(result.contains("deleted"));
    }

    @Test
    void testDeletePlanByIdNotFound() {
        when(planDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> planService.deletePlanByID(1L));
    }

    @Test
    void testUpdatePlanSuccess() {
        Plan updated = new Plan(1L,new PlanDTO( "Updated", "Updated desc", 599.0, "admin"));
        when(planDAO.findById(1L)).thenReturn(Optional.of(getSamplePlan()));
        when(planDAO.save(any())).thenReturn(updated);

        Plan result = planService.updatePlan(updated);
        assertEquals("Updated", result.getPlanName());
    }

    @Test
    void testUpdatePlanNotFound() {
        when(planDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> planService.updatePlan(getSamplePlan()));
    }
}
