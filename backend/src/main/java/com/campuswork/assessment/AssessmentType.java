package com.campuswork.assessment;

import com.campuswork.common.exception.BusinessException;

public enum AssessmentType {

    HOMEWORK("作业"),
    EXAM("考试");

    private final String label;

    AssessmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AssessmentType parse(String value) {
        try {
            return AssessmentType.valueOf(value);
        } catch (Exception ex) {
            throw new BusinessException("不支持的作业/考试类型：" + value);
        }
    }
}
