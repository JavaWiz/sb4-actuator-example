package com.javawiz.controller;

import com.javawiz.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(Model model) {
        try {
            // Populate dashboard with metrics
            model.addAttribute("health", dashboardService.getHealthStatus());
            model.addAttribute("heapMB", dashboardService.getHeapUsedMB());
            model.addAttribute("threads", dashboardService.getThreadCount());
            model.addAttribute("uptime", dashboardService.getUptimeMinutes());
            model.addAttribute("requests", dashboardService.getTotalHttpRequests());
            model.addAttribute("p95", dashboardService.getP95Latency());
            model.addAttribute("p99", dashboardService.getP99Latency());
            model.addAttribute("errorRate", dashboardService.getErrorRate());
        } catch (Exception ex) {
            logger.warn("Error loading dashboard metrics", ex);
            // Continue rendering page with default values
        }

        return "dashboard";
    }

    @PostMapping("/maintenance")
    public String toggleMaintenance(@RequestParam boolean enabled) {
        dashboardService.toggleMaintenance(enabled);
        return "redirect:/dashboard";
    }

    @PostMapping("/log-level")
    public String changeLogLevel(@RequestParam String logger,
                                 @RequestParam String level) {
        dashboardService.changeLogLevel(logger, level);
        return "redirect:/dashboard";
    }
}