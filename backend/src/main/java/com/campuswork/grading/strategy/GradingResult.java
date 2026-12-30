package com.campuswork.grading.strategy;

import java.math.BigDecimal;

public record GradingResult(boolean graded, BigDecimal score, Boolean correct, String feedback) {
}
