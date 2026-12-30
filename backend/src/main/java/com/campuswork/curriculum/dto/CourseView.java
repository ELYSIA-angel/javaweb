package com.campuswork.curriculum.dto;

import java.math.BigDecimal;

public record CourseView(Long id, String code, String name, BigDecimal credits, String description) {
}
