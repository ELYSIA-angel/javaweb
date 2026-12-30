package com.campuswork.curriculum.dto;

public record TeachingClassView(
        Long id,
        String name,
        Long courseId,
        String courseName,
        Long semesterId,
        String semesterName,
        Long teacherId,
        String teacherName,
        long studentCount) {
}
