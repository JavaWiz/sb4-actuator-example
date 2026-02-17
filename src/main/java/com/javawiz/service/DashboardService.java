package com.javawiz.service;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    private final RestTemplate restTemplate;
    @Autowired
    private LoggingSystem loggingSystem;

    public DashboardService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getHealthStatus() {
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(
                "http://localhost:9090/actuator/health",
                Map.class
        );
        if (response != null && response.get("status") != null) {
            return response.get("status").toString();
        }
        return "UNKNOWN";
    }

    public long getHeapUsedMB() {
        Map<String, Object> metric = getMetric("jvm.memory.used?tag=area:heap");
        if (metric == null) return 0L;

        List<Map<String, Object>> measurements = castToMeasurementList(metric.get("measurements"));
        if (measurements == null || measurements.isEmpty()) return 0L;

        double bytes = Double.parseDouble(measurements.getFirst().get("value").toString());
        return Math.round(bytes / (1024 * 1024));
    }

    public long getThreadCount() {
        Map<String, Object> metric = getMetric("jvm.threads.live");
        if (metric == null) return 0L;

        List<Map<String, Object>> measurements = castToMeasurementList(metric.get("measurements"));
        if (measurements == null || measurements.isEmpty()) return 0L;

        return Math.round(Double.parseDouble(measurements.getFirst().get("value").toString()));
    }

    public long getUptimeMinutes() {
        Map<String, Object> metric = getMetric("process.uptime");
        if (metric == null) return 0L;

        List<Map<String, Object>> measurements = castToMeasurementList(metric.get("measurements"));
        if (measurements == null || measurements.isEmpty()) return 0L;

        double seconds = Double.parseDouble(measurements.getFirst().get("value").toString());
        return Math.round(seconds / 60);
    }

    public void toggleMaintenance(boolean enabled) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of("enabled", enabled);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

        restTemplate.exchange(
                "http://localhost:9090/actuator/maintenance",
                HttpMethod.POST,
                request,
                Void.class
        );
    }


    public void changeLogLevel(String loggerName, String level) {
        loggingSystem.setLogLevel(loggerName, LogLevel.valueOf(level));
    }

    public double getP95Latency() {

        List<Map<String, Object>> measurements = getMeasurements();
        if (measurements == null) return 0.0;

        return measurements.stream()
                .filter(m -> "VALUE".equals(m.get("statistic")))
                .mapToDouble(m -> Double.parseDouble(m.get("value").toString()))
                .findFirst()
                .orElse(0.0);
    }

    private @Nullable List<Map<String, Object>> getMeasurements() {
        Map<String, Object> metric = getMetric("http.server.requests");

        if (metric == null || metric.get("measurements") == null) {
            return null;
        }

        return castToMeasurementList(metric.get("measurements"));
    }

    public double getP99Latency() {
        List<Map<String, Object>> measurements = getMeasurements();
        if (measurements == null) return 0.0;

        return measurements.stream()
                .filter(m -> m.get("statistic").toString().contains("0.99"))
                .mapToDouble(m -> Double.parseDouble(m.get("value").toString()))
                .findFirst()
                .orElse(0.0);
    }

    public double getErrorRate() {

        List<Map<String, Object>> measurements = getMeasurements();
        if (measurements == null) return 0.0;

        double total = measurements.stream()
                .filter(m -> "COUNT".equals(m.get("statistic")))
                .mapToDouble(m -> Double.parseDouble(m.get("value").toString()))
                .sum();

        // Get 5xx errors specifically
        List<Map<String, Object>> errorMeasurements = getErrorMeasurements();

        // Handle null gracefully - if no error metrics available, error rate is 0
        if (errorMeasurements == null || errorMeasurements.isEmpty()) {
            return 0.0;
        }

        double errors = errorMeasurements.stream()
                .filter(m -> "COUNT".equals(m.get("statistic")))
                .mapToDouble(m -> Double.parseDouble(m.get("value").toString()))
                .sum();

        if (total == 0) {
            return 0.0;
        }

        return Math.round((errors / total) * 10000.0) / 100.0;
    }

    private List<Map<String, Object>> getErrorMeasurements() {
        Map<String, Object> errorMetric =
                getMetric("http.server.requests?tag=status:500");

        if (errorMetric == null || errorMetric.get("measurements") == null) {
            return null;
        }

        return castToMeasurementList(errorMetric.get("measurements"));
    }

    public double getTotalHttpRequests() {
        Map<String, Object> metric = getMetric("http.server.requests");
        if (metric == null) return 0;

        List<Map<String, Object>> measurements = castToMeasurementList(metric.get("measurements"));
        if (measurements == null) return 0;

        return measurements.stream()
                .filter(m -> "COUNT".equals(m.get("statistic")))
                .mapToDouble(m -> Double.parseDouble(m.get("value").toString()))
                .sum();
    }

    @Cacheable(value = "metrics", key = "#metric", unless = "#result == null")
    private Map<String, Object> getMetric(String metric) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = restTemplate.getForObject(
                    "http://localhost:9090/actuator/metrics/" + metric,
                    Map.class
            );
            return result;
        } catch (RestClientException e) {
            logger.debug("Failed to fetch metric '{}': {}", metric, e.getMessage());
            return null;
        } catch (Exception e) {
            logger.warn("Unexpected error fetching metric '{}': {}", metric, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Safely cast Object to List<Map<String, Object>>
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castToMeasurementList(Object obj) {
        if (obj instanceof List) {
            return (List<Map<String, Object>>) obj;
        }
        return null;
    }
}