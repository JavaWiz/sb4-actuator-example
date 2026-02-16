# 🚀 Spring Boot 4 Actuator – Production Monitoring Demo

## 📌 Overview

This project demonstrates how to use **Spring Boot 4 Actuator** in a production-ready way.

It includes:

- Custom Actuator Endpoints  
- Custom Health Indicators  
- Custom Metrics (Micrometer)  
- Prometheus integration  
- Dynamic log level management  
- Thread dump inspection  
- Maintenance mode toggle  
- SLA tracking (P95 / P99 latency)  
- Secured actuator endpoints  

This repository is designed as a **real-world observability reference implementation**.

---

## 🏗 Architecture

Application  
→ Business Services  
→ Micrometer Metrics  
→ Actuator Endpoints  
→ Prometheus  
→ Grafana  

Actuator runs on a separate management port for isolation.

---

## 🛠 Tech Stack

- Java 21+
- Spring Boot 4
- Spring Security
- Spring Boot Actuator
- Micrometer
- Prometheus
- Grafana
- Maven

---

## 📂 Project Structure

```
src/main/java
 ├── config
 │    └── SecurityConfig.java
 │
 ├── actuator
 │    ├── CustomStatusEndpoint.java
 │    ├── MaintenanceEndpoint.java
 │    ├── ExternalServiceHealthIndicator.java
 │
 ├── metrics
 │    └── BusinessMetricService.java
 │
 ├── controller
 │    └── OrderController.java
 │
 └── Application.java
```

---

## ⚙️ Configuration

### application.yml

```yaml
server:
  port: 8080

management:
  server:
    port: 9090

  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,loggers,threaddump,customStatus,maintenance

  endpoint:
    health:
      show-details: always
      probes:
        enabled: true

spring:
  security:
    user:
      name: admin
      password: admin123
      roles: ADMIN
```

---

## 🔐 Security Rules

- `/actuator/health` → Public  
- All other `/actuator/**` → Requires ADMIN role  
- HTTP Basic authentication enabled  

---

## 📊 Available Endpoints

| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Application health |
| `/actuator/info` | Application metadata |
| `/actuator/metrics` | All metrics |
| `/actuator/prometheus` | Prometheus scrape endpoint |
| `/actuator/loggers` | Change log levels at runtime |
| `/actuator/threaddump` | JVM thread dump |
| `/actuator/customStatus` | Custom business status |
| `/actuator/maintenance` | Maintenance toggle |

---

## 🧠 Custom Features

### 1. Custom Status Endpoint
Returns application status, version, and timestamp.

### 2. Maintenance Endpoint (WriteOperation)
Toggle maintenance mode without restarting the app:

```
POST /actuator/maintenance?enabled=true
```

### 3. Custom Health Indicator
Checks external dependency health and reflects it in `/actuator/health`.

---

## 📈 Business Metrics

Custom metrics tracked:

- Orders processed
- Order execution time
- Request latency
- Failure rate

Access metrics:

```
/actuator/metrics
/actuator/prometheus
```

---
## 📊 Dashboard

This project includes a simple **Operations Dashboard** built using Spring Boot + Thymeleaf + Bootstrap.

### What it does

The dashboard provides a readable UI over Spring Boot Actuator metrics instead of raw JSON.

It displays:
- Application health status
- JVM heap memory usage (MB)
- Live thread count
- Application uptime
- Total HTTP request count

The page auto-refreshes periodically to show near real-time data.

---

### How it works

Controller → Service → Actuator endpoints → Thymeleaf UI

The service fetches metrics from `/actuator/*` and passes them to the view layer for rendering.

---

### How to Access

1. Start the application
2. Open in browser:

```
http://localhost:8080/dashboard
```

---

## 📡 Prometheus Integration

Prometheus scrapes:

```
http://localhost:9090/actuator/prometheus
```

Sample `prometheus.yml`:

```yaml
scrape_configs:
  - job_name: 'spring-boot-app'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:9090']
```

---

## 📊 Grafana

Connect Grafana to Prometheus to visualize:

- JVM memory & GC
- HTTP latency
- Error rate
- P95 / P99 latency
- Custom business metrics

---

## 🔄 Dynamic Log Level Change

Change log level without restart:

```
POST /actuator/loggers/com.example
{
  "configuredLevel": "DEBUG"
}
```

---

## 🧵 Thread Dump

Get JVM thread dump:

```
GET /actuator/threaddump
```

---

## 🧪 Running the Application

Build:

```
mvn clean install
```

Run:

```
mvn spring-boot:run
```

Application:

```
http://localhost:8080
```

Actuator:

```
http://localhost:9090/actuator
```

---


## 🐳 Docker (Optional)

```
docker build -t sb-actuator-demo .
docker run -p 8080:8080 -p 9090:9090 sb-actuator-demo
```

---

## 🏭 Production Practices Demonstrated

- Separate management port  
- Secured actuator endpoints  
- Custom business metrics  
- Prometheus export  
- SLA measurement  
- Runtime log control  
- Maintenance toggle  
- Readiness & Liveness probes

---

## 🎯 Purpose

This project demonstrates how to design and implement production-grade observability using Spring Boot Actuator and Micrometer.

