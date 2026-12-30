package com.campuswork.assessment.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record QuestionItemRequest(
        @NotNull(message = "题目 id 不能为空") Long questionId,
        @NotNull(message = "题目分值不能为空")
        @DecimalMin(value = "0.5", message = "题目分值至少为 0.5")
        BigDecimal score) {
}
