package com.campuswork.grading.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AppealView(
        Long id,
        Long submissionId,
        Long assessmentId,
        String assessmentTitle,
        String assessmentStatus,
        Long studentId,
        String studentName,
        String reason,
        String status,
        String handleComment,
        OffsetDateTime createdAt,
        OffsetDateTime handledAt,
        BigDecimal totalScore,
        BigDecimal assessmentTotalScore) {
}
