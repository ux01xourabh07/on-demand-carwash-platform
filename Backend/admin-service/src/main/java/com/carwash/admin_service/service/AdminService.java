package com.carwash.admin_service.service;

import com.carwash.admin_service.exception.ExternalServiceException;
import com.carwash.admin_service.exception.ResourceNotFoundException;
import com.carwash.admin_service.client.*;
import com.carwash.admin_service.dto.*;
import com.carwash.admin_service.model.*;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdminService {

    private final AddOnsServiceClient addOnsClient;
    private final AuthenticateServiceClient authClient;
    private final CarServiceClient carClient;
    private final CustomerServiceClient customerClient;
    private final OrderServiceClient orderClient;
    private final PlanServiceClient planClient;
    private final WasherServiceClient washerClient;
    private final PaymentServiceClient paymentServiceClient;

    // ---------- Add-On Methods ----------

    @Operation(summary = "Fetch all Add-Ons")
    public List<AddOn> getAllAddOns() {
        try {
            return addOnsClient.getAllAddOns();
        } catch (Exception e) {
            log.error("Failed to fetch add-ons", e);
            throw new ExternalServiceException("Unable to retrieve add-ons", e);
        }
    }

    @Operation(summary = "Create single Add-On")
    public AddOnDTO createAddOn(AddOnDTO addOnDTO) {
        try {
            return addOnsClient.createAddon(addOnDTO).getBody();
        } catch (Exception e) {
            log.error("Failed to create add-on", e);
            throw new ExternalServiceException("Unable to create add-on", e);
        }
    }

    @Operation(summary = "Create multiple Add-Ons")
    public List<AddOnDTO> createAllAddOns(List<AddOnDTO> addOnDTOs) {
        try {
            return addOnsClient.createAllAddon(addOnDTOs).getBody();
        } catch (Exception e) {
            log.error("Failed to create multiple add-ons", e);
            throw new ExternalServiceException("Unable to create multiple add-ons", e);
        }
    }

    @Operation(summary = "Get Add-On by ID")
    public AddOn getAddOnById(Long id) {
        try {
            return addOnsClient.getAddOnById(id).getBody();
        } catch (Exception e) {
            log.error("Add-on not found by ID: {}", id, e);
            throw new ResourceNotFoundException("Add-on not found with ID " + id);
        }
    }

    @Operation(summary = "Update Add-On")
    public AddOnDTO updateAddOn(Long id, AddOn addOnDetails) {
        try {
            return addOnsClient.updateAddOn(id, addOnDetails).getBody();
        } catch (Exception e) {
            log.error("Failed to update add-on with ID: {}", id, e);
            throw new ExternalServiceException("Unable to update add-on with ID " + id, e);
        }
    }

    @Operation(summary = "Active Or Reactive Add-On")
    public Boolean ActiveOrReactiveAddOn(Long id) {
        try {
            return addOnsClient.toggleAddonActiveStatus(id).getBody();
        } catch (Exception e) {
            log.error("Failed to delete add-on with ID: {}", id, e);
            throw new ExternalServiceException("Unable to delete add-on with ID " + id, e);
        }
    }

    // ---------- Washer Methods ----------

    @Operation(summary = "Create Washer")
    public Washer createWasher(SignupRequest washer) {
        try {
            return authClient.createWasher(washer);
        } catch (Exception e) {
            log.error("Failed to create washer", e);
            throw new ExternalServiceException("Unable to create washer", e);
        }
    }

    @Operation(summary = "Get all Washers")
    public List<Washer> getAllWashers() {
        try {
            return washerClient.getAllWashers();
        } catch (Exception e) {
            log.error("Failed to get all washers", e);
            throw new ExternalServiceException("Unable to retrieve washers", e);
        }
    }

    @Operation(summary = "Get Washer by Username")
    public WasherDTO getWasherByUsername(String username) {
        try {
            return washerClient.getWasherByUsername(username);
        } catch (Exception e) {
            log.error("Failed to get washer", e);
            throw new ExternalServiceException("Unable to retrieve washer", e);
        }
    }

    @Operation(summary = "Activate Washer")
    public void activateWasher(String username) {
        try {
            authClient.activateWasher(username);
            washerClient.activateWasher(username);
        } catch (Exception e) {
            log.error("Failed to activate washer: {}", username, e);
            throw new ExternalServiceException("Unable to activate washer", e);
        }
    }

    @Operation(summary = "Deactivate Washer")
    public void deactivateWasher(String username) {
        try {
            authClient.deactivateWasher(username);
            washerClient.deactivateWasher(username);
        } catch (Exception e) {
            log.error("Failed to deactivate washer: {}", username, e);
            throw new ExternalServiceException("Unable to deactivate washer", e);
        }
    }

    @Operation(summary = "Assign Order to Washer")
    public Order assignOrderToWasher(Long orderID,String username) {
        try {
            return washerClient.acceptOrderByWasher(orderID,username).getBody();
        } catch (Exception e) {
            log.error("Failed to assign order to washer", e);
            throw new ExternalServiceException("Unable to assign order to washer", e);
        }
    }

    // ---------- Customer Methods ----------



    public List<Customer> getAllCustomers() {
        try {
            return customerClient.getAllCustomers().getBody();
        } catch (Exception e) {
            log.error("Failed to get customers", e);
            throw new ExternalServiceException("Unable to retrieve customers", e);
        }
    }

    public ResponseEntity<Customer> getCustomerByUsername(String username) {
        try {
            return customerClient.getCustomerByUsername(username);
        } catch (Exception e) {
            log.error("Failed to get customer by username: {}", username, e);
            throw new ExternalServiceException("Unable to retrieve customer", e);
        }
    }

    public ResponseEntity<Customer> updateCustomer(String username, CustomerDTO customerDTO) {
        try {
            return customerClient.updateCustomer(username, customerDTO);
        } catch (Exception e) {
            log.error("Failed to update customer: {}", username, e);
            throw new ExternalServiceException("Unable to update customer", e);
        }
    }

    public WasherDTO updateWasher(String username, WasherDTO washerDTO) {
        try {
            return washerClient.updateWasher(username, washerDTO);
        } catch (Exception e) {
            log.error("Failed to update washer: {}", username, e);
            throw new ExternalServiceException("Unable to update washer", e);
        }
    }

    public void activateCustomer(String username) {
        try {
            authClient.activateCustomer(username);
            customerClient.activateCustomer(username);
        } catch (Exception e) {
            log.error("Failed to activate customer: {}", username, e);
            throw new ExternalServiceException("Unable to activate customer", e);
        }
    }

    public void deactivateCustomer(String username) {
        try {
            authClient.deactivateCustomer(username);
            customerClient.deactivateCustomer(username);
        } catch (Exception e) {
            log.error("Failed to deactivate customer: {}", username, e);
            throw new ExternalServiceException("Unable to deactivate customer", e);
        }
    }



    // ---------- Car Methods ----------

    @Operation(summary = "Get all Cars")
    public List<Car> getAllCars() {
        try {
            return carClient.getAllCars().getBody();
        } catch (Exception e) {
            log.error("Failed to get all cars", e);
            throw new ExternalServiceException("Unable to retrieve cars", e);
        }
    }

    @Operation(summary = "Get Cars by Customer Username")
    public List<Car> getCarsByCustomerUsername(String username) {
        try {
            return carClient.getAllCarsByCustomerUsername(username).getBody();
        } catch (Exception e) {
            log.error("Failed to get cars for customer {}", username, e);
            throw new ExternalServiceException("Unable to get customer cars", e);
        }
    }

    // ---------- Order Methods ----------



    public List<Order> getAllOrders() {
        try {
            return orderClient.getAll().getBody();
        } catch (Exception e) {
            log.error("Failed to fetch orders", e);
            throw new ExternalServiceException("Unable to retrieve orders", e);
        }
    }

    public Boolean updateOrderStatus(Long orderId, OrderStatus status) {
        try {
            return orderClient.updateOrderStatus(orderId, status).getBody();
        } catch (Exception e) {
            log.error("Failed to update order status", e);
            throw new ExternalServiceException("Unable to update order status", e);
        }
    }

    public ResponseEntity<Order> getOrderById(Long id) {
        try {
            return orderClient.getById(id);
        } catch (Exception e) {
            log.error("Failed to fetch order by ID", e);
            throw new ExternalServiceException("Unable to retrieve order by ID", e);
        }
    }

    public ResponseEntity<Order> getOrderByCustomerAndOrderId(String customerUsername, Long orderID) {
        try {
            return orderClient.getByCustomerUsernameAndOrderID(customerUsername, orderID);
        } catch (Exception e) {
            log.error("Failed to fetch order by customer and ID", e);
            throw new ExternalServiceException("Unable to retrieve order", e);
        }
    }

    public ResponseEntity<List<Order>> getAllOrdersByCustomer(String customerUsername) {
        try {
            return orderClient.getAllOrdersByCustomerUsername(customerUsername);
        } catch (Exception e) {
            log.error("Failed to fetch orders by customer", e);
            throw new ExternalServiceException("Unable to retrieve customer orders", e);
        }
    }



    // ---------- Plan Methods ----------

    @Operation(summary = "Get all Plans")
    public List<Plan> getAllPlans() {
        try {
            return planClient.getAll().getBody();
        } catch (Exception e) {
            log.error("Failed to retrieve plans", e);
            throw new ExternalServiceException("Unable to fetch plans", e);
        }
    }

    @Operation(summary = "Get Plans By ID")
    public Plan getPlansByID(Long id) {
        try {
            return planClient.getById(id).getBody();
        } catch (Exception e) {
            log.error("Failed to retrieve plans", e);
            throw new ExternalServiceException("Unable to fetch plans", e);
        }
    }

    @Operation(summary = "Create Plan")
    public Boolean createPlan(PlanDTO planDTO) {
        try {
            return planClient.create(planDTO).getBody();
        } catch (Exception e) {
            log.error("Failed to create plan", e);
            throw new ExternalServiceException("Unable to create plan", e);
        }
    }

    @Operation(summary = "Create Multiple Plans")
    public Boolean createAllPlan(List<PlanDTO> planDTO) {
        try {
            return planClient.create(planDTO).getBody();
        } catch (Exception e) {
            log.error("Failed to create plan", e);
            throw new ExternalServiceException("Unable to create plan", e);
        }
    }

    @Operation(summary = "Active or Deactivate Plan by ID")
    public Boolean ActiveOrReactivePlan(Long id) {
        try {
            return planClient.togglePlanActiveStatus(id).getBody();
        } catch (Exception e) {
            log.error("Failed to delete plan with ID: {}", id, e);
            throw new ExternalServiceException("Unable to delete plan", e);
        }
    }


    @Operation(summary = "Create new Admin")
    public String createNewAdmin(SignupRequest signupRequest) {
        try {
            boolean isAdd=authClient.addAdmin(signupRequest);
            if(isAdd) {
                return "Admin have been created";
            }
            else throw new ExternalServiceException("Unable to create new Admin");

        } catch (Exception e) {
            log.error("Failed to create washer", e);
            throw new ExternalServiceException("Unable to create new Admin", e);
        }
    }

    public Plan updatePlan(Plan plan) {

        try {
            return planClient.update(plan).getBody();
        } catch (Exception e) {
            log.error("Failed to update plan with ID: {}", plan.getId(), e);
            throw new ExternalServiceException("Unable to update plan", e);
        }
    }

    public List<User> getAllAdmin() {
        return authClient.getAllAdmin();
    }

    public ResponseEntity<User> updateAdmin(User user) {

        return authClient.updateUser(user);
    }

    public Boolean ActiveOrReactiveAdmin(String username) {
        return authClient.ActiveOrReactiveAdmin(username).getBody();
    }

    public List<PaymentRecord> getAllPayment() {
        return paymentServiceClient.getAllPayment().getBody();

    }
}
