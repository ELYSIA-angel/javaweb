package com.campuswork.organization.web;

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

import com.campuswork.common.api.ApiResponse;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.organization.dto.ClassGroupSaveRequest;
import com.campuswork.organization.dto.ClassGroupView;
import com.campuswork.organization.dto.MajorSaveRequest;
import com.campuswork.organization.dto.MajorView;
import com.campuswork.organization.dto.SemesterView;
import com.campuswork.organization.dto.TeacherOptionView;
import com.campuswork.organization.service.OrganizationQueryService;

@RestController
@RequestMapping("/api/org")
public class OrganizationController {

    private final OrganizationQueryService organizationQueryService;

    public OrganizationController(OrganizationQueryService organizationQueryService) {
        this.organizationQueryService = organizationQueryService;
    }

    @GetMapping("/majors")
    public ApiResponse<List<MajorView>> majors() {
        return ApiResponse.ok(organizationQueryService.listMajors());
    }

    @PostMapping("/majors")
    public ApiResponse<MajorView> createMajor(@Valid @RequestBody MajorSaveRequest request,
                                              Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(organizationQueryService.createMajor(request));
    }

    @PutMapping("/majors/{id}")
    public ApiResponse<MajorView> updateMajor(@PathVariable long id,
                                              @Valid @RequestBody MajorSaveRequest request,
                                              Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(organizationQueryService.updateMajor(id, request));
    }

    @DeleteMapping("/majors/{id}")
    public ApiResponse<Void> deleteMajor(@PathVariable long id, Authentication authentication) {
        requireAdmin(authentication);
        organizationQueryService.deleteMajor(id);
        return ApiResponse.ok();
    }

    @GetMapping("/classes")
    public ApiResponse<List<ClassGroupView>> classes() {
        return ApiResponse.ok(organizationQueryService.listClasses());
    }

    @PostMapping("/classes")
    public ApiResponse<ClassGroupView> createClass(@Valid @RequestBody ClassGroupSaveRequest request,
                                                   Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(organizationQueryService.createClass(request));
    }

    @PutMapping("/classes/{id}")
    public ApiResponse<ClassGroupView> updateClass(@PathVariable long id,
                                                   @Valid @RequestBody ClassGroupSaveRequest request,
                                                   Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(organizationQueryService.updateClass(id, request));
    }

    @DeleteMapping("/classes/{id}")
    public ApiResponse<Void> deleteClass(@PathVariable long id, Authentication authentication) {
        requireAdmin(authentication);
        organizationQueryService.deleteClass(id);
        return ApiResponse.ok();
    }

    @GetMapping("/semesters")
    public ApiResponse<List<SemesterView>> semesters() {
        return ApiResponse.ok(organizationQueryService.listSemesters());
    }

    @GetMapping("/teachers")
    public ApiResponse<List<TeacherOptionView>> teachers() {
        return ApiResponse.ok(organizationQueryService.listTeachers());
    }

    private void requireAdmin(Authentication authentication) {
        AuthUtils.requireAnyRole(authentication, AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN);
    }
}
