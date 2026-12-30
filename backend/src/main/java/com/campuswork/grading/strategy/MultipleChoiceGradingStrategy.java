package com.campuswork.grading.strategy;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.campuswork.question.QuestionType;

@Component
public class MultipleChoiceGradingStrategy implements GradingStrategy {

    @Override
    public QuestionType type() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public boolean isCorrect(String standardAnswer, String answer) {
        return normalize(standardAnswer).equals(normalize(answer));
    }

    private String normalize(String raw) {
        return Arrays.stream(raw.split("[,，\\s]+"))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .map(token -> token.toUpperCase())
                .distinct()
                .sorted()
                .collect(Collectors.joining(","));
    }
}
