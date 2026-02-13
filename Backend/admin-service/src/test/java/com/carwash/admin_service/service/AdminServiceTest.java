package com.carwash.admin_service.service;

import com.carwash.admin_service.client.*;
import com.carwash.admin_service.dto.*;
import com.carwash.admin_service.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

public class AdminServiceTest {

    @Mock private AddOnsServiceClient addOnsClient;
    @Mock private AuthenticateServiceClient authClient;
    @Mock private CarServiceClient carClient;
    @Mock private CustomerServiceClient customerClient;
    @Mock private OrderServiceClient orderClient;
    @Mock private PlanServiceClient planClient;
    @Mock private WasherServiceClient washerClient;

    @InjectMocks private AdminService adminService;

    @BeforeEach
    void setUp() {
        openMocks(this);
    }

    // ----------- AddOn -----------

    @Test
    void testGetAllAddOns() {
        when(addOnsClient.getAllAddOns()).thenReturn(List.of(new AddOn()));
        List<AddOn> result = adminService.getAllAddOns();
        assertFalse(result.isEmpty());
    }

    @Test
    void testCreateAddOn() {
        AddOnDTO dto = new AddOnDTO();
        when(addOnsClient.createAddon(dto)).thenReturn(ResponseEntity.ok(dto));
        assertEquals(dto, adminService.createAddOn(dto));
    }

    @Test
    void testCreateAllAddOns() {
        List<AddOnDTO> list = List.of(new AddOnDTO());
        when(addOnsClient.createAllAddon(list)).thenReturn(ResponseEntity.ok(list));
        assertEquals(list, adminService.createAllAddOns(list));
    }

    @Test
    void testGetAddOnById() {
        AddOn addOn = new AddOn();
        when(addOnsClient.getAddOnById(1L)).thenReturn(ResponseEntity.ok(addOn));
        assertEquals(addOn, adminService.getAddOnById(1L));
    }

    @Test
    void testUpdateAddOn() {
        AddOn addOn = new AddOn();
        AddOnDTO dto = new AddOnDTO();
        when(addOnsClient.updateAddOn(1L, addOn)).thenReturn(ResponseEntity.ok(dto));
        assertEquals(dto, adminService.updateAddOn(1L, addOn));
    }

