package com.javawiz.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class BusinessMetricService {

    private final Counter orderCounter;
    private final Timer orderTimer;

    public BusinessMetricService(MeterRegistry registry) {
        this.orderCounter = registry.counter("business.orders.created");
        this.orderTimer = registry.timer("business.orders.execution.time");
    }

    public void processOrder() {
        long start = System.nanoTime();

        // Simulate business logic
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {}

        orderCounter.increment();
        orderTimer.record(System.nanoTime() - start, TimeUnit.NANOSECONDS);
    }
}