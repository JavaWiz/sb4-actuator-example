package com.javawiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class Sb4ActuatorExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(Sb4ActuatorExampleApplication.class, args);
	}

	@Bean
	public RestTemplate restTemplate() {
		RestTemplate template = new RestTemplate();
		template.getInterceptors().add(
				new BasicAuthenticationInterceptor("admin", "admin123")
		);
		return template;
	}

}
