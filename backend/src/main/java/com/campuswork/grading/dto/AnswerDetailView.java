package com.campuswork.grading.dto;

import java.math.BigDecimal;
import java.util.List;

import com.campuswork.question.dto.QuestionOptionView;

public record AnswerDetailView(
        Long questionId,
        int sortOrder,
        String type,
        String typeLabel,
        String title,
        List<QuestionOptionView> options,
        String standardAnswer,
        BigDecimal maxScore,
        String answer,
        BigDecimal score,
        Boolean correct,
        boolean graded,
        String feedback) {
}
