
package com.carwash.car_service.service;

import com.carwash.car_service.dto.CarDTO;
import com.carwash.car_service.exception.CarNotFoundException;
import com.carwash.car_service.exception.CarOperationException;
import com.carwash.car_service.model.Car;
import com.carwash.car_service.repository.CarDAO;
import com.carwash.car_service.service.implementation.CarServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CarServiceImplTest {

    private CarDAO carDAO;
    private CarServiceImpl carService;

    @BeforeEach
    void setUp() {
        carDAO = mock(CarDAO.class);
        carService = new CarServiceImpl();
        carService.carRepository = carDAO;
    }

    private Car getSampleCar() {
        Car car = new Car();
        car.setCarID(1L);
        car.setBrand("Honda");
        car.setModel("Civic");
        car.setLicensePlate("MH12AB1234");
        car.setColor("Black");
        car.setImage("imageData");
        car.setCustomerUsername("gourav123");
        return car;
    }

    private CarDTO getSampleCarDTO() {
        return new CarDTO("Honda", "Civic", "MH12AB1234", "Black", "imageData", "gourav123");
    }

    @Test
    void testAddCarSuccess() {
        Car car = getSampleCar();
        when(carDAO.save(car)).thenReturn(car);
        Car result = carService.addCar(car);
        assertEquals("Civic", result.getModel());
    }

    @Test
    void testAddCarFailure() {
        Car car = getSampleCar();
        when(carDAO.save(car)).thenThrow(new RuntimeException("DB error"));
        assertThrows(CarOperationException.class, () -> carService.addCar(car));
    }

    @Test
    void testGetAllCarsByCustomerUsername() {
        when(carDAO.findAllByCustomerUsername("gourav123")).thenReturn(List.of(getSampleCar()));
        List<Car> cars = carService.getAllCarsByCustomerUsername("gourav123");
        assertEquals(1, cars.size());
    }

    @Test
    void testGetCarByCustomerUsernameAndCarID() {
        when(carDAO.findByCustomerUsernameAndCarID("gourav123", 1L)).thenReturn(Optional.of(getSampleCar()));
        Optional<Car> car = carService.getCarByCustomerUsernameAndCarID("gourav123", 1L);
        assertTrue(car.isPresent());
    }

    @Test
    void testUpdateCarByCustomerUsernameAndCarIDSuccess() {
        Car car = getSampleCar();
        CarDTO dto = getSampleCarDTO();
        when(carDAO.findByCarIDAndCustomerUsernameAndLicensePlate(1L, "gourav123", "MH12AB1234")).thenReturn(Optional.of(car));
        when(carDAO.save(any(Car.class))).thenReturn(car);

        Car updated = carService.updateCarByCustomerUsernameAndCarID(1L, "gourav123", dto);
        assertEquals("Black", updated.getColor());
    }

    @Test
    void testUpdateCarByCustomerUsernameAndCarIDNotFound() {
        CarDTO dto = getSampleCarDTO();
        when(carDAO.findByCarIDAndCustomerUsernameAndLicensePlate(1L, "gourav123", "MH12AB1234")).thenReturn(Optional.empty());
        assertThrows(CarNotFoundException.class, () -> carService.updateCarByCustomerUsernameAndCarID(1L, "gourav123", dto));
    }

    @Test
    void testDeleteCarByCustomerUsernameAndCarIDSuccess() {
        Car car = getSampleCar();
        when(carDAO.findByCarIDAndCustomerUsername(1L, "gourav123")).thenReturn(Optional.of(car));
        doNothing().when(carDAO).delete(car);
        assertDoesNotThrow(() -> carService.deleteCarByCustomerUsernameAndCarID(1L, "gourav123"));
    }

    @Test
    void testDeleteCarByCustomerUsernameAndCarIDNotFound() {
        when(carDAO.findByCarIDAndCustomerUsername(1L, "gourav123")).thenReturn(Optional.empty());
        assertThrows(CarNotFoundException.class, () -> carService.deleteCarByCustomerUsernameAndCarID(1L, "gourav123"));
    }

    @Test
    void testGetAllCars() {
        when(carDAO.findAll()).thenReturn(Arrays.asList(getSampleCar()));
        List<Car> cars = carService.getAllCars();
        assertEquals(1, cars.size());
    }
}
