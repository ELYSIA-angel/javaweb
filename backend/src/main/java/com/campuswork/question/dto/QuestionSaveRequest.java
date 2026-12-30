package com.campuswork.question.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record QuestionSaveRequest(
        @NotBlank(message = "题型不能为空") String type,
        @NotBlank(message = "题干不能为空") String title,
        String difficulty,
        String knowledgePoint,
        BigDecimal defaultScore,
        List<QuestionOptionView> options,
        String standardAnswer,
        String programmingLanguage) {
}
