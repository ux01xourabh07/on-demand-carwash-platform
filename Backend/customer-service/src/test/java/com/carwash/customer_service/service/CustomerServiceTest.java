package com.carwash.customer_service.service;

import com.carwash.customer_service.config.*;
import com.carwash.customer_service.dto.*;
import com.carwash.customer_service.exception.*;
import com.carwash.customer_service.model.*;
import com.carwash.customer_service.model.Order;
import com.carwash.customer_service.repository.CustomerDAO;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.http.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock private CustomerDAO customerRepository;
    @Mock private CarServiceClient carServiceClient;
    @Mock private PlanServiceClient planServiceClient;
    @Mock private OrderServiceClient orderServiceClient;
    @Mock private AddOnServiceClient addOnServiceClient;
    @Mock private AuthenticateServiceClient authenticateServiceClient;
    @Mock private WasherServiceClient washerServiceClient;

    private AutoCloseable closeable;

    @BeforeEach
    void setup() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void registerCustomer_shouldReturnCustomerDTO() {
        CustomerDTO dto = new CustomerDTO("user", "User Fullname", "user@mail.com", "123456", "9988776655", "img.jpg");
        when(customerRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(customerRepository.existsByUserName(dto.getUserName())).thenReturn(false);
        when(customerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CustomerDTO result = customerService.registerCustomer(dto);
        assertEquals(dto.getEmail(), result.getEmail());
    }

    @Test
    void getAllCustomers_shouldReturnList() {
        List<Customer> list = List.of(new Customer(), new Customer());
        when(customerRepository.findAll()).thenReturn(list);
        assertEquals(2, customerService.getAllCustomers().size());
    }

    @Test
    void getCustomerByUsername_found() {
        Customer customer = new Customer();
        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        assertTrue(customerService.getCustomerByUsername("user").isPresent());
    }

    @Test
    void updateCustomer_shouldUpdateCustomer() {
        CustomerDTO dto = new CustomerDTO("user", "New Name", "user@mail.com", "pass", "98765", "img.png");
        Customer existing = new Customer(dto);
        when(customerRepository.existsByUserName("user")).thenReturn(true);
        when(authenticateServiceClient.updateUser(dto)).thenReturn(ResponseEntity.ok(dto));
        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(existing));
        when(customerRepository.save(any())).thenReturn(existing);

        Customer result = customerService.updateCustomer("user", dto);
        assertEquals(dto.getFullName(), result.getFullName());
    }

    @Test
    void deactivateCustomer_shouldSetInactive() {
        Customer c = new Customer(); c.setActive(true);
        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(c));
        customerService.deactivateCustomer("user");
        verify(customerRepository).save(argThat(customer -> !customer.isActive()));
    }

    @Test
    void activateCustomer_shouldSetActive() {
        Customer c = new Customer(); c.setActive(false);
        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(c));
        customerService.activateCustomer("user");
        verify(customerRepository).save(argThat(customer -> customer.isActive()));
    }

    @Test
    void getWasherByUsername_shouldReturnWasherDTO() {
        WasherDTO washer = new WasherDTO();
        when(washerServiceClient.getWasherByUsername("washer")).thenReturn(washer);
        assertNotNull(customerService.getWasherByUsername("washer"));
    }


    @Test
    void addCarToCustomer_shouldAddSuccessfully() {
        CarDTO carDTO = new CarDTO(); carDTO.setCustomerUsername("user");
        Customer customer = new Customer(); customer.setUserName("user");
        Car car = new Car(); car.setCarID(10L);

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.addCar(carDTO)).thenReturn(ResponseEntity.ok(car));

        assertDoesNotThrow(() -> customerService.addCarToCustomer(carDTO));
        verify(customerRepository).save(any());
    }

    @Test
    void getAllCars_shouldReturnCarList() {
        Customer customer = new Customer(); customer.setUserName("user");
        List<Car> cars = List.of(new Car());

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.getAllCarsByCustomerUsername("user")).thenReturn(ResponseEntity.ok(cars));

        ResponseEntity<List<Car>> response = customerService.getAllCars("user");
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getCarById_shouldReturnCar() {
        Customer customer = new Customer(); customer.setUserName("user");
        Car car = new Car(); car.setCarID(1L);

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.getCarsByCustomerUsernameAndCarID("user", 1L)).thenReturn(ResponseEntity.ok(Optional.of(car)));

        ResponseEntity<Optional<Car>> response = customerService.getCarById("user", 1L);
        assertTrue(response.getBody().isPresent());
    }

    @Test
    void updateCar_shouldReturnUpdatedCar() {
        Customer customer = new Customer();
        CarDTO dto = new CarDTO(); dto.setCustomerUsername("user");

        Car updated = new Car(); updated.setCarID(1L);

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.updateCarByCustomerUsernameAndCarID("user", 1L, dto)).thenReturn(ResponseEntity.ok(updated));

        ResponseEntity<Car> response = customerService.updateCar("user", 1L, dto);
        assertEquals(1L, response.getBody().getCarID());
    }

    @Test
    void deleteCar_shouldRemoveCar() {
        Customer customer = new Customer(); customer.setUserName("user");
        customer.getCarIDs().add(1L);

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.deleteCar("user", 1L)).thenReturn(ResponseEntity.ok().build());
        when(customerRepository.save(any())).thenReturn(customer);

        Customer updated = customerService.deleteCar("user", 1L);
        assertFalse(updated.getCarIDs().contains(1L));
    }


    @Test
    void getAllPlans_shouldReturnList() {
        Plan plan = new Plan(); plan.setId(1L);
        when(planServiceClient.getAllActive()).thenReturn(ResponseEntity.ok(List.of(plan)));
        assertEquals(1, customerService.getAllPlans().size());
    }

    @Test
    void getPlanById_shouldReturnPlan() {
        Plan plan = new Plan(); plan.setId(1L);
        when(planServiceClient.getById(1L)).thenReturn(ResponseEntity.ok(plan));
        assertEquals(1L, customerService.getPlanById(1L).getId());
    }

    @Test
    void getAllAddOns_shouldReturnList() {
        when(addOnServiceClient.getAllAddOnsActive()).thenReturn(List.of(new AddOn()));
        assertEquals(1, customerService.getAllAddOns().size());
    }

    @Test
    void getAddOnById_shouldReturnAddOn() {
        AddOn addOn = new AddOn(); addOn.setId(10L);
        when(addOnServiceClient.getAddOnById(10L)).thenReturn(ResponseEntity.ok(addOn));
        assertEquals(10L, customerService.getAddOnById(10L).getId());
    }

    @Test
    void createOrder_shouldCreateOrderSuccessfully() {
        Customer customer = new Customer(); customer.setUserName("user");
        OrderDTO dto = new OrderDTO(); dto.setCustomerUsername("user"); dto.setCarID(1L);
        Order order = new Order(); order.setOrderID(101L);
        Optional<Car> car = Optional.of(new Car());

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(carServiceClient.getCarsByCustomerUsernameAndCarID("user", 1L)).thenReturn(ResponseEntity.ok(car));
        when(orderServiceClient.createOrder(dto)).thenReturn(ResponseEntity.ok(order));

        Order result = customerService.createOrder(dto);
        assertEquals(101L, result.getOrderID());
    }

    @Test
    void getOrderById_shouldReturnOrder() {
        Customer customer = new Customer();
        Order order = new Order(); order.setOrderID(101L);

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(orderServiceClient.getByCustomerUsernameAndOrderID("user", 101L)).thenReturn(ResponseEntity.ok(order));

        ResponseEntity<Order> response = customerService.getOrderById("user", 101L);
        assertEquals(101L, response.getBody().getOrderID());
    }

    @Test
    void getAllOrdersByCustomerUsername_shouldReturnList() {
        Customer customer = new Customer();
        List<Order> orders = List.of(new Order());

        when(customerRepository.findByUserName("user")).thenReturn(Optional.of(customer));
        when(orderServiceClient.getAllOrdersByCustomerUsername("user")).thenReturn(ResponseEntity.ok(orders));

        ResponseEntity<List<Order>> result = customerService.getAllOrdersByCustomerUsername("user");
        assertEquals(1, result.getBody().size());
    }


}
