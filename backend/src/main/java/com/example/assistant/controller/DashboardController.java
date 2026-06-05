package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.common.UserContext;
import com.example.assistant.dto.DashboardStats;
import com.example.assistant.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Result<DashboardStats> stats() {
        return Result.success(dashboardService.stats(UserContext.requireUserId()));
    }
}
