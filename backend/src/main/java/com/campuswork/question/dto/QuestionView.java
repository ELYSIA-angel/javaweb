package com.campuswork.question.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record QuestionView(
        Long id,
        String type,
        String typeLabel,
        String title,
        String difficulty,
        String difficultyLabel,
        String knowledgePoint,
        BigDecimal defaultScore,
        List<QuestionOptionView> options,
        String standardAnswer,
        String programmingLanguage,
        Long createdBy,
        String creatorName,
        boolean enabled,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
