package com.campuswork.question;

import com.campuswork.common.exception.BusinessException;

public enum Difficulty {

    EASY("简单"),
    MEDIUM("中等"),
    HARD("困难");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Difficulty parseOrDefault(String value) {
        if (value == null || value.isBlank()) {
            return MEDIUM;
        }
        try {
            return Difficulty.valueOf(value);
        } catch (Exception ex) {
            throw new BusinessException("不支持的难度：" + value);
        }
    }
}
