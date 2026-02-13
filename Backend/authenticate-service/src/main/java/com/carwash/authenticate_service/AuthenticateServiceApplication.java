package com.carwash.authenticate_service;

import com.carwash.authenticate_service.model.User;
import com.carwash.authenticate_service.model.Role;
import com.carwash.authenticate_service.repository.AuthUserDAO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.*;


@SpringBootApplication
@EntityScan(basePackages = "com.carwash.authenticate_service.model")
@EnableFeignClients
@EnableJpaRepositories(basePackages = "com.carwash.authenticate_service.repository")
public class AuthenticateServiceApplication implements CommandLineRunner {


	private static final Logger log = LoggerFactory.getLogger(AuthenticateServiceApplication.class);
	@Autowired(required = true)
	private AuthUserDAO authUserDAO;


    public static void main(String[] args) {
		SpringApplication.run(com.carwash.authenticate_service.AuthenticateServiceApplication.class, args);
	}

	@Override
	public void run(String... args) {
		List<User> users = authUserDAO.findByRole(Role.ADMIN);


		if(users.isEmpty())
		{
			User user = new User();

			user.setUsername("Admin");
			user.setFullName("Admin");
			user.setEmail("Admin@gmail.com");
			user.setRole(Role.ADMIN);
			user.setPassword(new BCryptPasswordEncoder().encode("admin"));
			user.setProfileImageUrl("image");
			user.setPhoneNumber("1234567890");

			authUserDAO.save(user);

		}

	}

	@PostConstruct
	public void onStart() {
		log.info("✅ AuthenticateServiceApplication started successfully.");
		System.out.println("✅ AuthenticateServiceApplication started successfully.");
	}

	@PreDestroy
	public void onShutdown() {
		log.info("🛑 AuthenticateServiceApplication is shutting down.");
		System.out.println("🛑 AuthenticateServiceApplication is shutting down.");
	}
}