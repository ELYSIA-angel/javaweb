package com.campuswork.attempt.dto;

import java.math.BigDecimal;
import java.util.List;

import com.campuswork.question.dto.QuestionOptionView;

public record PaperQuestion(
        Long questionId,
        int sortOrder,
        BigDecimal score,
        String type,
        String typeLabel,
        String title,
        List<QuestionOptionView> options,
        String programmingLanguage,
        String savedAnswer) {
}
