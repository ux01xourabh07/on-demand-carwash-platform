package com.carwash.admin_service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class AdminServiceApplication  {


	private static final Logger log = LoggerFactory.getLogger(AdminServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(AdminServiceApplication.class, args);
	}



	@PostConstruct
	public void onStart() {
		log.info("✅ AdminServiceApplication started successfully.");
		System.out.println("✅ AdminServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 AdminServiceApplication is shutting down.");
		System.out.println("🛑 AdminServiceApplication is shutting down.");
	}

}
