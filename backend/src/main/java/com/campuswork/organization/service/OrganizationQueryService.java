package com.campuswork.organization.service;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campuswork.common.exception.BusinessException;
import com.campuswork.organization.dto.ClassGroupSaveRequest;
import com.campuswork.organization.dto.ClassGroupView;
import com.campuswork.organization.dto.MajorSaveRequest;
import com.campuswork.organization.dto.MajorView;
import com.campuswork.organization.dto.SemesterView;
import com.campuswork.organization.dto.TeacherOptionView;

/**
 * 组织架构：专业、班级、学期的查询，以及管理员对专业/班级的维护。
 */
@Service
public class OrganizationQueryService {

    private final JdbcTemplate jdbcTemplate;

    public OrganizationQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MajorView> listMajors() {
        return jdbcTemplate.query(
                "select id, code, name from major order by id",
                (rs, rowNum) -> new MajorView(
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("name")));
    }

    public List<ClassGroupView> listClasses() {
        return jdbcTemplate.query(
                "select cg.id, cg.name, cg.grade, cg.major_id, m.name as major_name "
                        + "from class_group cg join major m on m.id = cg.major_id order by cg.id",
                (rs, rowNum) -> new ClassGroupView(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getInt("grade"),
                        rs.getLong("major_id"),
                        rs.getString("major_name")));
    }

    public List<SemesterView> listSemesters() {
        return jdbcTemplate.query(
                "select id, name, start_date, end_date, active from semester order by start_date desc",
                (rs, rowNum) -> new SemesterView(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getObject("start_date", LocalDate.class),
                        rs.getObject("end_date", LocalDate.class),
                        rs.getBoolean("active")));
    }

    public List<TeacherOptionView> listTeachers() {
        return jdbcTemplate.query("""
                        select distinct u.id, u.username, u.real_name
                        from sys_user u
                        join sys_user_role ur on ur.user_id = u.id
                        join sys_role r on r.id = ur.role_id
                        where r.code = 'TEACHER' and u.enabled = true
                        order by u.id
                        """,
                (rs, rowNum) -> new TeacherOptionView(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("real_name")));
    }

    // ---------- 专业维护 ----------

    @Transactional
    public MajorView createMajor(MajorSaveRequest request) {
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        if (count("select count(*) from major where code = ?", code) > 0) {
            throw new BusinessException("专业代码已存在：" + code);
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into major (code, name) values (?, ?)", new String[]{"id"});
            ps.setString(1, code);
            ps.setString(2, name);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("专业创建失败");
        }
        return getMajor(key.longValue());
    }

    @Transactional
    public MajorView updateMajor(long id, MajorSaveRequest request) {
        getMajor(id);
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        if (count("select count(*) from major where code = ? and id <> ?", code, id) > 0) {
            throw new BusinessException("专业代码已存在：" + code);
        }
        jdbcTemplate.update("update major set code = ?, name = ? where id = ?", code, name, id);
        return getMajor(id);
    }

    @Transactional
    public void deleteMajor(long id) {
        getMajor(id);
        if (count("select count(*) from class_group where major_id = ?", id) > 0) {
            throw new BusinessException("该专业下仍有班级，无法删除");
        }
        if (count("select count(*) from sys_user where major_id = ?", id) > 0) {
            throw new BusinessException("该专业下仍有用户，无法删除");
        }
        jdbcTemplate.update("delete from major where id = ?", id);
    }

    private MajorView getMajor(long id) {
        List<MajorView> rows = jdbcTemplate.query(
                "select id, code, name from major where id = ?",
                (rs, rowNum) -> new MajorView(
                        rs.getLong("id"), rs.getString("code"), rs.getString("name")), id);
        if (rows.isEmpty()) {
            throw new BusinessException("专业不存在");
        }
        return rows.get(0);
    }

    // ---------- 班级维护 ----------

    @Transactional
    public ClassGroupView createClass(ClassGroupSaveRequest request) {
        String name = request.name().trim();
        ensureMajorExists(request.majorId());
        if (count("select count(*) from class_group where name = ? and major_id = ?",
                name, request.majorId()) > 0) {
            throw new BusinessException("该专业下已存在同名班级");
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "insert into class_group (name, grade, major_id) values (?, ?, ?)", new String[]{"id"});
            ps.setString(1, name);
            ps.setInt(2, request.grade());
            ps.setLong(3, request.majorId());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("班级创建失败");
        }
        return getClassGroup(key.longValue());
    }

    @Transactional
    public ClassGroupView updateClass(long id, ClassGroupSaveRequest request) {
        getClassGroup(id);
        String name = request.name().trim();
        ensureMajorExists(request.majorId());
        if (count("select count(*) from class_group where name = ? and major_id = ? and id <> ?",
                name, request.majorId(), id) > 0) {
            throw new BusinessException("该专业下已存在同名班级");
        }
        jdbcTemplate.update(
                "update class_group set name = ?, grade = ?, major_id = ? where id = ?",
                name, request.grade(), request.majorId(), id);
        return getClassGroup(id);
    }

    @Transactional
    public void deleteClass(long id) {
        getClassGroup(id);
        if (count("select count(*) from sys_user where class_id = ?", id) > 0) {
            throw new BusinessException("该班级下仍有学生，无法删除");
        }
        jdbcTemplate.update("delete from class_group where id = ?", id);
    }

    private ClassGroupView getClassGroup(long id) {
        List<ClassGroupView> rows = jdbcTemplate.query(
                "select cg.id, cg.name, cg.grade, cg.major_id, m.name as major_name "
                        + "from class_group cg join major m on m.id = cg.major_id where cg.id = ?",
                (rs, rowNum) -> new ClassGroupView(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getInt("grade"),
                        rs.getLong("major_id"),
                        rs.getString("major_name")),
                id);
        if (rows.isEmpty()) {
            throw new BusinessException("班级不存在");
        }
        return rows.get(0);
    }

    private void ensureMajorExists(Long majorId) {
        if (count("select count(*) from major where id = ?", majorId) == 0) {
            throw new BusinessException("所属专业不存在");
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private long count(String sql, Object... args) {
        Long value = jdbcTemplate.queryForObject(sql, Long.class, args);
        return value == null ? 0L : value;
    }
}
