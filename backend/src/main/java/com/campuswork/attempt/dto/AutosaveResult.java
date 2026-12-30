package com.campuswork.attempt.dto;

import java.time.OffsetDateTime;

public record AutosaveResult(int version, OffsetDateTime savedAt) {
}
