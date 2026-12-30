package com.campuswork.curriculum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TeachingClassSaveRequest(
        @NotBlank(message = "教学班名称不能为空")
        @Size(max = 64, message = "教学班名称最长 64 个字符")
        String name,
        @NotNull(message = "课程不能为空")
        Long courseId,
        @NotNull(message = "学期不能为空")
        Long semesterId,
        @NotNull(message = "任课教师不能为空")
        Long teacherId) {
}
