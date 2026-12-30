package com.campuswork.assessment.dto;

import java.math.BigDecimal;
import java.util.List;

import com.campuswork.question.dto.QuestionOptionView;

public record AssessmentQuestionView(
        Long questionId,
        int sortOrder,
        BigDecimal score,
        String type,
        String typeLabel,
        String title,
        String difficulty,
        String knowledgePoint,
        List<QuestionOptionView> options,
        String standardAnswer,
        String programmingLanguage) {
}
