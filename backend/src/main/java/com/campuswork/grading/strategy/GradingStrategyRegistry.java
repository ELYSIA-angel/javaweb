package com.campuswork.grading.strategy;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.campuswork.question.QuestionType;

/**
 * 判分策略注册表：题型 → 策略。非客观题（简答、编程）不走同步判分。
 */
@Component
public class GradingStrategyRegistry {

    private final Map<QuestionType, GradingStrategy> strategies = new EnumMap<>(QuestionType.class);

    public GradingStrategyRegistry(List<GradingStrategy> strategies) {
        strategies.forEach(strategy -> this.strategies.put(strategy.type(), strategy));
    }

    public boolean supports(QuestionType type) {
        return strategies.containsKey(type);
    }

    public GradingResult grade(String typeCode, String standardAnswer, String answer, BigDecimal maxScore) {
        QuestionType type = QuestionType.parse(typeCode);
        GradingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            return new GradingResult(false, BigDecimal.ZERO, null, "该题型需要人工或异步判分");
        }
        return strategy.grade(standardAnswer, answer, maxScore);
    }
}
