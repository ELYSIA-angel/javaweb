package com.campuswork.assessment.web;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.assessment.dto.AssessmentDetailView;
import com.campuswork.assessment.dto.AssessmentSaveRequest;
import com.campuswork.assessment.dto.AssessmentView;
import com.campuswork.assessment.service.AssessmentService;
import com.campuswork.attempt.dto.PaperView;
import com.campuswork.attempt.service.AttemptService;
import com.campuswork.common.api.ApiResponse;
import com.campuswork.grading.dto.SubmissionRowView;
import com.campuswork.grading.service.GradingService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final AttemptService attemptService;
    private final GradingService gradingService;
    private final AuthService authService;

    public AssessmentController(AssessmentService assessmentService,
                                AttemptService attemptService,
                                GradingService gradingService,
                                AuthService authService) {
        this.assessmentService = assessmentService;
        this.attemptService = attemptService;
        this.gradingService = gradingService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<AssessmentView>> list(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.list(user));
    }

    @GetMapping("/{id}")
    public ApiResponse<AssessmentDetailView> detail(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.getDetail(id, user));
    }

    @PostMapping
    public ApiResponse<AssessmentDetailView> create(@Valid @RequestBody AssessmentSaveRequest request,
                                                    Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.create(request, user));
    }

    @PutMapping("/{id}")
    public ApiResponse<AssessmentDetailView> update(@PathVariable long id,
                                                    @Valid @RequestBody AssessmentSaveRequest request,
                                                    Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.update(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        assessmentService.delete(id, user);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/publish")
    public ApiResponse<AssessmentDetailView> publish(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.publish(id, user));
    }

    @PostMapping("/{id}/close")
    public ApiResponse<AssessmentDetailView> close(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.close(id, user));
    }

    @PostMapping("/{id}/publish-grades")
    public ApiResponse<AssessmentDetailView> publishGrades(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.publishGrades(id, user));
    }

    @PostMapping("/{id}/archive")
    public ApiResponse<AssessmentDetailView> archive(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(assessmentService.archive(id, user));
    }

    @GetMapping("/{id}/submissions")
    public ApiResponse<List<SubmissionRowView>> submissions(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(gradingService.listSubmissions(id, user));
    }

    @GetMapping("/{id}/paper")
    public ApiResponse<PaperView> paper(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(attemptService.getPaper(id, user));
    }
}
