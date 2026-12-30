package com.campuswork.notification.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.campuswork.notification.dto.NotificationView;

@Service
public class NotificationService {

    private final JdbcTemplate jdbcTemplate;

    public NotificationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void send(long userId, String type, String title, String content) {
        jdbcTemplate.update(
                "insert into notification (user_id, type, title, content) values (?, ?, ?, ?)",
                userId, type, title, content);
    }

    public void sendToEnrolledStudents(long teachingClassId, String type, String title, String content) {
        List<Long> studentIds = jdbcTemplate.queryForList(
                "select distinct student_id from enrollment where teaching_class_id = ?",
                Long.class, teachingClassId);
        for (Long studentId : studentIds) {
            send(studentId, type, title, content);
        }
    }

    public List<NotificationView> list(long userId) {
        return jdbcTemplate.query("""
                        select id, title, content, type, read_flag, created_at
                        from notification
                        where user_id = ?
                        order by id desc
                        limit 100
                        """,
                (rs, rowNum) -> new NotificationView(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("type"),
                        rs.getBoolean("read_flag"),
                        rs.getObject("created_at", java.time.OffsetDateTime.class)),
                userId);
    }

    public long unreadCount(long userId) {
        Long count = jdbcTemplate.queryForObject(
                "select count(*) from notification where user_id = ? and read_flag = false",
                Long.class, userId);
        return count == null ? 0L : count;
    }

    public void markRead(long notificationId, long userId) {
        jdbcTemplate.update(
                "update notification set read_flag = true where id = ? and user_id = ?",
                notificationId, userId);
    }

    public void markAllRead(long userId) {
        jdbcTemplate.update("update notification set read_flag = true where user_id = ? and read_flag = false", userId);
    }
}
