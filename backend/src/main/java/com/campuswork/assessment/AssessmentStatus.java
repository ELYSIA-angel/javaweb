package com.campuswork.assessment;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.campuswork.common.exception.BusinessException;

/**
 * 作业/考试状态机（枚举 + 合法迁移表）。
 * 草稿 → 已发布 → 进行中 → 已截止 → 批改中 → 已出分 → 已归档
 */
public enum AssessmentStatus {

    DRAFT("草稿"),
    PUBLISHED("已发布"),
    RUNNING("进行中"),
    CLOSED("已截止"),
    GRADING("批改中"),
    GRADED("已出分"),
    ARCHIVED("已归档");

    private static final Map<AssessmentStatus, Set<AssessmentStatus>> TRANSITIONS = new EnumMap<>(AssessmentStatus.class);

    static {
        TRANSITIONS.put(DRAFT, EnumSet.of(PUBLISHED));
        TRANSITIONS.put(PUBLISHED, EnumSet.of(RUNNING, CLOSED));
        TRANSITIONS.put(RUNNING, EnumSet.of(CLOSED));
        TRANSITIONS.put(CLOSED, EnumSet.of(GRADING, GRADED));
        TRANSITIONS.put(GRADING, EnumSet.of(GRADED));
        TRANSITIONS.put(GRADED, EnumSet.of(ARCHIVED));
        TRANSITIONS.put(ARCHIVED, EnumSet.noneOf(AssessmentStatus.class));
    }

    private final String label;

    AssessmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canTransitionTo(AssessmentStatus target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public void ensureCanTransitionTo(AssessmentStatus target) {
        if (!canTransitionTo(target)) {
            throw new BusinessException("当前状态「" + this.label + "」不允许变更为「" + target.label + "」");
        }
    }

    public static AssessmentStatus parse(String value) {
        try {
            return AssessmentStatus.valueOf(value);
        } catch (Exception ex) {
            throw new BusinessException("未知的考试状态：" + value);
        }
    }
}
