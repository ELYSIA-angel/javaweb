package com.campuswork.attempt.dto;

import jakarta.validation.constraints.NotBlank;

public record SubmitRequest(@NotBlank(message = "requestId 不能为空") String requestId) {
}
