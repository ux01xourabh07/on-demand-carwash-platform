package com.carwash.order_service.service;

import com.carwash.order_service.dto.OrderDTO;
import com.carwash.order_service.exception.InternalServiceException;
import com.carwash.order_service.exception.ResourceNotFoundException;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.repository.AddOnDAO;
import com.carwash.order_service.repository.OrderDAO;
import com.carwash.order_service.repository.PlanDAO;
import com.carwash.order_service.service.implementation.OrderServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class OrderServiceImpTest {

    private OrderDAO orderDAO;
    private PlanDAO planDAO;
    private AddOnDAO addOnDAO;
    private OrderServiceImp orderService;

    @BeforeEach
    void setUp() {
        orderDAO = mock(OrderDAO.class);
        planDAO = mock(PlanDAO.class);
        addOnDAO = mock(AddOnDAO.class);
        orderService = new OrderServiceImp(orderDAO, planDAO, addOnDAO, null);
    }

    private OrderDTO getSampleOrderDTO() {
        OrderDTO dto = new OrderDTO();
        dto.setCustomerUsername("gourav123");
        dto.setWasherUsername("washer01");
        dto.setCarID(1L);
        dto.setPackageID(101L);
        dto.setAddOnIDs(List.of(201L, 202L));
        dto.setStatus(OrderStatus.PENDING);
        dto.setScheduledDate(LocalDateTime.now().plusDays(1));
        return dto;
    }

    private Plan getSamplePlan() {
        Plan plan = new Plan();
        plan.setId(101L);
        plan.setPlanName("Premium");
        plan.setPrice(499.0);
        return plan;
    }

    private AddOn getSampleAddOn() {
        AddOn addOn = new AddOn();
        addOn.setId(201L);
        addOn.setName("Perfume");
        addOn.setPrice(50.0);
        return addOn;
    }

    private Order getSampleOrder() {
        return new Order(getSampleOrderDTO(), getSamplePlan(), List.of(getSampleAddOn()));
    }

    @Test
    void testCreateOrderSuccess() {
        OrderDTO dto = getSampleOrderDTO();
        Plan plan = getSamplePlan();
        List<AddOn> addOns = List.of(getSampleAddOn());
        Order order = getSampleOrder();

        when(planDAO.findById(dto.getPackageID())).thenReturn(Optional.of(plan));
        when(addOnDAO.findAllById(dto.getAddOnIDs())).thenReturn(addOns);
        when(orderDAO.save(any(Order.class))).thenReturn(order);

        Order result = orderService.createOrder(dto);
        assertEquals("gourav123", result.getCustomerUsername());
    }

    @Test
    void testCreateOrderThrowsException() {
        when(planDAO.findById(any())).thenThrow(new RuntimeException("DB error"));
        assertThrows(InternalServiceException.class, () -> orderService.createOrder(getSampleOrderDTO()));
    }

    @Test
    void testGetAllOrders() {
        when(orderDAO.findAll()).thenReturn(List.of(getSampleOrder()));
        List<Order> orders = orderService.getAllOrders();
        assertFalse(orders.isEmpty());
    }

    @Test
    void testGetOrderByIdSuccess() {
        when(orderDAO.findById(1L)).thenReturn(Optional.of(getSampleOrder()));
        Order order = orderService.getOrderById(1L);
        assertEquals("gourav123", order.getCustomerUsername());
    }

    @Test
    void testGetOrderByIdNotFound() {
        when(orderDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(1L));
    }

    @Test
    void testGetOrdersByIdsSuccess() {
        when(orderDAO.findAllById(List.of(1L, 2L))).thenReturn(List.of(getSampleOrder()));
        List<Order> orders = orderService.getOrdersByIds(List.of(1L, 2L));
        assertFalse(orders.isEmpty());
    }

    @Test
    void testGetOrdersByIdsNotFound() {
        when(orderDAO.findAllById(any())).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByIds(List.of(1L)));
    }

    @Test
    void testUpdateOrderStatusSuccess() {
        Order order = getSampleOrder();
        when(orderDAO.findById(1L)).thenReturn(Optional.of(order));
        when(orderDAO.save(any())).thenReturn(order);

        Boolean result = orderService.updateOrderStatus(1L, OrderStatus.COMPLETED);
        assertTrue(result);
    }

    @Test
    void testUpdateOrderStatusNotFound() {
        when(orderDAO.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.updateOrderStatus(1L, OrderStatus.CANCELLED));
    }

    @Test
    void testGetOrderByCustomerUsernameAndOrderIDSuccess() {
        when(orderDAO.findByCustomerUsernameAndOrderID("gourav123", 1L)).thenReturn(Optional.of(getSampleOrder()));
        Order order = orderService.getOrderByCustomerUsernameAndOrderID("gourav123", 1L);
        assertEquals("gourav123", order.getCustomerUsername());
    }

    @Test
    void testGetOrderByCustomerUsernameAndOrderIDNotFound() {
        when(orderDAO.findByCustomerUsernameAndOrderID("gourav123", 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderByCustomerUsernameAndOrderID("gourav123", 1L));
    }

    @Test
    void testGetOrdersByCustomerUsernameSuccess() {
        when(orderDAO.findAllByCustomerUsername("gourav123")).thenReturn(List.of(getSampleOrder()));
        List<Order> orders = orderService.getOrdersByCustomerUsername("gourav123");
        assertFalse(orders.isEmpty());
    }

    @Test
    void testGetOrdersByCustomerUsernameNotFound() {
        when(orderDAO.findAllByCustomerUsername("gourav123")).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByCustomerUsername("gourav123"));
    }
}