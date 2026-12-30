package com.campuswork.common.security;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/**
 * 从登录态中解析角色。一个用户可能有多个角色，按优先级取“主角色”。
 */
public final class AuthUtils {

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_EDU_ADMIN = "EDU_ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    public static final List<String> ROLE_PRIORITY = List.of(
            ROLE_SUPER_ADMIN, ROLE_EDU_ADMIN, ROLE_TEACHER, ROLE_STUDENT);

    private AuthUtils() {
    }

    public static Set<String> roleCodes(Authentication authentication) {
        if (authentication == null) {
            return Set.of();
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.startsWith("ROLE_") ? authority.substring(5) : authority)
                .collect(Collectors.toSet());
    }

    public static String primaryRole(Authentication authentication) {
        Set<String> codes = roleCodes(authentication);
        return ROLE_PRIORITY.stream()
                .filter(codes::contains)
                .findFirst()
                .orElse(codes.stream().findFirst().orElse(""));
    }

    public static boolean hasAnyRole(Authentication authentication, String... roles) {
        Set<String> codes = roleCodes(authentication);
        for (String role : roles) {
            if (codes.contains(role)) {
                return true;
            }
        }
        return false;
    }

    public static void requireAnyRole(Authentication authentication, String... roles) {
        if (!hasAnyRole(authentication, roles)) {
            throw new com.campuswork.common.exception.BusinessException("无权限执行该操作");
        }
    }

    public static boolean isAdmin(Authentication authentication) {
        return hasAnyRole(authentication, ROLE_SUPER_ADMIN, ROLE_EDU_ADMIN);
    }

    public static boolean isAdminRole(String roleCode) {
        return ROLE_SUPER_ADMIN.equals(roleCode) || ROLE_EDU_ADMIN.equals(roleCode);
    }
}
