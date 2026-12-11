package com.cinematch.controller;

import com.cinematch.dto.DashboardResponse;
import com.cinematch.service.DashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            Authentication authentication) {

        DashboardResponse dashboard =
                dashboardService.getDashboard(
                        authentication.getName()
                );

        return ResponseEntity.ok(dashboard);
    }
}