package com.campuswork.grading.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AppealHandleRequest(
        @NotNull(message = "请选择是否接受申诉") Boolean accept,
        String comment,
        List<@Valid GradeItemRequest> adjustments) {
}
