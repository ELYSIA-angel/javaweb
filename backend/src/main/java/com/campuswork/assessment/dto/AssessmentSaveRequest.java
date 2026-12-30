package com.campuswork.assessment.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssessmentSaveRequest(
        @NotBlank(message = "标题不能为空") String title,
        @NotBlank(message = "类型不能为空") String type,
        @NotNull(message = "教学班不能为空") Long teachingClassId,
        @NotNull(message = "开始时间不能为空") OffsetDateTime startTime,
        @NotNull(message = "结束时间不能为空") OffsetDateTime endTime,
        Integer durationMinutes,
        @DecimalMin(value = "1", message = "总分至少为 1") BigDecimal totalScore,
        String description,
        String assembly,
        List<@Valid QuestionItemRequest> questions,
        @Valid RandomRuleRequest randomRule) {
}
