package com.inventory.controller;

import com.inventory.service.DashboardService;
import com.inventory.service.SmartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private SmartService smartService;

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        return dashboardService.getDashboardMetrics();
    }

    @GetMapping("/smart-insights")
    public Map<String, Object> getSmartInsights() {
        return smartService.getReorderSuggestions();
    }
}
