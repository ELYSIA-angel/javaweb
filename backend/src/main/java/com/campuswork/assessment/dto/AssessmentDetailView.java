package com.campuswork.assessment.dto;

import java.util.List;

public record AssessmentDetailView(AssessmentView assessment, List<AssessmentQuestionView> questions) {
}
