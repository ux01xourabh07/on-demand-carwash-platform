package com.carwash.order_service.service;


import com.carwash.order_service.dto.OrderDTO;
import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;

import java.util.List;

public interface OrderService {
    Order createOrder(OrderDTO dto);
    List<Order> getAllOrders();
    Order getOrderById(Long id);
    List<Order> getOrdersByIds(List<Long> ids);

    Boolean updateOrderStatus(Long orderId, OrderStatus status);

    Order getOrderByCustomerUsernameAndOrderID(String customerUsername, Long orderID);

    List<Order> getOrdersByCustomerUsername(String customerUsername);

    List<Order> getAllPaidOrder();

    Order assignWasherOrder(Long orderID, OrderStatus orderStatus, String washerUsername);

    Order getOrderByWasherUsernameAndOrderID(String washerUsername, Long orderID);

    List<Order> getOrdersByWasherUsername(String washerUsername);
}
