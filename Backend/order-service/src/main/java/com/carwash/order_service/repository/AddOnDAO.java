package com.carwash.order_service.repository;

import com.carwash.order_service.model.AddOn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddOnDAO extends JpaRepository<AddOn,Long> {
    List<AddOn> findAllByActiveTrue();
}
