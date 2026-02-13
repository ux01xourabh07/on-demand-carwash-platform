package com.carwash.order_service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderServiceApplication {

	private static final Logger log = LoggerFactory.getLogger(OrderServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}

	@PostConstruct
	public void onStart() {
		log.info("✅ OrderServiceApplication started successfully.");
		System.out.println("✅ OrderServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 OrderServiceApplication is shutting down.");
		System.out.println("🛑 OrderServiceApplication is shutting down.");
	}
}
