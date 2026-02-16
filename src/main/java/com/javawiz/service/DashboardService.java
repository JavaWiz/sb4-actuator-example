package com.javawiz.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final RestTemplate restTemplate;

    public DashboardService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private Map getMetric(String metric) {
        return restTemplate.getForObject(
                "http://localhost:9090/actuator/metrics/" + metric,
                Map.class
        );
    }

    public String getHealthStatus() {
        Map response = restTemplate.getForObject(
                "http://localhost:9090/actuator/health",
                Map.class
        );
        return response.get("status").toString();
    }

    public long getHeapUsedMB() {
        Map metric = getMetric("jvm.memory.used?tag=area:heap");
        List<Map> measurements = (List<Map>) metric.get("measurements");
        double bytes = Double.parseDouble(measurements.get(0).get("value").toString());
        return Math.round(bytes / (1024 * 1024));
    }

    public long getThreadCount() {
        Map metric = getMetric("jvm.threads.live");
        List<Map> measurements = (List<Map>) metric.get("measurements");
        return Math.round(Double.parseDouble(measurements.get(0).get("value").toString()));
    }

    public long getUptimeMinutes() {
        Map metric = getMetric("process.uptime");
        List<Map> measurements = (List<Map>) metric.get("measurements");
        double seconds = Double.parseDouble(measurements.get(0).get("value").toString());
        return Math.round(seconds / 60);
    }

    public long getTotalHttpRequests() {
        Map metric = getMetric("http.server.requests");
        return Long.parseLong(metric.get("measurements").toString().replaceAll("\\D+", ""));
    }

    public boolean isMaintenanceEnabled() {
        try {
            Map response = restTemplate.getForObject(
                    "http://localhost:9090/actuator/maintenance",
                    Map.class
            );

            if (response == null || response.get("enabled") == null) {
                return false; // default safe value
            }

            return Boolean.parseBoolean(response.get("enabled").toString());

        } catch (Exception e) {
            return false; // fallback
        }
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
}