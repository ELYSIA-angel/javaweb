package com.campuswork.attempt.dto;

import java.math.BigDecimal;

public record SubmitResult(
        Long submissionId,
        String status,
        String statusLabel,
        BigDecimal objectiveScore,
        BigDecimal judgeScore,
        BigDecimal subjectiveScore,
        BigDecimal totalScore,
        int pendingCount,
        boolean alreadySubmitted) {
}
