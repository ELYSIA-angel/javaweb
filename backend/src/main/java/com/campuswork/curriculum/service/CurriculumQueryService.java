package com.campuswork.curriculum.service;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.curriculum.dto.CourseSaveRequest;
import com.campuswork.curriculum.dto.CourseView;
import com.campuswork.curriculum.dto.TeachingClassSaveRequest;
import com.campuswork.curriculum.dto.TeachingClassView;

/**
 * 课程与教学班：查询（按角色裁剪数据范围）+ 管理员对课程/教学班的维护。
 */
@Service
public class CurriculumQueryService {

    private static final String TEACHING_CLASS_BASE_SQL = """
            select tc.id, tc.name, tc.course_id, c.name as course_name,
                   tc.semester_id, s.name as semester_name,
                   tc.teacher_id, u.real_name as teacher_name,
                   (select count(*) from enrollment e2 where e2.teaching_class_id = tc.id) as student_count
            from teaching_class tc
            join course c on c.id = tc.course_id
            join semester s on s.id = tc.semester_id
            join sys_user u on u.id = tc.teacher_id
            """;

    private final JdbcTemplate jdbcTemplate;

    public CurriculumQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CourseView> listCourses() {
        return jdbcTemplate.query(
                "select id, code, name, credits, description from course order by id",
                (rs, rowNum) -> new CourseView(
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getBigDecimal("credits"),
                        rs.getString("description")));
    }

    public List<TeachingClassView> listTeachingClasses(String username, String primaryRole) {
        String sql;
        Object[] args;
        if (AuthUtils.ROLE_STUDENT.equals(primaryRole)) {
            sql = TEACHING_CLASS_BASE_SQL + """
                    where exists (
                        select 1 from enrollment e
                        join sys_user st on st.id = e.student_id
                        where e.teaching_class_id = tc.id and st.username = ?
                    )
                    order by tc.id
                    """;
            args = new Object[]{username};
        } else if (AuthUtils.ROLE_TEACHER.equals(primaryRole)) {
            sql = TEACHING_CLASS_BASE_SQL + " where u.username = ? order by tc.id";
            args = new Object[]{username};
        } else {
            sql = TEACHING_CLASS_BASE_SQL + " order by tc.id";
            args = new Object[]{};
        }
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapTeachingClass(rs), args);
    }

    // ---------- 课程维护 ----------

    @Transactional
    public CourseView createCourse(CourseSaveRequest request) {
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        BigDecimal credits = request.credits() == null ? BigDecimal.ZERO : request.credits();
        if (count("select count(*) from course where code = ?", code) > 0) {
            throw new BusinessException("课程代码已存在：" + code);
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into course (code, name, credits, description) values (?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setBigDecimal(3, credits);
            ps.setString(4, trimToNull(request.description()));
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("课程创建失败");
        }
        return getCourse(key.longValue());
    }

    @Transactional
    public CourseView updateCourse(long id, CourseSaveRequest request) {
        getCourse(id);
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        BigDecimal credits = request.credits() == null ? BigDecimal.ZERO : request.credits();
        if (count("select count(*) from course where code = ? and id <> ?", code, id) > 0) {
            throw new BusinessException("课程代码已存在：" + code);
        }
        jdbcTemplate.update(
                "update course set code = ?, name = ?, credits = ?, description = ? where id = ?",
                code, name, credits, trimToNull(request.description()), id);
        return getCourse(id);
    }

    @Transactional
    public void deleteCourse(long id) {
        getCourse(id);
        if (count("select count(*) from teaching_class where course_id = ?", id) > 0) {
            throw new BusinessException("该课程已被教学班引用，无法删除");
        }
        jdbcTemplate.update("delete from course where id = ?", id);
    }

    private CourseView getCourse(long id) {
        List<CourseView> rows = jdbcTemplate.query(
                "select id, code, name, credits, description from course where id = ?",
                (rs, rowNum) -> new CourseView(
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getBigDecimal("credits"),
                        rs.getString("description")),
                id);
        if (rows.isEmpty()) {
            throw new BusinessException("课程不存在");
        }
        return rows.get(0);
    }

    // ---------- 教学班维护 ----------

    @Transactional
    public TeachingClassView createTeachingClass(TeachingClassSaveRequest request) {
        String name = request.name().trim();
        validateTeachingClassRefs(request);
        if (count("select count(*) from teaching_class where name = ? and semester_id = ?",
                name, request.semesterId()) > 0) {
            throw new BusinessException("该学期下已存在同名教学班");
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into teaching_class (course_id, semester_id, teacher_id, name) values (?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setLong(1, request.courseId());
            ps.setLong(2, request.semesterId());
            ps.setLong(3, request.teacherId());
            ps.setString(4, name);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("教学班创建失败");
        }
        return getTeachingClass(key.longValue());
    }

    @Transactional
    public TeachingClassView updateTeachingClass(long id, TeachingClassSaveRequest request) {
        getTeachingClass(id);
        String name = request.name().trim();
        validateTeachingClassRefs(request);
        if (count("select count(*) from teaching_class where name = ? and semester_id = ? and id <> ?",
                name, request.semesterId(), id) > 0) {
            throw new BusinessException("该学期下已存在同名教学班");
        }
        jdbcTemplate.update(
                "update teaching_class set course_id = ?, semester_id = ?, teacher_id = ?, name = ? where id = ?",
                request.courseId(), request.semesterId(), request.teacherId(), name, id);
        return getTeachingClass(id);
    }

    @Transactional
    public void deleteTeachingClass(long id) {
        getTeachingClass(id);
        if (count("select count(*) from assessment where teaching_class_id = ?", id) > 0) {
            throw new BusinessException("该教学班下已有作业/考试，无法删除");
        }
        jdbcTemplate.update("delete from teaching_class where id = ?", id);
    }

    private TeachingClassView getTeachingClass(long id) {
        List<TeachingClassView> rows = jdbcTemplate.query(
                TEACHING_CLASS_BASE_SQL + " where tc.id = ?",
                (rs, rowNum) -> mapTeachingClass(rs), id);
        if (rows.isEmpty()) {
            throw new BusinessException("教学班不存在");
        }
        return rows.get(0);
    }

    private void validateTeachingClassRefs(TeachingClassSaveRequest request) {
        if (count("select count(*) from course where id = ?", request.courseId()) == 0) {
            throw new BusinessException("课程不存在");
        }
        if (count("select count(*) from semester where id = ?", request.semesterId()) == 0) {
            throw new BusinessException("学期不存在");
        }
        if (count("""
                select count(*) from sys_user u
                join sys_user_role ur on ur.user_id = u.id
                join sys_role r on r.id = ur.role_id
                where u.id = ? and r.code = 'TEACHER'
                """, request.teacherId()) == 0) {
            throw new BusinessException("任课教师不存在或不是教师角色");
        }
    }

    private TeachingClassView mapTeachingClass(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new TeachingClassView(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getLong("course_id"),
                rs.getString("course_name"),
                rs.getLong("semester_id"),
                rs.getString("semester_name"),
                rs.getLong("teacher_id"),
                rs.getString("teacher_name"),
                rs.getLong("student_count"));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private long count(String sql, Object... args) {
        Long value = jdbcTemplate.queryForObject(sql, Long.class, args);
        return value == null ? 0L : value;
    }
}
