package com.campuswork.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MajorSaveRequest(
        @NotBlank(message = "专业代码不能为空")
        @Size(max = 32, message = "专业代码最长 32 个字符")
        String code,
        @NotBlank(message = "专业名称不能为空")
        @Size(max = 64, message = "专业名称最长 64 个字符")
        String name) {
}
