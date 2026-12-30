package com.campuswork.grading.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record GradeSubmissionRequest(
        @NotEmpty(message = "批改项不能为空")
        List<@Valid GradeItemRequest> items) {
}
