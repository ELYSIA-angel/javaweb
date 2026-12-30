package com.campuswork.grading.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record SubmissionDetailView(
        Long id,
        Long assessmentId,
        String assessmentTitle,
        String assessmentStatus,
        String assessmentType,
        Long studentId,
        String studentName,
        String studentNo,
        String className,
        String status,
        String statusLabel,
        OffsetDateTime startedAt,
        OffsetDateTime submittedAt,
        BigDecimal objectiveScore,
        BigDecimal judgeScore,
        BigDecimal subjectiveScore,
        BigDecimal totalScore,
        BigDecimal totalScoreMax,
        List<AnswerDetailView> answers) {
}
