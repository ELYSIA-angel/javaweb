package com.campuswork.notification.dto;

import java.time.OffsetDateTime;

public record NotificationView(
        Long id,
        String title,
        String content,
        String type,
        boolean read,
        OffsetDateTime createdAt) {
}
