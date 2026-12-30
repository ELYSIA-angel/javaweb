package com.campuswork.judging.adapter;

public record JudgeResult(
        String verdict,
        boolean accepted,
        int passedCases,
        int totalCases,
        String message) {
}
