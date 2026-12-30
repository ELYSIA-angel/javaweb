package com.campuswork.grading.strategy;

import java.math.BigDecimal;

import com.campuswork.question.QuestionType;

/**
 * 判分策略：每种客观题型一个实现，新增题型时无需改动原有判分代码。
 */
public interface GradingStrategy {

    QuestionType type();

    boolean isCorrect(String standardAnswer, String answer);

    default GradingResult grade(String standardAnswer, String answer, BigDecimal maxScore) {
        String trimmed = answer == null ? "" : answer.trim();
        if (trimmed.isEmpty()) {
            return new GradingResult(true, BigDecimal.ZERO, false, "未作答");
        }
        boolean correct = isCorrect(standardAnswer == null ? "" : standardAnswer.trim(), trimmed);
        return new GradingResult(true,
                correct ? maxScore : BigDecimal.ZERO,
                correct,
                correct ? "回答正确" : "回答错误");
    }
}
