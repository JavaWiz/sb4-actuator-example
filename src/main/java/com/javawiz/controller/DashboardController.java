package com.javawiz.controller;

import com.javawiz.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(Model model) {

        model.addAttribute("health", dashboardService.getHealthStatus());
        model.addAttribute("heapMB", dashboardService.getHeapUsedMB());
        model.addAttribute("threads", dashboardService.getThreadCount());
        model.addAttribute("uptime", dashboardService.getUptimeMinutes());
        //model.addAttribute("requests", dashboardService.getTotalHttpRequests());
        model.addAttribute("maintenance", dashboardService.isMaintenanceEnabled());

        return "dashboard";
    }

    @PostMapping("/maintenance")
    public String toggleMaintenance(@RequestParam boolean enabled) {
        dashboardService.toggleMaintenance(enabled);
        return "redirect:/dashboard";
    }
}