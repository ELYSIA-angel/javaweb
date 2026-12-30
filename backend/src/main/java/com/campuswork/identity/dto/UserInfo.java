package com.campuswork.identity.dto;

import java.util.List;

public record UserInfo(
        Long id,
        String username,
        String realName,
        List<String> roles,
        String primaryRole,
        Long majorId,
        Long classId,
        String studentNo) {
}
