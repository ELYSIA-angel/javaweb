package com.campuswork.attempt.dto;

import jakarta.validation.constraints.NotNull;

public record AutosaveRequest(
        @NotNull(message = "题目 id 不能为空") Long questionId,
        String answer,
        @NotNull(message = "版本号不能为空") Integer expectedVersion) {
}
