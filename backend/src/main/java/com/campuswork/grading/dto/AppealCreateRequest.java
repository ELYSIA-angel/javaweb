package com.campuswork.grading.dto;

import jakarta.validation.constraints.NotBlank;

public record AppealCreateRequest(@NotBlank(message = "申诉理由不能为空") String reason) {
}
