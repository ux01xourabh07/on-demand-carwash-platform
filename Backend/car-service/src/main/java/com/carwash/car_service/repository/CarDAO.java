package com.carwash.car_service.repository;

import com.carwash.car_service.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarDAO extends JpaRepository<Car,Long> {
    Optional<Object> findByLicensePlate(String licensePlate);

    List<Car> findAllByCustomerUsername(String customerUsername);

    Optional<Car> findByCustomerUsernameAndCarID(String customerUsername, Long carID);

    Optional<Car> findByCarIDAndCustomerUsername(Long carId,  String customerUsername);

    Optional<Car> findByCarIDAndCustomerUsernameAndLicensePlate(Long carId, String customerUsername, String licensePlate);
}
