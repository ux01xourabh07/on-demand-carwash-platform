package com.carwash.customer_service.service;

import com.carwash.customer_service.config.*;
import com.carwash.customer_service.dto.*;
import com.carwash.customer_service.exception.*;
import com.carwash.customer_service.model.Car;
import com.carwash.customer_service.repository.CustomerDAO;
import com.carwash.customer_service.model.*;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@AllArgsConstructor
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerDAO customerRepository;

    private final CarServiceClient carServiceClient;

    private final PlanServiceClient planServiceClient;

    private final OrderServiceClient orderServiceClient;

    private final AddOnServiceClient addOnServiceClient;

    private final AuthenticateServiceClient authenticateServiceClient;

    private final WasherServiceClient washerServiceClient;


    public CustomerDTO registerCustomer(CustomerDTO customerDTO) {
        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new DuplicateResourceException("Email already in use");
        }

        if (customerRepository.existsByUserName(customerDTO.getUserName())) {
            throw new DuplicateResourceException("Username already taken");
        }

        Customer customer = new Customer(customerDTO);
        return new CustomerDTO(customerRepository.save(customer));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerByUsername(String username) {
        return customerRepository.findByUserName(username);
    }

    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public Customer updateCustomer(String username, CustomerDTO customerDTO) {

        if(!username.equals(customerDTO.getUserName())) throw new ResourceNotFoundException("Customer DTO Username is not equal with given Username");
        if(customerRepository.existsByUserName(username)) {
            customerDTO = authenticateServiceClient.updateUser(customerDTO).getBody();
            CustomerDTO finalCustomerDTO = customerDTO;
            return customerRepository.findByUserName(username)
                    .map(existingCustomer -> {
                        existingCustomer.setUserName(finalCustomerDTO.getUserName());
                        existingCustomer.setFullName(finalCustomerDTO.getFullName());
                        existingCustomer.setPhoneNumber(finalCustomerDTO.getPhoneNumber());
                        existingCustomer.setEmail(finalCustomerDTO.getEmail());
                        existingCustomer.setProfileImageUrl(finalCustomerDTO.getProfileImageUrl());
                        return customerRepository.save(existingCustomer);
                    })
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));

        }
        else
            throw new ResourceNotFoundException("Customer not found with Username: " + username);
       }

    public void deactivateCustomer(String username) {
        Customer customer = customerRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));
        customer.setActive(false);
        customerRepository.save(customer);
    }

    public void activateCustomer(String username) {
        Customer customer = customerRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));
        customer.setActive(true);
        customerRepository.save(customer);
    }

    public void addCarToCustomer(CarDTO carDTO) {
        try {
            Customer customer = customerRepository.findByUserName(carDTO.getCustomerUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + carDTO.getCustomerUsername()));
            Car car = carServiceClient.addCar(carDTO).getBody();
            customer.getCarIDs().add(car.getCarID());
            customerRepository.save(customer);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to add car via CarService", e);
        }
    }

    public void addOrderToCustomer(Long customerId, Long orderId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        customer.getOrderIDs().add(orderId);
        customerRepository.save(customer);
    }

    public ResponseEntity<List<Car>> getAllCars(String username) {
        try {
            Customer customer = customerRepository.findByUserName(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));

            log.info(String.valueOf(customer));

            return carServiceClient.getAllCarsByCustomerUsername(username);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch cars", e);
        }
    }

    public ResponseEntity<Optional<Car>> getCarById(String username, Long carId) {
        try {
            Customer customer = customerRepository.findByUserName(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));

            return carServiceClient.getCarsByCustomerUsernameAndCarID(username, carId);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch car", e);
        }
    }

    public ResponseEntity<Car> updateCar(String username, Long carId, CarDTO carDTO) {
        try {
            if(!username.equals(carDTO.getCustomerUsername())) throw new ResourceNotFoundException("Car DTO Username is not equal with given Username");

            Customer customer = customerRepository.findByUserName(carDTO.getCustomerUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + carDTO.getCustomerUsername()));

            return carServiceClient.updateCarByCustomerUsernameAndCarID(username, carId, carDTO);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to update car", e);
        }
    }

    public Customer deleteCar(String username, Long carId) {
        Customer customer = customerRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));
        try {
            carServiceClient.deleteCar(username,carId);
            customer.getCarIDs().remove(carId);
            return customerRepository.save(customer);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to delete car", e);
        }
    }

    public List<Plan> getAllPlans() {
        try {
            return planServiceClient.getAllActive().getBody();
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch plans", e);
        }
    }

    public Plan getPlanById(Long id) {
        try {
            return planServiceClient.getById(id).getBody();
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch plan", e);
        }
    }

    public Order createOrder(OrderDTO orderDTO) {
        Customer customer = customerRepository.findByUserName(orderDTO.getCustomerUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + orderDTO.getCustomerUsername()));

        Optional<Car> carOptional = carServiceClient.getCarsByCustomerUsernameAndCarID(orderDTO.getCustomerUsername(), orderDTO.getCarID()).getBody();
        if (!carOptional.isPresent()) {
            throw new ResourceNotFoundException("Car not found with CarID: " + orderDTO.getCarID());
        }
        try {
            ResponseEntity<Order> response = orderServiceClient.createOrder(orderDTO);
            customer.getOrderIDs().add((response.getBody()).getOrderID());
            customerRepository.save(customer);
            return response.getBody();
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to create order", e);
        }
    }

    public ResponseEntity<Order> getOrderById(String username, Long orderId) {


        Customer customer = customerRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));

        try {
            return orderServiceClient.getByCustomerUsernameAndOrderID(username, orderId);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch order", e);
        }
    }

    public ResponseEntity<List<Order>> getAllOrdersByCustomerUsername(String username) {

        Customer customer = customerRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with Username: " + username));

        try {
            return orderServiceClient.getAllOrdersByCustomerUsername(username);
        } catch (Exception e) {
            throw new ExternalServiceException("Failed to fetch orders", e);
        }
    }

    public ResponseEntity<?> deleteCustomer(String username) {
        if (!customerRepository.existsByUserName(username)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found with Username: " + username);
        }

        customerRepository.deleteByUserName(username);
        return ResponseEntity.ok("Customer deleted successfully");
    }

    public AddOn getAddOnById(Long id) {

        AddOn addOns= addOnServiceClient.getAddOnById(id).getBody();

        if (addOns==null)
        {
            throw new ResourceNotFoundException("AddOn not found By ID: "+ id);
        }
        return addOns;

    }

    public List<AddOn> getAllAddOns() {

        List<AddOn> addOnDTOList=addOnServiceClient.getAllAddOnsActive();
        if (addOnDTOList.isEmpty())
        {
            throw new ResourceNotFoundException("Fails to fetch Addons");
        }
        return addOnDTOList;
    }

    public WasherDTO getWasherByUsername(String username) {
        WasherDTO washerDTO=washerServiceClient.getWasherByUsername(username);
        if(washerDTO==null)
            throw new ResourceNotFoundException("Washer not found By Username: "+ username);
        return washerDTO;
    }
}
