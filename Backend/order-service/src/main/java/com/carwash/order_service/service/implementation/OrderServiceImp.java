package com.carwash.order_service.service.implementation;

import com.carwash.order_service.dto.OrderDTO;
import com.carwash.order_service.exception.*;
import com.carwash.order_service.model.AddOn;
import com.carwash.order_service.model.Order;
import com.carwash.order_service.model.OrderStatus;
import com.carwash.order_service.model.Plan;
import com.carwash.order_service.repository.AddOnDAO;
import com.carwash.order_service.repository.OrderDAO;
import com.carwash.order_service.repository.PlanDAO;
import com.carwash.order_service.service.OrderService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class OrderServiceImp implements OrderService {

    private final OrderDAO orderDAO;
    private final PlanDAO planDAO;
    private final AddOnDAO addOnDAO;

    public OrderServiceImp(OrderDAO orderDAO, PlanDAO planDAO, AddOnDAO addOnDAO, RabbitTemplate rabbitTemplate) {
        this.orderDAO = orderDAO;
        this.planDAO = planDAO;
        this.addOnDAO = addOnDAO;
    }

    @Override
    public Order createOrder(OrderDTO dto) {
        try {
            Plan pack = planDAO.findById(dto.getPackageID())
                    .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

            List<AddOn> addOns = addOnDAO.findAllById(dto.getAddOnIDs());

            Order order = new Order(dto, pack, addOns);
            order.setStatus(OrderStatus.PENDING);
            return orderDAO.save(order);
        } catch (Exception ex) {
            throw new InternalServiceException("Failed to create order", ex);
        }
    }

    @Override
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    @Override
    public Order getOrderById(Long id) {
        return orderDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
    }

    @Override
    public List<Order> getOrdersByIds(List<Long> ids) {
        List<Order> orders = orderDAO.findAllById(ids);
        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("Orders not found for given IDs");
        }
        return orders;
    }

    @Override
    public Boolean updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderDAO.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        try {
            order.setStatus(status);
            orderDAO.save(order);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid order status: " + status);
        }
        return true;
    }

    @Override
    public Order getOrderByCustomerUsernameAndOrderID(String customer, Long orderId) {
        return orderDAO.findByCustomerUsernameAndOrderID(customer, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for customer username: " + customer));
    }

    @Override
    public List<Order> getOrdersByCustomerUsername(String customerUsername) {
        List<Order> orders = orderDAO.findAllByCustomerUsername(customerUsername);
        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("No orders found for customer Username: " + customerUsername);
        }
        return orders;
    }

    @Override
    public List<Order> getAllPaidOrder() {
        return orderDAO.findAllByStatus(OrderStatus.PAID)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found by PAID status"));
    }

    @Override
    public Order assignWasherOrder(Long orderID, OrderStatus orderStatus, String washerUsername) {
        Order order= orderDAO.findById(orderID)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderID));

        order.setWasherUsername(washerUsername);
        order.setStatus(orderStatus);
        return orderDAO.save(order);

    }

    @Override
    public Order getOrderByWasherUsernameAndOrderID(String washerUsername, Long orderID) {
        return orderDAO.findByWasherUsernameAndOrderID(washerUsername, orderID)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for customer username: " + washerUsername));
    }

    @Override
    public List<Order> getOrdersByWasherUsername(String washerUsername) {
        List<Order> orders = orderDAO.findAllByWasherUsername(washerUsername);
        if (orders.isEmpty()) {
            throw new ResourceNotFoundException("No orders found for customer Username: " + washerUsername);
        }
        return orders;
    }


}
