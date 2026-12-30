package com.campuswork.file.dto;

import java.time.OffsetDateTime;

public record FileAssetView(
        Long id,
        String originalName,
        String contentType,
        long size,
        Long uploadedBy,
        String uploaderName,
        OffsetDateTime createdAt) {
}
