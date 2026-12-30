package com.campuswork.curriculum.web;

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
import com.campuswork.curriculum.dto.CourseSaveRequest;
import com.campuswork.curriculum.dto.CourseView;
import com.campuswork.curriculum.dto.TeachingClassSaveRequest;
import com.campuswork.curriculum.dto.TeachingClassView;
import com.campuswork.curriculum.service.CurriculumQueryService;

@RestController
@RequestMapping("/api")
public class CurriculumController {

    private final CurriculumQueryService curriculumQueryService;

    public CurriculumController(CurriculumQueryService curriculumQueryService) {
        this.curriculumQueryService = curriculumQueryService;
    }

    @GetMapping("/courses")
    public ApiResponse<List<CourseView>> courses() {
        return ApiResponse.ok(curriculumQueryService.listCourses());
    }

    @PostMapping("/courses")
    public ApiResponse<CourseView> createCourse(@Valid @RequestBody CourseSaveRequest request,
                                                Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(curriculumQueryService.createCourse(request));
    }

    @PutMapping("/courses/{id}")
    public ApiResponse<CourseView> updateCourse(@PathVariable long id,
                                                @Valid @RequestBody CourseSaveRequest request,
                                                Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(curriculumQueryService.updateCourse(id, request));
    }

    @DeleteMapping("/courses/{id}")
    public ApiResponse<Void> deleteCourse(@PathVariable long id, Authentication authentication) {
        requireAdmin(authentication);
        curriculumQueryService.deleteCourse(id);
        return ApiResponse.ok();
    }

    @GetMapping("/teaching-classes")
    public ApiResponse<List<TeachingClassView>> teachingClasses(Authentication authentication) {
        String username = authentication.getName();
        String primaryRole = AuthUtils.primaryRole(authentication);
        return ApiResponse.ok(curriculumQueryService.listTeachingClasses(username, primaryRole));
    }

    @PostMapping("/teaching-classes")
    public ApiResponse<TeachingClassView> createTeachingClass(@Valid @RequestBody TeachingClassSaveRequest request,
                                                              Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(curriculumQueryService.createTeachingClass(request));
    }

    @PutMapping("/teaching-classes/{id}")
    public ApiResponse<TeachingClassView> updateTeachingClass(@PathVariable long id,
                                                              @Valid @RequestBody TeachingClassSaveRequest request,
                                                              Authentication authentication) {
        requireAdmin(authentication);
        return ApiResponse.ok(curriculumQueryService.updateTeachingClass(id, request));
    }

    @DeleteMapping("/teaching-classes/{id}")
    public ApiResponse<Void> deleteTeachingClass(@PathVariable long id, Authentication authentication) {
        requireAdmin(authentication);
        curriculumQueryService.deleteTeachingClass(id);
        return ApiResponse.ok();
    }

    private void requireAdmin(Authentication authentication) {
        AuthUtils.requireAnyRole(authentication, AuthUtils.ROLE_SUPER_ADMIN, AuthUtils.ROLE_EDU_ADMIN);
    }
}
