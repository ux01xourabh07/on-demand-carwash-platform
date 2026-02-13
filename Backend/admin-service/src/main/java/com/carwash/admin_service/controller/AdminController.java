package com.carwash.admin_service.controller;

import com.carwash.admin_service.service.AdminService;
import com.carwash.admin_service.dto.*;
import com.carwash.admin_service.model.*;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final AdminService adminService;

    // ------------------ Add-On APIs ------------------

    @Operation(summary = "Get all Add-Ons")
    @GetMapping("/addons")
    public ResponseEntity<List<AddOn>> getAllAddOns() {
        log.info("Fetching all add-ons");
        return ResponseEntity.ok(adminService.getAllAddOns());
    }

    @Operation(summary = "Create a new Add-On")
    @PostMapping("/addons")
    public ResponseEntity<AddOnDTO> createAddOn(@RequestBody AddOnDTO addOnDTO) {
        log.info("Creating new add-on: {}", addOnDTO);
        return ResponseEntity.ok(adminService.createAddOn(addOnDTO));
    }

    @Operation(summary = "Create multiple Add-Ons")
    @PostMapping("/addons/bulk")
    public ResponseEntity<List<AddOnDTO>> createAllAddOns(@RequestBody List<AddOnDTO> addOnDTOs) {
        log.info("Creating multiple add-ons");
        return ResponseEntity.ok(adminService.createAllAddOns(addOnDTOs));
    }

    @Operation(summary = "Get Add-On by ID")
    @GetMapping("/addons/{id}")
    public ResponseEntity<AddOn> getAddOnById(@PathVariable Long id) {
        log.info("Fetching add-on with ID: {}", id);
        return ResponseEntity.ok(adminService.getAddOnById(id));
    }

    @Operation(summary = "Update Add-On by ID")
    @PutMapping("/addons/{id}")
    public ResponseEntity<AddOnDTO> updateAddOn(@PathVariable Long id, @RequestBody AddOn addOnDetails) {
        log.info("Updating add-on with ID: {}", id);
        return ResponseEntity.ok(adminService.updateAddOn(id, addOnDetails));
    }

    @Operation(summary = "Active or Reactive Add-On by ID")
    @PutMapping("/addons/{id}/toggle")
    public ResponseEntity<Boolean> ActiveOrReactiveAddOn(@PathVariable Long id) {
        log.info("Active or Reactive Add-On add-on with ID: {}", id);
        return ResponseEntity.ok(adminService.ActiveOrReactiveAddOn(id));
    }

    // ------------------ Washer APIs ------------------

    @Operation(summary = "Create new Washer")
    @PostMapping("/washer")
    public ResponseEntity<Washer> createWasher(@RequestBody SignupRequest washer) {
        log.info("Creating washer: {}", washer.getUserName());
        return ResponseEntity.ok(adminService.createWasher(washer));
    }

    @Operation(summary = "Get all Washers")
    @GetMapping("/washer")
    public ResponseEntity<List<Washer>> getAllWashers() {
        log.info("Fetching all washers");
        return ResponseEntity.ok(adminService.getAllWashers());
    }

    @Operation(summary = "Get Washer By Username")
    @GetMapping("/washer/{username}")
    public ResponseEntity<WasherDTO> getWasherByUsername(@PathVariable String username) {
        log.info("Fetching washer by Username");
        return ResponseEntity.ok(adminService.getWasherByUsername(username));
    }

    @Operation(summary = "Update Washer by Username")
    @PutMapping("/washer/{username}/update")
    public WasherDTO updateWasher(
            @PathVariable String username,
            @RequestBody WasherDTO washerDTO) {
        log.info("Updating Washer: {}", username);
        return adminService.updateWasher(username, washerDTO);
    }

    @Operation(summary = "Activate Washer")
    @PutMapping("/washer/activate/{username}")
    public ResponseEntity<Void> activateWasher(@PathVariable String username) {
        log.info("Activating washer: {}", username);
        adminService.activateWasher(username);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Deactivate Washer")
    @PutMapping("/washer/deactivate/{username}")
    public ResponseEntity<Void> deactivateWasher(@PathVariable String username) {
        log.info("Deactivating washer: {}", username);
        adminService.deactivateWasher(username);
        return ResponseEntity.ok().build();
    }


    // ------------------ Customer APIs ------------------



    @Operation(summary = "Get all Customers")
    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        log.info("Fetching all customers");
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    @Operation(summary = "Get Customer by Username")
    @GetMapping("/customers/{username}")
    public ResponseEntity<Customer> getCustomerByUsername(@PathVariable String username) {
        log.info("Fetching customer by username: {}", username);
        return adminService.getCustomerByUsername(username);
    }

    @Operation(summary = "Update Customer by Username")
    @PutMapping("/customers/{username}/update")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable String username,
            @RequestBody CustomerDTO customerDTO) {
        log.info("Updating customer: {}", username);
        return adminService.updateCustomer(username, customerDTO);
    }

    @Operation(summary = "Activate Customer")
    @PutMapping("/customers/activate/{username}")
    public ResponseEntity<Void> activateCustomer(@PathVariable String username) {
        log.info("Activating customer: {}", username);
        adminService.activateCustomer(username);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Deactivate Customer")
    @PutMapping("/customers/deactivate/{username}")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable String username) {
        log.info("Deactivating customer: {}", username);
        adminService.deactivateCustomer(username);
        return ResponseEntity.ok().build();
    }



    // ------------------ Car APIs ------------------

    @Operation(summary = "Get all Cars")
    @GetMapping("/cars")
    public ResponseEntity<List<Car>> getAllCars() {
        log.info("Fetching all cars");
        return ResponseEntity.ok(adminService.getAllCars());
    }

    @Operation(summary = "Get Cars by Customer Username")
    @GetMapping("/cars/customer/{username}")
    public ResponseEntity<List<Car>> getCarsByCustomerUsername(@PathVariable String username) {
        log.info("Fetching cars for customer: {}", username);
        return ResponseEntity.ok(adminService.getCarsByCustomerUsername(username));
    }

    // ------------------ Order APIs ------------------



    @Operation(summary = "Get all Orders")
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        log.info("Fetching all orders");
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    @Operation(summary = "Update Order Status")
    @PutMapping("/orders/status/{orderId}")
    public ResponseEntity<Boolean> updateOrderStatus(@PathVariable Long orderId, @RequestParam OrderStatus status) {
        log.info("Updating order {} to status {}", orderId, status);
        return ResponseEntity.ok(adminService.updateOrderStatus(orderId, status));
    }

    @Operation(summary = "Get Order by ID")
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        log.info("Fetching order by ID: {}", id);
        return adminService.getOrderById(id);
    }

    @Operation(summary = "Get Order by Customer Username and Order ID")
    @GetMapping("/orders/customer/{customerUsername}/order/{orderID}")
    public ResponseEntity<Order> getOrderByCustomerAndOrderId(@PathVariable String customerUsername, @PathVariable Long orderID) {
        log.info("Fetching order {} for customer {}", orderID, customerUsername);
        return adminService.getOrderByCustomerAndOrderId(customerUsername, orderID);
    }

    @Operation(summary = "Get All Orders by Customer Username")
    @GetMapping("/orders/customer/{customerUsername}")
    public ResponseEntity<List<Order>> getAllOrdersByCustomer(@PathVariable String customerUsername) {
        log.info("Fetching all orders for customer {}", customerUsername);
        return adminService.getAllOrdersByCustomer(customerUsername);
    }


    // ------------------ Plan APIs ------------------

    @Operation(summary = "Get all Plans")
    @GetMapping("/plans")
    public ResponseEntity<List<Plan>> getAllPlans() {
        log.info("Fetching all plans");
        return ResponseEntity.ok(adminService.getAllPlans());
    }

    @Operation(summary = "Get Plan by ID")
    @GetMapping("/plans/{id}")
    public ResponseEntity<Plan> getPlanByID(@PathVariable Long id) {
        log.info("Fetching plan By ID: {}", id);
        return ResponseEntity.ok(adminService.getPlansByID(id));
    }

    @Operation(summary = "Create Plan")
    @PostMapping("/create/plans")
    public ResponseEntity<Boolean> createPlan(@RequestBody PlanDTO planDTO) {
        log.info("Creating new plan: {}", planDTO.getPlanName());
        return ResponseEntity.ok(adminService.createPlan(planDTO));
    }

    @Operation(summary = "Create Multiple Plans")
    @PostMapping("/create/all/plans")
    public ResponseEntity<Boolean> createAllPlan(@RequestBody List<PlanDTO> planDTO) {
        log.info("Creating new multiple plans");
        return ResponseEntity.ok(adminService.createAllPlan(planDTO));
    }

    @Operation(summary = "Active Or Deactivate Plan by ID")
    @PutMapping("/plans/{id}/toggle")
    public ResponseEntity<Boolean> ActiveOrReactivePlan(@PathVariable Long id) {
        log.info("Deleting plan with ID: {}", id);
        return ResponseEntity.ok(adminService.ActiveOrReactivePlan(id));
    }

    @Operation(summary = "Update Plan by ID")
    @PutMapping("/plans/{id}")
    public ResponseEntity<Plan> update(@PathVariable Long id,@RequestBody Plan plan) {
        plan.setId(id);
        log.info("Update plan with ID: {}", plan.getId());
        return ResponseEntity.ok(adminService.updatePlan(plan));
    }


    @Operation(summary = "Create new Admin")
    @PostMapping("/add/admin")
    public ResponseEntity<?> createNewAdmin(@RequestBody SignupRequest signupRequest) {
        log.info("Creating New Admin: {}", signupRequest.getUserName());
        return ResponseEntity.ok(adminService.createNewAdmin(signupRequest));
    }

    @GetMapping("get/all/admins")
    public ResponseEntity<List<User>>getAllAdmin()
    {
        return ResponseEntity.ok(adminService.getAllAdmin());
    }

    @Operation(summary = "Update Admin by Username")
    @PutMapping("/admin/{username}/update")
    public ResponseEntity<User> Admin(
            @PathVariable String username,
            @RequestBody User user) {
        log.info("Updating admin: {}", user);
        return adminService.updateAdmin(user);
    }

    @Operation(summary = "Active Or Deactivate Plan by ID")
    @PutMapping("/admin/{username}/toggle")
    public ResponseEntity<Boolean> ActiveOrReactiveAdmin(@PathVariable String username) {
        log.info("Active or Deactivate admin by username: {}", username);
        return ResponseEntity.ok(adminService.ActiveOrReactiveAdmin(username));
    }

    @GetMapping("/all/payment")
    public ResponseEntity<List<PaymentRecord>>  getAllPayment()
    {
        return ResponseEntity.ok(adminService.getAllPayment());
    }

    @PutMapping("/orders/{orderID}/assign/{washerUsername}")
    public ResponseEntity<Order> acceptOrderByWasher(
            @PathVariable Long orderID,
            @PathVariable String washerUsername) {
        return ResponseEntity.ok(adminService.assignOrderToWasher(orderID, washerUsername));
    }

}
