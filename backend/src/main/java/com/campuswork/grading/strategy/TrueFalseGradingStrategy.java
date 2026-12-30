package com.campuswork.grading.strategy;

import org.springframework.stereotype.Component;

import com.campuswork.question.QuestionType;

@Component
public class TrueFalseGradingStrategy implements GradingStrategy {

    @Override
    public QuestionType type() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public boolean isCorrect(String standardAnswer, String answer) {
        return normalize(standardAnswer).equals(normalize(answer));
    }

    private String normalize(String raw) {
        String value = raw.trim();
        if (value.equalsIgnoreCase("true") || value.equals("T") || value.equals("对") || value.equals("正确")) {
            return "true";
        }
        return "false";
    }
}
