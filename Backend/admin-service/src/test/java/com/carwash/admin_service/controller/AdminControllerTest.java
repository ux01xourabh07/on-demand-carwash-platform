package com.carwash.admin_service.controller;

import com.carwash.admin_service.dto.*;
import com.carwash.admin_service.model.*;
import com.carwash.admin_service.service.AdminService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @Mock private AdminService adminService;
    @InjectMocks private AdminController adminController;

    @BeforeEach void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------------------- AddOn --------------------
    @Test void testGetAllAddOns() {
        when(adminService.getAllAddOns()).thenReturn(List.of(new AddOn()));
        assertEquals(1, adminController.getAllAddOns().getBody().size());
    }

    @Test void testCreateAddOn() {
        AddOnDTO dto = new AddOnDTO(); dto.setName("Tyre Polish");
        when(adminService.createAddOn(dto)).thenReturn(dto);
        assertEquals("Tyre Polish", adminController.createAddOn(dto).getBody().getName());
    }

    @Test void testCreateAllAddOns() {
        List<AddOnDTO> list = List.of(new AddOnDTO(), new AddOnDTO());
        when(adminService.createAllAddOns(list)).thenReturn(list);
        assertEquals(2, adminController.createAllAddOns(list).getBody().size());
    }

    @Test void testGetAddOnById() {
        AddOn a = new AddOn(); a.setId(1L);
        when(adminService.getAddOnById(1L)).thenReturn(a);
        assertEquals(1L, adminController.getAddOnById(1L).getBody().getId());
    }

    @Test void testUpdateAddOn() {
        AddOn a = new AddOn(); AddOnDTO dto = new AddOnDTO();
        when(adminService.updateAddOn(1L, a)).thenReturn(dto);
        assertEquals(dto, adminController.updateAddOn(1L, a).getBody());
    }

    @Test void testToggleAddOn() {
        when(adminService.ActiveOrReactiveAddOn(1L)).thenReturn(true);
        assertTrue(adminController.ActiveOrReactiveAddOn(1L).getBody());
    }

    // -------------------- Washer --------------------
    @Test void testCreateWasher() {
        Washer dto = new Washer();
        SignupRequest washer = new SignupRequest();
        dto.setUserName("washtest");
        when(adminService.createWasher(washer)).thenReturn(dto);
        assertEquals("washtest", adminController.createWasher(washer).getBody().getUserName());
    }

    @Test void testGetAllWashers() {
        when(adminService.getAllWashers()).thenReturn(List.of(new Washer()));
        assertEquals(1, adminController.getAllWashers().getBody().size());
    }

    @Test void testGetWasherByUsername() {
        WasherDTO dto = new WasherDTO(); dto.setUserName("john");
        when(adminService.getWasherByUsername("john")).thenReturn(dto);
        assertEquals("john", adminController.getWasherByUsername("john").getBody().getUserName());
    }

    @Test void testUpdateWasher() {
        WasherDTO dto = new WasherDTO();
        when(adminService.updateWasher("john", dto)).thenReturn(dto);
        assertEquals(dto, adminController.updateWasher("john", dto));
    }

    @Test void testActivateWasher() {
        doNothing().when(adminService).activateWasher("john");
        assertEquals(200, adminController.activateWasher("john").getStatusCodeValue());
    }

    @Test void testDeactivateWasher() {
        doNothing().when(adminService).deactivateWasher("john");
        assertEquals(200, adminController.deactivateWasher("john").getStatusCodeValue());
    }


    // -------------------- Customer --------------------
    @Test void testGetAllCustomers() {
        when(adminService.getAllCustomers()).thenReturn(List.of(new Customer()));
        assertEquals(1, adminController.getAllCustomers().getBody().size());
    }

    @Test void testGetCustomerByUsername() {
        Customer c = new Customer(); c.setUserName("c1");
        when(adminService.getCustomerByUsername("c1")).thenReturn(ResponseEntity.ok(c));
        assertEquals("c1", adminController.getCustomerByUsername("c1").getBody().getUserName());
    }

    @Test void testUpdateCustomer() {
        CustomerDTO dto = new CustomerDTO();
        Customer c = new Customer(); c.setId(5L);
        when(adminService.updateCustomer("c1", dto)).thenReturn(ResponseEntity.ok(c));
        assertEquals(5L, adminController.updateCustomer("c1", dto).getBody().getId());
    }

    @Test void testActivateCustomer() {
        doNothing().when(adminService).activateCustomer("c1");
        assertEquals(200, adminController.activateCustomer("c1").getStatusCodeValue());
    }

    @Test void testDeactivateCustomer() {
        doNothing().when(adminService).deactivateCustomer("c1");
        assertEquals(200, adminController.deactivateCustomer("c1").getStatusCodeValue());
    }

    // -------------------- Car --------------------
    @Test void testGetAllCars() {
        when(adminService.getAllCars()).thenReturn(List.of(new Car()));
        assertEquals(1, adminController.getAllCars().getBody().size());
    }

    @Test void testGetCarsByCustomerUsername() {
        when(adminService.getCarsByCustomerUsername("c1")).thenReturn(List.of(new Car()));
        assertEquals(1, adminController.getCarsByCustomerUsername("c1").getBody().size());
    }

    // -------------------- Order --------------------
    @Test void testGetAllOrders() {
        when(adminService.getAllOrders()).thenReturn(List.of(new Order()));
        assertEquals(1, adminController.getAllOrders().getBody().size());
    }

    @Test void testUpdateOrderStatus() {
        when(adminService.updateOrderStatus(1L, OrderStatus.READY)).thenReturn(true);
        assertTrue(adminController.updateOrderStatus(1L, OrderStatus.READY).getBody());
    }

    @Test void testGetOrderById() {
        Order o = new Order(); o.setOrderID(1L);
        when(adminService.getOrderById(1L)).thenReturn(ResponseEntity.ok(o));
        assertEquals(1L, ((Order)adminController.getOrderById(1L).getBody()).getOrderID());
    }

    @Test void testGetOrderByCustomerAndOrderId() {
        Order o = new Order(); o.setOrderID(2L);
        when(adminService.getOrderByCustomerAndOrderId("c1", 2L)).thenReturn(ResponseEntity.ok(o));
        assertEquals(2L, adminController.getOrderByCustomerAndOrderId("c1", 2L).getBody().getOrderID());
    }

    @Test void testGetAllOrdersByCustomer() {
        when(adminService.getAllOrdersByCustomer("c1")).thenReturn(ResponseEntity.ok(List.of(new Order())));
        assertEquals(1, adminController.getAllOrdersByCustomer("c1").getBody().size());
    }

    // -------------------- Plan --------------------
    @Test void testGetAllPlans() {
        when(adminService.getAllPlans()).thenReturn(List.of(new Plan()));
        assertEquals(1, adminController.getAllPlans().getBody().size());
    }

    @Test void testGetPlanByID() {
        Plan p = new Plan(); p.setId(10L);
        when(adminService.getPlansByID(10L)).thenReturn(p);
        assertEquals(10L, adminController.getPlanByID(10L).getBody().getId());
    }

    @Test void testCreatePlan() {
        PlanDTO dto = new PlanDTO(); dto.setPlanName("Premium");
        when(adminService.createPlan(dto)).thenReturn(true);
        assertTrue(adminController.createPlan(dto).getBody());
    }

    @Test void testCreateAllPlan() {
        List<PlanDTO> dtos = List.of(new PlanDTO());
        when(adminService.createAllPlan(dtos)).thenReturn(true);
        assertTrue(adminController.createAllPlan(dtos).getBody());
    }

    @Test void testTogglePlan() {
        when(adminService.ActiveOrReactivePlan(1L)).thenReturn(true);
        assertTrue(adminController.ActiveOrReactivePlan(1L).getBody());
    }

    @Test void testUpdatePlan() {
        Plan p = new Plan(); p.setId(1L);
        when(adminService.updatePlan(p)).thenReturn(p);
        assertEquals(1L, adminController.update(1L, p).getBody().getId());
    }

    @Test
    void testCreateNewAdmin() {
        SignupRequest req = new SignupRequest();
        req.setUserName("admin123");

        when(adminService.createNewAdmin(req)).thenReturn("Admin have been created");

        ResponseEntity<?> response = adminController.createNewAdmin(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Admin have been created", response.getBody());
    }


    @Test void testGetAllAdmin() {
        when(adminService.getAllAdmin()).thenReturn(List.of(new User()));
        assertEquals(1, adminController.getAllAdmin().getBody().size());
    }

    @Test void testUpdateAdmin() {
        User a = new User(); a.setUsername("admin");
        when(adminService.updateAdmin(a)).thenReturn(ResponseEntity.ok(a));
        assertEquals("admin", adminController.Admin("admin", a).getBody().getUsername());
    }

    @Test void testToggleAdmin() {
        when(adminService.ActiveOrReactiveAdmin("admin")).thenReturn(true);
        assertTrue(adminController.ActiveOrReactiveAdmin("admin").getBody());
    }
}
