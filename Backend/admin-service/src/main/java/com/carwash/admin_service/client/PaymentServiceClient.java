package com.carwash.admin_service.client;

import com.carwash.admin_service.model.PaymentRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "payment-service",contextId = "PaymentServiceClient", path = "/api/v1/pay")
public interface PaymentServiceClient {
    @GetMapping("/all/payment")
    public ResponseEntity<List<PaymentRecord>> getAllPayment();
}
