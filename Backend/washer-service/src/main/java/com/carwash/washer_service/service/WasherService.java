package com.carwash.washer_service.service;



import com.carwash.washer_service.dto.WasherDTO;
import com.carwash.washer_service.model.Car;
import com.carwash.washer_service.model.Order;
import com.carwash.washer_service.model.OrderStatus;
import com.carwash.washer_service.model.Washer;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public interface WasherService {
    WasherDTO createWasher(WasherDTO washerDTO);
    Washer updateWasher(String username, WasherDTO washerDTO);
    List<Washer> getAllWashers();
    Washer getWasherByUsername(String username);

    void deactivateWasher(String username);

    void activateWasher(String username);


    ResponseEntity<List<Order>> getAllPaidOrders();

    ResponseEntity<Boolean> updateOrderStatus(Long orderId, OrderStatus orderStatus);

    ResponseEntity<Order> assignOrderToWasher(Long orderID, String washerUsername);

    ResponseEntity<Order> getOrderByWasherAndOrderId(String washerUsername, Long orderId);

    ResponseEntity<List<Order>> getAllOrdersByWasherUsername(String washerUsername);

    ResponseEntity<Boolean> orderReadyByWasher(Long orderID, String washerUsername);

    ResponseEntity<Boolean> orderCompleteByWasher(Long orderID, String washerUsername);

    Optional<Car> getCarsByCustomerUsernameAndCarID(String customerUsername, long carID);
}
