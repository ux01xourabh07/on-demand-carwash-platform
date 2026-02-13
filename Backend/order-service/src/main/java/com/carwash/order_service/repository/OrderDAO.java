package com.carwash.order_service.repository;


import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderDAO extends JpaRepository<Order, Long> {

    List<Order> findAllByCustomerUsername(String customerUsername);

    Optional<Order> findByCustomerUsernameAndOrderID(String customerUsername, Long orderId);

    Optional <List<Order>>  findAllByStatus(OrderStatus orderStatus);

    Optional<Order> findByWasherUsernameAndOrderID(String washerUsername, Long orderID);

    List<Order> findAllByWasherUsername(String washerUsername);
}
