package com.carwash.washer_service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class WasherServiceApplication {

	private static final Logger log = LoggerFactory.getLogger(WasherServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(WasherServiceApplication.class, args);
	}

	@PostConstruct
	public void onStart() {
		log.info("✅ WasherServiceApplication started successfully.");
		System.out.println("✅ WasherServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 WasherServiceApplication is shutting down.");
		System.out.println("🛑 WasherServiceApplication is shutting down.");
	}

}
