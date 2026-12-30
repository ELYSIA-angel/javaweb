package com.campuswork.identity.service;

import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.identity.dto.LoginRequest;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.entity.SysUser;
import com.campuswork.identity.repository.SysUserRepository;

@Service
public class AuthService {

    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(SysUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
    }

    public UserInfo login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        SysUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        if (!user.isEnabled()) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.getCode()))
                .toList();
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                user.getUsername(), null, authorities);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return toUserInfo(user);
    }

    public UserInfo currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BusinessException("未登录");
        }
        SysUser user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return toUserInfo(user);
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
    }

    private UserInfo toUserInfo(SysUser user) {
        Set<String> codes = user.getRoles().stream()
                .map(role -> role.getCode())
                .collect(java.util.stream.Collectors.toSet());
        List<String> orderedRoles = AuthUtils.ROLE_PRIORITY.stream()
                .filter(codes::contains)
                .toList();
        String primaryRole = orderedRoles.isEmpty() ? "" : orderedRoles.get(0);
        return new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                orderedRoles,
                primaryRole,
                user.getMajorId(),
                user.getClassId(),
                user.getStudentNo());
    }
}
