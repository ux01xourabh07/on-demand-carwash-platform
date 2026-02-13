package com.carwash.washer_service.controller;

import com.carwash.washer_service.dto.WasherDTO;
import com.carwash.washer_service.model.Order;
import com.carwash.washer_service.model.OrderStatus;
import com.carwash.washer_service.model.Washer;
import com.carwash.washer_service.service.WasherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WasherControllerTest {

    @Mock
    private WasherService washerService;

    @InjectMocks
    private WasherController washerController;

    private WasherDTO washerDTO;
    private Washer washer;
    private Order order;

    @BeforeEach
    void setUp() {
        washerDTO = new WasherDTO();
        washerDTO.setUserName("testWasher");
        washerDTO.setFullName("Test Washer");
        washerDTO.setEmail("test@example.com");

        washer = new Washer();
        washer.setUserName("testWasher");
        washer.setFullName("Test Washer");
        washer.setEmail("test@example.com");

        order = new Order();
        order.setOrderID(1L);
        order.setStatus(OrderStatus.PENDING);
    }

    @Test
    void createWasher_ShouldReturnCreatedWasher() {
        when(washerService.createWasher(washerDTO)).thenReturn(washerDTO);

        WasherDTO result = washerController.createWasher(washerDTO);

        assertEquals(washerDTO, result);
        verify(washerService, times(1)).createWasher(washerDTO);
    }

    @Test
    void getAllWashers_ShouldReturnWasherList() {
        List<Washer> washers = Arrays.asList(washer);
        when(washerService.getAllWashers()).thenReturn(washers);

        List<Washer> result = washerController.getAllWashers();

        assertEquals(1, result.size());
        assertEquals(washer, result.get(0));
        verify(washerService, times(1)).getAllWashers();
    }

    @Test
    void getWasherByUsername_ShouldReturnWasher() {
        when(washerService.getWasherByUsername("testWasher")).thenReturn(washer);

        Washer result = washerController.getWasherByUsername("testWasher");

        assertEquals(washer, result);
        verify(washerService, times(1)).getWasherByUsername("testWasher");
    }

    @Test
    void updateWasher_ShouldReturnUpdatedWasher() {
        when(washerService.updateWasher("testWasher", washerDTO)).thenReturn(washer);

        Washer result = washerController.updateWasher("testWasher", washerDTO);

        assertEquals(washer, result);
        verify(washerService, times(1)).updateWasher("testWasher", washerDTO);
    }

    @Test
    void deactivateWasher_ShouldReturnNoContent() {
        doNothing().when(washerService).deactivateWasher("testWasher");

        ResponseEntity<Void> response = washerController.deactivateWasher("testWasher");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(washerService, times(1)).deactivateWasher("testWasher");
    }

    @Test
    void activateWasher_ShouldReturnNoContent() {
        doNothing().when(washerService).activateWasher("testWasher");

        ResponseEntity<Void> response = washerController.activateWasher("testWasher");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(washerService, times(1)).activateWasher("testWasher");
    }

    @Test
    void getAllPaidOrders_ShouldReturnOrderList() {
        List<Order> orders = Arrays.asList(order);
        when(washerService.getAllPaidOrders()).thenReturn(ResponseEntity.ok(orders));

        ResponseEntity<List<Order>> response = washerController.getAllPaidOrders();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(washerService, times(1)).getAllPaidOrders();
    }

    @Test
    void acceptOrderByWasher_ShouldReturnOrder() {
        when(washerService.assignOrderToWasher(1L, "testWasher"))
                .thenReturn(ResponseEntity.ok(order));

        ResponseEntity<Order> response = washerController.acceptOrderByWasher(1L, "testWasher");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(order, response.getBody());
        verify(washerService, times(1)).assignOrderToWasher(1L, "testWasher");
    }

    @Test
    void orderReadyByWasher_ShouldReturnBoolean() {
        when(washerService.orderReadyByWasher(1L, "testWasher"))
                .thenReturn(ResponseEntity.ok(true));

        ResponseEntity<Boolean> response = washerController.orderReadyByWasher(1L, "testWasher");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(washerService, times(1)).orderReadyByWasher(1L, "testWasher");
    }

    @Test
    void orderCompleteByWasher_ShouldReturnBoolean() {
        when(washerService.orderCompleteByWasher(1L, "testWasher"))
                .thenReturn(ResponseEntity.ok(true));

        ResponseEntity<Boolean> response = washerController.orderCompleteByWasher(1L, "testWasher");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(washerService, times(1)).orderCompleteByWasher(1L, "testWasher");
    }

    @Test
    void getOrderByWasherAndOrderId_ShouldReturnOrder() {
        when(washerService.getOrderByWasherAndOrderId("testWasher", 1L))
                .thenReturn(ResponseEntity.ok(order));

        ResponseEntity<Order> response = washerController.getOrderByWasherAndOrderId("testWasher", 1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(order, response.getBody());
        verify(washerService, times(1)).getOrderByWasherAndOrderId("testWasher", 1L);
    }

    @Test
    void getAllOrdersByWasherUsername_ShouldReturnOrderList() {
        List<Order> orders = Arrays.asList(order);
        when(washerService.getAllOrdersByWasherUsername("testWasher"))
                .thenReturn(ResponseEntity.ok(orders));

        ResponseEntity<List<Order>> response = washerController.getAllOrdersByWasherUsername("testWasher");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(washerService, times(1)).getAllOrdersByWasherUsername("testWasher");
    }
}