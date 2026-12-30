package com.campuswork.attempt;

public enum SubmissionStatus {

    IN_PROGRESS("作答中"),
    SUBMITTED("已交卷"),
    GRADED("已判分");

    private final String label;

    SubmissionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
