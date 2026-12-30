package com.campuswork.organization.dto;

import java.time.LocalDate;

public record SemesterView(Long id, String name, LocalDate startDate, LocalDate endDate, boolean active) {
}
