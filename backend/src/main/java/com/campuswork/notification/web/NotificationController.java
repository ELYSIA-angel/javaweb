package com.campuswork.notification.web;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campuswork.common.api.ApiResponse;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.identity.service.AuthService;
import com.campuswork.notification.dto.NotificationView;
import com.campuswork.notification.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthService authService;

    public NotificationController(NotificationService notificationService, AuthService authService) {
        this.notificationService = notificationService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<NotificationView>> list(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(notificationService.list(user.id()));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        return ApiResponse.ok(notificationService.unreadCount(user.id()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable long id, Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        notificationService.markRead(id, user.id());
        return ApiResponse.ok();
    }

    @PostMapping("/read-all")
    public ApiResponse<Void> markAllRead(Authentication authentication) {
        UserInfo user = authService.currentUser(authentication);
        notificationService.markAllRead(user.id());
        return ApiResponse.ok();
    }
}
