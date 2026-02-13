package com.carwash.payment_service.dao;

import com.carwash.payment_service.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentDAO extends JpaRepository<PaymentRecord,Long> {

   Optional <PaymentRecord> findByOrderId(Long orderId);
}
