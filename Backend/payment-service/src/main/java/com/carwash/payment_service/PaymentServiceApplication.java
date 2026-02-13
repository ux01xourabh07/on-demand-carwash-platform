package com.carwash.payment_service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PaymentServiceApplication {

	private static final Logger log = LoggerFactory.getLogger(PaymentServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(PaymentServiceApplication.class, args);
	}

	@PostConstruct
	public void onStart() {
		log.info("✅ PaymentServiceApplication started successfully.");
		System.out.println("✅ PaymentServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 PaymentServiceApplication is shutting down.");
		System.out.println("🛑 PaymentServiceApplication is shutting down.");
	}
}
