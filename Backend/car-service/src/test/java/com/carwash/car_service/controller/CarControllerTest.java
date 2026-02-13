package com.carwash.car_service.controller;

import com.carwash.car_service.dto.CarDTO;
import com.carwash.car_service.model.Car;
import com.carwash.car_service.service.CarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarController.class)
public class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @MockBean
    private CarService carService;

    @Autowired
    private ObjectMapper objectMapper;

    private CarDTO getSampleCarDTO() {
        return new CarDTO("Honda", "Civic", "MH12AB1234", "Black", "base64ImageString", "gourav123");
    }

    private Car getSampleCar() {
        CarDTO dto = getSampleCarDTO();
        Car car = new Car(dto);
        car.setCarID(1L);
        return car;
    }

    @Test
    void testAddCar() throws Exception {
        CarDTO carDTO = getSampleCarDTO();
        Car car = getSampleCar();

        Mockito.when(carService.addCar(any(Car.class))).thenReturn(car);

        mockMvc.perform(post("/api/v1/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Civic"));
    }

    @Test
    void testGetAllCars() throws Exception {
        Mockito.when(carService.getAllCars()).thenReturn(Arrays.asList(getSampleCar()));

        mockMvc.perform(get("/api/v1/get/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].licensePlate").value("MH12AB1234"));
    }

    @Test
    void testGetAllCarsByCustomerUsername() throws Exception {
        Mockito.when(carService.getAllCarsByCustomerUsername("gourav123")).thenReturn(Arrays.asList(getSampleCar()));

        mockMvc.perform(get("/api/v1/get/customer/gourav123/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("Honda"));
    }

    @Test
    void testGetCarByCustomerUsernameAndCarID() throws Exception {
        Mockito.when(carService.getCarByCustomerUsernameAndCarID("gourav123", 1L)).thenReturn(Optional.of(getSampleCar()));

        mockMvc.perform(get("/api/v1/get/customer/gourav123/car/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("Black"));
    }

    @Test
    void testUpdateCar() throws Exception {
        CarDTO carDTO = getSampleCarDTO();
        Car updatedCar = getSampleCar();
        updatedCar.setColor("Red");

        Mockito.when(carService.updateCarByCustomerUsernameAndCarID(1L, "gourav123", carDTO)).thenReturn(updatedCar);

        mockMvc.perform(put("/api/v1/edit/customer/gourav123/car/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("Red"));
    }

    @Test
    void testDeleteCar() throws Exception {
        Mockito.doNothing().when(carService).deleteCarByCustomerUsernameAndCarID(1L, "gourav123");

        mockMvc.perform(delete("/api/v1/delete/customer/gourav123/car/1"))
                .andExpect(status().isNoContent());
    }
}
