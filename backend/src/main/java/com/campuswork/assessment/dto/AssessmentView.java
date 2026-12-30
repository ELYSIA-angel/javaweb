package com.campuswork.assessment.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AssessmentView(
        Long id,
        String title,
        String type,
        String typeLabel,
        Long teachingClassId,
        String teachingClassName,
        String courseName,
        Long createdBy,
        String teacherName,
        String status,
        String statusLabel,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        Integer durationMinutes,
        BigDecimal totalScore,
        String description,
        OffsetDateTime publishedAt,
        long questionCount,
        long submittedCount,
        Long mySubmissionId,
        String mySubmissionStatus,
        BigDecimal myScore,
        boolean gradedVisible) {
}
