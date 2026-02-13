package com.carwash.washer_service.service.implementaion;


import com.carwash.washer_service.config.AuthenticateServiceClient;
import com.carwash.washer_service.config.CarServiceClient;
import com.carwash.washer_service.config.OrderServiceClient;
import com.carwash.washer_service.dto.WasherDTO;
import com.carwash.washer_service.exception.*;
import com.carwash.washer_service.model.Car;
import com.carwash.washer_service.model.Order;
import com.carwash.washer_service.model.OrderStatus;
import com.carwash.washer_service.model.Washer;
import com.carwash.washer_service.repository.WasherDAO;
import com.carwash.washer_service.service.WasherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WasherServiceImpl implements WasherService {

    @Autowired
    private WasherDAO washerDAO;
    private final AuthenticateServiceClient authenticateServiceClient;

    private final OrderServiceClient orderServiceClient;

    private final CarServiceClient carServiceClient;

    public WasherServiceImpl(AuthenticateServiceClient authenticateServiceClient, OrderServiceClient orderServiceClient, CarServiceClient carServiceClient) {
        this.authenticateServiceClient = authenticateServiceClient;
        this.orderServiceClient = orderServiceClient;
        this.carServiceClient = carServiceClient;
    }

    @Override
    public WasherDTO createWasher(WasherDTO washerDTO) {
        Washer washer = new Washer(washerDTO);
        return toDTO(washerDAO.save(washer));
    }

    private WasherDTO toDTO(Washer washer) {
        return new WasherDTO(washer);

    }

    @Override
    public Washer updateWasher(String username, WasherDTO washerDTO) {
        Optional<Washer> washer= washerDAO.findByUserName(username) ;
        if(washer.isEmpty())
            throw new WasherNotFoundException("Washer not found with Username " + username);
        WasherDTO updatedWasher= authenticateServiceClient.updateUser(washerDTO).getBody();
        if(updatedWasher==null)
            throw new WasherNotFoundException("Fails to update Washer: " + username);

        washer.get().setUserName(updatedWasher.getUserName());
            washer.get().setFullName(updatedWasher.getFullName());
            washer.get().setPhoneNumber(updatedWasher.getPhoneNumber());
            washer.get().setProfileImageUrl(updatedWasher.getProfileImageUrl());
            washer.get().setEmail(updatedWasher.getEmail());
            return washerDAO.save(washer.get());
    }

    @Override
    public Washer getWasherByUsername(String username) {
       Optional<Washer> washer= washerDAO.findByUserName(username) ;
    if(washer.isEmpty())
        throw new WasherNotFoundException("Washer not found with username " + username);
    return washer.get();
    }

    @Override
    public void deactivateWasher(String username) {
        Washer washer = washerDAO.findByUserName(username)
                .orElseThrow(()->new WasherNotFoundException("Washer not found with username " + username));
        washer.setActive(false);
        washerDAO.save(washer);
    }

    @Override
    public void activateWasher(String username) {
        Washer washer = washerDAO.findByUserName(username)
                .orElseThrow(()->new WasherNotFoundException("Washer not found with username " + username));
        washer.setActive(true);
        washerDAO.save(washer);

    }

    @Override
    public List<Washer> getAllWashers() {
        return washerDAO.findAll();
    }

    private List<WasherDTO> toDTO(List<Washer> all) {
        List<WasherDTO> wash= new ArrayList<>();
        for (Washer washer : all) {
            wash.add(toDTO(washer));
        }
        return wash;
    }



    @Override
    public ResponseEntity<List<Order>> getAllPaidOrders() {
        return orderServiceClient.getAllPaidOrder();
    }

    @Override
    public ResponseEntity<Boolean> updateOrderStatus(Long orderId, OrderStatus orderStatus) {
        return orderServiceClient.updateOrderStatus(orderId, OrderStatus.READY);
    }

    @Override
    public ResponseEntity<Order> assignOrderToWasher(Long orderID, String washerUsername) {
        Washer washer = washerDAO.findByUserName(washerUsername)
                .orElseThrow(()-> new WasherNotFoundException("Washer not found with username : "+washerUsername));

        Order order = orderServiceClient.getByOrderId(orderID).getBody();

        washer.getOrderIds().add(order.getOrderID());
        washerDAO.save(washer);

       return orderServiceClient.assignWasherOrderStatus(order.getOrderID(),OrderStatus.IN_PROGRESS,washerUsername);

    }

    @Override
    public ResponseEntity<Order> getOrderByWasherAndOrderId(String washerUsername, Long orderId) {
        return orderServiceClient.getByWasherUsernameAndOrderID(washerUsername, orderId);
    }

    @Override
    public ResponseEntity<List<Order>> getAllOrdersByWasherUsername(String washerUsername) {
        return orderServiceClient.getAllOrdersByWasherUsername(washerUsername);
    }

    @Override
    public ResponseEntity<Boolean> orderReadyByWasher(Long orderID, String washerUsername) {
        Washer washer = washerDAO.findByUserName(washerUsername)
                .orElseThrow(()-> new WasherNotFoundException("Washer not found with username : "+washerUsername));

        Order order = orderServiceClient.getByOrderId(orderID).getBody();

        if(washer.getOrderIds().contains(orderID))
            return orderServiceClient.updateOrderStatus(order.getOrderID(),OrderStatus.READY);
        else
            throw new WasherNotFoundException("Invalid orderID :"+orderID);
    }

    @Override
    public ResponseEntity<Boolean> orderCompleteByWasher(Long orderID, String washerUsername)
    {
        Washer washer = washerDAO.findByUserName(washerUsername)
                .orElseThrow(()-> new WasherNotFoundException("Washer not found with username : "+washerUsername));

        Order order = orderServiceClient.getByOrderId(orderID).getBody();

        if(washer.getOrderIds().contains(orderID))
            return orderServiceClient.updateOrderStatus(order.getOrderID(),OrderStatus.COMPLETED);
        else
            throw new WasherNotFoundException("Invalid orderID :"+orderID);
    }

    @Override
    public Optional<Car> getCarsByCustomerUsernameAndCarID(String customerUsername, long carID) {
        return carServiceClient.getCarsByCustomerUsernameAndCarID(customerUsername,carID).getBody();
    }


}