    @Test
    void testToggleAddOn() {
        when(addOnsClient.toggleAddonActiveStatus(1L)).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.ActiveOrReactiveAddOn(1L));
    }

    // ----------- Washer -----------

    @Test
    void testCreateWasher() {
        Washer dto = new Washer();
        SignupRequest washer = new SignupRequest();
        when(authClient.createWasher(washer)).thenReturn(dto);
        assertEquals(dto, adminService.createWasher(washer));
    }

    @Test
    void testGetAllWashers() {
        when(washerClient.getAllWashers()).thenReturn(List.of(new Washer()));
        assertFalse(adminService.getAllWashers().isEmpty());
    }

    @Test
    void testGetWasherByUsername() {
        WasherDTO dto = new WasherDTO();
        when(washerClient.getWasherByUsername("user")).thenReturn(dto);
        assertEquals(dto, adminService.getWasherByUsername("user"));
    }

    @Test
    void testUpdateWasher() {
        WasherDTO dto = new WasherDTO();
        when(washerClient.updateWasher("user", dto)).thenReturn(dto);
        assertEquals(dto, adminService.updateWasher("user", dto));
    }

    @Test
    void testActivateWasher() {
        when(authClient.activateWasher("user"))
                .thenReturn(ResponseEntity.ok().build());

        when(washerClient.activateWasher("user"))
                .thenReturn(ResponseEntity.ok().build());

        assertDoesNotThrow(() -> adminService.activateWasher("user"));
    }


    @Test
    void testDeactivateWasher() {
        when(authClient.deactivateWasher("user"))
                .thenReturn(ResponseEntity.ok().build());

        when(washerClient.deactivateWasher("user"))
                .thenReturn(ResponseEntity.ok().build());

        assertDoesNotThrow(() -> adminService.deactivateWasher("user"));
    }


    // ----------- Customer -----------

    @Test
    void testGetAllCustomers() {
        when(customerClient.getAllCustomers()).thenReturn(ResponseEntity.ok(List.of(new Customer())));
        assertFalse(adminService.getAllCustomers().isEmpty());
    }

    @Test
    void testGetCustomerByUsername() {
        Customer customer = new Customer();
        when(customerClient.getCustomerByUsername("cust")).thenReturn(ResponseEntity.ok(customer));
        assertEquals(ResponseEntity.ok(customer), adminService.getCustomerByUsername("cust"));
    }

    @Test
    void testUpdateCustomer() {
        CustomerDTO dto = new CustomerDTO();
        Customer customer = new Customer();
        when(customerClient.updateCustomer("cust", dto)).thenReturn(ResponseEntity.ok(customer));
        assertEquals(ResponseEntity.ok(customer), adminService.updateCustomer("cust", dto));
    }

    @Test
    void testActivateCustomer() {
        when(authClient.activateCustomer("cust")).thenReturn(ResponseEntity.ok().build());
        when(customerClient.activateCustomer("cust")).thenReturn(ResponseEntity.ok().build());
        assertDoesNotThrow(() -> adminService.activateCustomer("cust"));
    }
    @Test
    void testDeactivateCustomer() {
        when(authClient.deactivateCustomer("cust"))
                .thenReturn(ResponseEntity.ok().build());

        when(customerClient.deactivateCustomer("cust"))
                .thenReturn(ResponseEntity.ok().build());

        assertDoesNotThrow(() -> adminService.deactivateCustomer("cust"));
    }

    // ----------- Order -----------

    @Test
    void testGetAllOrders() {
        when(orderClient.getAll()).thenReturn(ResponseEntity.ok(List.of(new Order())));
        assertFalse(adminService.getAllOrders().isEmpty());
    }

    @Test
    void testUpdateOrderStatus() {
        when(orderClient.updateOrderStatus(1L, OrderStatus.COMPLETED)).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.updateOrderStatus(1L, OrderStatus.COMPLETED));
    }

    @Test
    void testGetOrderById() {
        Order order = new Order();
        when(orderClient.getById(1L)).thenReturn(ResponseEntity.ok(order));
        assertEquals(ResponseEntity.ok(order), adminService.getOrderById(1L));
    }

    @Test
    void testGetOrderByCustomerAndOrderId() {
        Order order = new Order();
        when(orderClient.getByCustomerUsernameAndOrderID("cust", 1L)).thenReturn(ResponseEntity.ok(order));
        assertEquals(ResponseEntity.ok(order), adminService.getOrderByCustomerAndOrderId("cust", 1L));
    }

    @Test
    void testGetAllOrdersByCustomer() {
        when(orderClient.getAllOrdersByCustomerUsername("cust")).thenReturn(ResponseEntity.ok(List.of(new Order())));
        assertFalse(adminService.getAllOrdersByCustomer("cust").getBody().isEmpty());
    }

    // ----------- Plan -----------

    @Test
    void testGetAllPlans() {
        when(planClient.getAll()).thenReturn(ResponseEntity.ok(List.of(new Plan())));
        assertFalse(adminService.getAllPlans().isEmpty());
    }

    @Test
    void testGetPlansByID() {
        Plan plan = new Plan();
        when(planClient.getById(1L)).thenReturn(ResponseEntity.ok(plan));
        assertEquals(plan, adminService.getPlansByID(1L));
    }

    @Test
    void testCreatePlan() {
        PlanDTO dto = new PlanDTO();
        when(planClient.create(dto)).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.createPlan(dto));
    }

    @Test
    void testCreateAllPlans() {
        List<PlanDTO> list = List.of(new PlanDTO());
        when(planClient.create(list)).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.createAllPlan(list));
    }

    @Test
    void testUpdatePlan() {
        Plan plan = new Plan();
        when(planClient.update(plan)).thenReturn(ResponseEntity.ok(plan));
        assertEquals(plan, adminService.updatePlan(plan));
    }

    @Test
    void testTogglePlan() {
        when(planClient.togglePlanActiveStatus(1L)).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.ActiveOrReactivePlan(1L));
    }

    // ----------- Admin -----------

    @Test
    void testCreateNewAdmin() {
        SignupRequest req = new SignupRequest();
        req.setUserName("admin");
        when(authClient.addAdmin(req)).thenReturn(true);
        assertEquals("Admin have been created", adminService.createNewAdmin(req));
    }

    @Test
    void testGetAllAdmins() {
        when(authClient.getAllAdmin()).thenReturn(List.of(new User()));
        assertFalse(adminService.getAllAdmin().isEmpty());
    }

    @Test
    void testUpdateAdmin() {
        User user = new User();
        when(authClient.updateUser(user)).thenReturn(ResponseEntity.ok(user));
        assertEquals(ResponseEntity.ok(user), adminService.updateAdmin(user));
    }

    @Test
    void testToggleAdmin() {
        when(authClient.ActiveOrReactiveAdmin("admin")).thenReturn(ResponseEntity.ok(true));
        assertTrue(adminService.ActiveOrReactiveAdmin("admin"));
    }
}
