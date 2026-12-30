package com.campuswork.assessment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RandomRuleRequest(
        String type,
        String difficulty,
        String knowledgePoint,
        @NotNull(message = "随机抽题数量不能为空")
        @Min(value = 1, message = "至少抽取 1 道题")
        @Max(value = 50, message = "最多抽取 50 道题")
        Integer count) {
}
