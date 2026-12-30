package com.campuswork.assessment.assembly;

import java.math.BigDecimal;
import java.util.List;

public record PaperAssembly(List<AssembledQuestion> questions, BigDecimal totalScore) {
}
