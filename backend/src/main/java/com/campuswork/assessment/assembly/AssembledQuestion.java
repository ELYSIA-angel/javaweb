package com.campuswork.assessment.assembly;

import java.math.BigDecimal;

public record AssembledQuestion(Long questionId, BigDecimal score, int sortOrder) {
}
