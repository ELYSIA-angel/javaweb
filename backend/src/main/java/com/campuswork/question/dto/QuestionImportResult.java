package com.campuswork.question.dto;

import java.util.List;

public record QuestionImportResult(int successCount, int failedCount, List<String> errors) {
}
