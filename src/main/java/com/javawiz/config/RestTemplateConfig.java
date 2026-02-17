package com.javawiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for RestTemplate with appropriate timeouts to prevent connection aborts
 * Spring Boot 4 compatible version
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate template = new RestTemplate(clientHttpRequestFactory());
        // Add basic authentication interceptor for actuator endpoints
        template.getInterceptors().add(
                new BasicAuthenticationInterceptor("admin", "admin123")
        );
        return template;
    }

    /**
     * Create a client HTTP request factory with appropriate timeouts to prevent connection aborts
     * Connection timeout: 10 seconds (time to establish connection)
     * Read timeout: 15 seconds (time to wait for response)
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // Connection timeout - time to establish connection (10 seconds)
        factory.setConnectTimeout(10_000);
        // Read timeout - time to wait for response (15 seconds)
        factory.setReadTimeout(15_000);
        return factory;
    }
}

