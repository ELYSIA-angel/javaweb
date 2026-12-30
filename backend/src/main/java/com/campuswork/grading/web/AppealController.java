package com.campuswork.grading.web;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.common.api.ApiResponse;
import com.campuswork.grading.dto.AppealHandleRequest;
import com.campuswork.grading.dto.AppealView;
import com.campuswork.grading.service.GradingService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;

@RestController
@RequestMapping("/api/appeals")
public class AppealController {

    private final GradingService gradingService;
    private final AuthService authService;

    public AppealController(GradingService gradingService, AuthService authService) {
        this.gradingService = gradingService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<AppealView>> list(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.listAppeals(user));
    }

    @PostMapping("/{id}/handle")
    public ApiResponse<AppealView> handle(@PathVariable long id,
                                          @Valid @RequestBody AppealHandleRequest request,
                                          Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.handleAppeal(id, request, user));
    }
}
