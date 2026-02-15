package com.javawiz.controller;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@Endpoint(id = "customStatus")
public class CustomStatusEndpoint {

    @ReadOperation
    public Map<String, Object> status() {
        return Map.of(
                "application", "Spring Boot 4 Actuator Demo",
                "status", "RUNNING",
                "timestamp", LocalDateTime.now(),
                "version", "1.0.0"
        );
    }
}