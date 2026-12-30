package com.campuswork.curriculum.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseSaveRequest(
        @NotBlank(message = "课程代码不能为空")
        @Size(max = 32, message = "课程代码最长 32 个字符")
        String code,
        @NotBlank(message = "课程名称不能为空")
        @Size(max = 128, message = "课程名称最长 128 个字符")
        String name,
        @DecimalMin(value = "0", message = "学分不能为负数")
        @DecimalMax(value = "99.9", message = "学分超出范围")
        BigDecimal credits,
        String description) {
}
