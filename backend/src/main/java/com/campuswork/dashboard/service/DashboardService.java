package com.campuswork.dashboard.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.campuswork.common.security.AuthUtils;
import com.campuswork.identity.dto.UserInfo;

@Service
public class DashboardService {

    private final JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Long> summary(UserInfo user) {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("majors", count("select count(*) from major"));
        result.put("classes", count("select count(*) from class_group"));
        result.put("courses", count("select count(*) from course"));
        result.put("teachingClasses", count("select count(*) from teaching_class"));
        result.put("users", count("select count(*) from sys_user"));
        result.put("unread", count("select count(*) from notification where user_id = ? and read_flag = false", user.id()));

        long assessments;
        long toGrade = 0L;
        long todoAssessments = 0L;
        long mySubmissions = 0L;
        if (AuthUtils.ROLE_TEACHER.equals(user.primaryRole())) {
            assessments = count("select count(*) from assessment where created_by = ?", user.id());
            toGrade = count("""
                    select count(*) from submission s
                    join assessment a on a.id = s.assessment_id
                    where a.created_by = ? and s.status = 'SUBMITTED'
                    """, user.id());
        } else if (AuthUtils.ROLE_STUDENT.equals(user.primaryRole())) {
            assessments = count("""
                    select count(*) from assessment a
                    join enrollment e on e.teaching_class_id = a.teaching_class_id and e.student_id = ?
                    where a.status <> 'DRAFT'
                    """, user.id());
            todoAssessments = count("""
                    select count(*) from assessment a
                    join enrollment e on e.teaching_class_id = a.teaching_class_id and e.student_id = ?
                    where a.status in ('PUBLISHED', 'RUNNING')
                      and not exists (select 1 from submission s
                                      where s.assessment_id = a.id and s.student_id = ?
                                        and s.status <> 'IN_PROGRESS')
                    """, user.id(), user.id());
            mySubmissions = count("""
                    select count(*) from submission where student_id = ? and status in ('SUBMITTED', 'GRADED')
                    """, user.id());
        } else {
            assessments = count("select count(*) from assessment");
            toGrade = count("select count(*) from submission where status = 'SUBMITTED'");
        }
        result.put("assessments", assessments);
        result.put("toGrade", toGrade);
        result.put("todoAssessments", todoAssessments);
        result.put("mySubmissions", mySubmissions);
        return result;
    }

    private long count(String sql, Object... args) {
        Long value = jdbcTemplate.queryForObject(sql, Long.class, args);
        return value == null ? 0L : value;
    }
}
