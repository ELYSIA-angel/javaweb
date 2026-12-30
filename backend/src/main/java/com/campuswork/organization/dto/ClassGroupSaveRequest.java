package com.campuswork.organization.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClassGroupSaveRequest(
        @NotBlank(message = "班级名称不能为空")
        @Size(max = 64, message = "班级名称最长 64 个字符")
        String name,
        @NotNull(message = "年级不能为空")
        @Min(value = 2000, message = "年级格式不正确")
        @Max(value = 2100, message = "年级格式不正确")
        Integer grade,
        @NotNull(message = "所属专业不能为空")
        Long majorId) {
}
