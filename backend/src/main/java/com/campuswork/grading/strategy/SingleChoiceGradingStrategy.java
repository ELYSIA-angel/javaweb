package com.campuswork.grading.strategy;

import org.springframework.stereotype.Component;

import com.campuswork.question.QuestionType;

@Component
public class SingleChoiceGradingStrategy implements GradingStrategy {

    @Override
    public QuestionType type() {
        return QuestionType.SINGLE_CHOICE;
    }

    @Override
    public boolean isCorrect(String standardAnswer, String answer) {
        return standardAnswer.trim().equalsIgnoreCase(answer.trim());
    }
}
