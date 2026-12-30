package com.campuswork.grading.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SubmissionRowView(
        Long id,
        Long studentId,
        String studentName,
        String studentNo,
        String className,
        String status,
        String statusLabel,
        OffsetDateTime submittedAt,
        BigDecimal totalScore,
        boolean hasPendingAppeal) {
}
