package com.campuswork.attempt.web;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.attempt.dto.AutosaveRequest;
import com.campuswork.attempt.dto.AutosaveResult;
import com.campuswork.attempt.dto.SubmitRequest;
import com.campuswork.attempt.dto.SubmitResult;
import com.campuswork.attempt.service.AttemptService;
import com.campuswork.common.api.ApiResponse;
import com.campuswork.grading.dto.AppealCreateRequest;
import com.campuswork.grading.dto.AppealView;
import com.campuswork.grading.dto.GradeSubmissionRequest;
import com.campuswork.grading.dto.SubmissionDetailView;
import com.campuswork.grading.service.GradingService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final AttemptService attemptService;
    private final GradingService gradingService;
    private final AuthService authService;

    public SubmissionController(AttemptService attemptService,
                                GradingService gradingService,
                                AuthService authService) {
        this.attemptService = attemptService;
        this.gradingService = gradingService;
        this.authService = authService;
    }

    @GetMapping("/{id}")
    public ApiResponse<SubmissionDetailView> detail(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.getSubmissionDetail(id, user));
    }

    @PostMapping("/{id}/autosave")
    public ApiResponse<AutosaveResult> autosave(@PathVariable long id,
                                                @Valid @RequestBody AutosaveRequest request,
                                                Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(attemptService.autosave(id, request, user));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<SubmitResult> submit(@PathVariable long id,
                                            @Valid @RequestBody SubmitRequest request,
                                            Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(attemptService.submit(id, request, user));
    }

    @PostMapping("/{id}/grade")
    public ApiResponse<SubmissionDetailView> grade(@PathVariable long id,
                                                   @Valid @RequestBody GradeSubmissionRequest request,
                                                   Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.manualGrade(id, request, user));
    }

    @PostMapping("/{id}/appeals")
    public ApiResponse<AppealView> createAppeal(@PathVariable long id,
                                                @Valid @RequestBody AppealCreateRequest request,
                                                Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.createAppeal(id, request, user));
    }
}
