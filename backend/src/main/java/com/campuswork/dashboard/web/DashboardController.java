package com.campuswork.dashboard.web;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.common.api.ApiResponse;
import com.campuswork.dashboard.service.DashboardService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService, AuthService authService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Long>> summary(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(dashboardService.summary(user));
    }
}
