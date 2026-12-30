package com.campuswork.question;

import com.campuswork.common.exception.BusinessException;

/**
 * 题型。objective = 可由判分策略自动判分。
 */
public enum QuestionType {

    SINGLE_CHOICE("单选题", true),
    MULTIPLE_CHOICE("多选题", true),
    TRUE_FALSE("判断题", true),
    FILL_BLANK("填空题", true),
    SHORT_ANSWER("简答题", false),
    PROGRAMMING("编程题", false);

    private final String label;
    private final boolean objective;

    QuestionType(String label, boolean objective) {
        this.label = label;
        this.objective = objective;
    }

    public String getLabel() {
        return label;
    }

    public boolean isObjective() {
        return objective;
    }

    public boolean isChoice() {
        return this == SINGLE_CHOICE || this == MULTIPLE_CHOICE;
    }

    public static QuestionType parse(String value) {
        try {
            return QuestionType.valueOf(value);
        } catch (Exception ex) {
            throw new BusinessException("不支持的题型：" + value);
        }
    }
}
