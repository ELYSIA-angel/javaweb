package com.campuswork.attempt.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record PaperView(
        Long assessmentId,
        String title,
        String type,
        String typeLabel,
        String description,
        BigDecimal totalScore,
        Integer durationMinutes,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        OffsetDateTime serverTime,
        Long submissionId,
        String submissionStatus,
        Integer version,
        boolean readOnly,
        List<PaperQuestion> questions) {
}
