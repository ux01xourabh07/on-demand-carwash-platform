package com.carwash.car_service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarServiceApplication {

	private static final Logger log = LoggerFactory.getLogger(CarServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(CarServiceApplication.class, args);
	}

	@PostConstruct
	public void onStart() {
		log.info("✅ CarServiceApplication started successfully.");
		System.out.println("✅ CarServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 CarServiceApplication is shutting down.");
		System.out.println("🛑 CarServiceApplication is shutting down.");
	}
}
