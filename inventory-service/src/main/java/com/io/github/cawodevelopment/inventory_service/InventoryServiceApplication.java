package com.io.github.cawodevelopment.inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.io.github.cawodevelopment.inventory_service.security.JwtProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
@EnableScheduling
@RestController
@RequestMapping("/api/inventory")
public class InventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

	@GetMapping("/health")
	public ResponseEntity<Map<String, Object>> getHealthCheck() {
		return ResponseEntity
				.status(200)
				.body(Map.of("status", "UP"));
	}
}
