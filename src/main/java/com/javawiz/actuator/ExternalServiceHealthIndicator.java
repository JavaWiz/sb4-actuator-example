package com.javawiz.actuator;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ExternalServiceHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        boolean externalServiceUp = checkExternalService();

        if (externalServiceUp) {
            return Health.up()
                    .withDetail("ExternalService", "Available")
                    .build();
        }

        return Health.down()
                .withDetail("ExternalService", "Unavailable")
                .build();
    }

    private boolean checkExternalService() {
        // Simulate check
        return true;
    }
}