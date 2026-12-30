package com.campuswork.grading.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record GradeItemRequest(
        @NotNull(message = "题目 id 不能为空") Long questionId,
        @NotNull(message = "分数不能为空")
        @DecimalMin(value = "0", message = "分数不能为负数")
        BigDecimal score,
        String feedback) {
}
