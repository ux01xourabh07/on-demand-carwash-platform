package com.carwash.service_registry;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {

	private static final Logger log = LoggerFactory.getLogger(ServiceRegistryApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(ServiceRegistryApplication.class, args);
	}
	@PostConstruct
	public void onStart() {
		log.info("✅ ServiceRegistryApplication started successfully.");
		System.out.println("✅ ServiceRegistryApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 ServiceRegistryApplication is shutting down.");
		System.out.println("🛑 ServiceRegistryApplication is shutting down.");
	}

}
