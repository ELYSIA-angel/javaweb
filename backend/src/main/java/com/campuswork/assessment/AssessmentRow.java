package com.campuswork.assessment;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 数据库中的试卷原始行（内部使用）。
 */
public record AssessmentRow(
        Long id,
        String title,
        String type,
        Long teachingClassId,
        String teachingClassName,
        String courseName,
        Long createdBy,
        String teacherName,
        String status,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        Integer durationMinutes,
        BigDecimal totalScore,
        String description,
        OffsetDateTime publishedAt,
        long questionCount,
        long submittedCount) {
}
