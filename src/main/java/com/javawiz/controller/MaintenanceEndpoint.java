package com.javawiz.controller;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Endpoint(id = "maintenance")
public class MaintenanceEndpoint {

    private boolean enabled = false;

    @ReadOperation
    public Map<String, Boolean> status() {
        return Map.of("enabled", enabled);
    }

    @WriteOperation
    public Map<String, Boolean> toggle(Boolean enabled) {
        this.enabled = Boolean.TRUE.equals(enabled);
        return Map.of("enabled", this.enabled);
    }
}