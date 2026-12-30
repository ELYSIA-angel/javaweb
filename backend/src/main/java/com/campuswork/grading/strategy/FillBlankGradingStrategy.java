package com.campuswork.grading.strategy;

import org.springframework.stereotype.Component;

import com.campuswork.question.QuestionType;

/**
 * 填空题：标准答案可用 | 分隔多个可接受答案，比较时忽略首尾空格与大小写。
 */
@Component
public class FillBlankGradingStrategy implements GradingStrategy {

    @Override
    public QuestionType type() {
        return QuestionType.FILL_BLANK;
    }

    @Override
    public boolean isCorrect(String standardAnswer, String answer) {
        String normalized = answer.trim().toLowerCase();
        for (String option : standardAnswer.split("\\|")) {
            if (option.trim().toLowerCase().equals(normalized)) {
                return true;
            }
        }
        return false;
    }
}
