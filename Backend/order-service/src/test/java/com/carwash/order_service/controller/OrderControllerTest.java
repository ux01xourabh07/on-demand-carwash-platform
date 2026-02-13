
package com.carwash.order_service.controller;

import com.carwash.order_service.dto.OrderDTO;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService service;

    @Autowired
    private ObjectMapper objectMapper;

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

    private Order getSampleOrder() {
        Plan plan = new Plan();
        plan.setPrice(499.0);

        AddOn addOn1 = new AddOn();
        addOn1.setPrice(100.0);
        AddOn addOn2 = new AddOn();
        addOn2.setPrice(50.0);

        List<AddOn> addOns = List.of(addOn1, addOn2);

        Order order = new Order(getSampleOrderDTO(), plan, addOns);
        order.setOrderID(1L);
        order.setTotalPayment(BigDecimal.valueOf(order.getTotalPayment()));
        return order;
    }

    @Test
    void testGetOrderById() throws Exception {
        Mockito.when(service.getOrderById(1L)).thenReturn(getSampleOrder());

        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerUsername").value("gourav123"));
    }

    @Test
    void testGetAllOrders() throws Exception {
        Mockito.when(service.getAllOrders()).thenReturn(Arrays.asList(getSampleOrder()));

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].washerUsername").value("washer01"));
    }

    void testCreateOrder() throws Exception {
        OrderDTO dto = getSampleOrderDTO();
        Order order = getSampleOrder();

        Mockito.when(service.createOrder(any(OrderDTO.class))).thenReturn(order);

        mockMvc.perform(post("/api/v1/orders/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testGetOrderByCustomerUsernameAndOrderID() throws Exception {
        Mockito.when(service.getOrderByCustomerUsernameAndOrderID("gourav123", 1L)).thenReturn(getSampleOrder());

        mockMvc.perform(get("/api/v1/orders/customer/gourav123/order/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carID").value(1));
    }

    @Test
    void testGetAllOrdersByCustomerUsername() throws Exception {
        Mockito.when(service.getOrdersByCustomerUsername("gourav123")).thenReturn(List.of(getSampleOrder()));

        mockMvc.perform(get("/api/v1/orders/customer/gourav123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void testUpdateOrderStatus() throws Exception {
        Mockito.when(service.updateOrderStatus(eq(1L), eq(OrderStatus.COMPLETED))).thenReturn(true);

        mockMvc.perform(put("/api/v1/orders/order/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(OrderStatus.COMPLETED)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
