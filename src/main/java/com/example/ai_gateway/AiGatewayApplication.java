package com.example.ai_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication
@EnableResilientMethods
public class AiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiGatewayApplication.class, args);
	}

}
