package com.campuswork.assessment.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.campuswork.assessment.AssessmentRow;
import com.campuswork.assessment.AssessmentStatus;
import com.campuswork.assessment.AssessmentType;
import com.campuswork.assessment.assembly.PaperAssembly;
import com.campuswork.assessment.assembly.PaperAssemblyStrategy;
import com.campuswork.assessment.dto.AssessmentDetailView;
import com.campuswork.assessment.dto.AssessmentQuestionView;
import com.campuswork.assessment.dto.AssessmentSaveRequest;
import com.campuswork.assessment.dto.AssessmentView;
import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.notification.service.NotificationService;
import com.campuswork.question.QuestionType;
import com.campuswork.question.dto.QuestionOptionView;

/**
 * 作业 / 考试：组卷、发布、状态机流转、成绩发布、通知。
 */
@Service
public class AssessmentService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JdbcTemplate jdbcTemplate;
    private final NotificationService notificationService;
    private final Map<String, PaperAssemblyStrategy> assemblyStrategies = new java.util.HashMap<>();

    public AssessmentService(JdbcTemplate jdbcTemplate,
                             NotificationService notificationService,
                             List<PaperAssemblyStrategy> strategies) {
        this.jdbcTemplate = jdbcTemplate;
        this.notificationService = notificationService;
        for (PaperAssemblyStrategy strategy : strategies) {
            assemblyStrategies.put(strategy.type().toUpperCase(), strategy);
        }
    }

    @Scheduled(fixedDelay = 10000, initialDelay = 8000)
    public void syncStatuses() {
        jdbcTemplate.update(
                "update assessment set status = 'RUNNING', updated_at = now() where status = 'PUBLISHED' and start_time <= now()");
        jdbcTemplate.update(
                "update assessment set status = 'CLOSED', updated_at = now() where status = 'RUNNING' and end_time < now()");
    }

    public List<AssessmentView> list(UserInfo user) {
        syncStatuses();
        long myStudentId = AuthUtils.ROLE_STUDENT.equals(user.primaryRole()) ? user.id() : -1L;
        StringBuilder sql = new StringBuilder("""
                select a.id, a.title, a.type, a.teaching_class_id, tc.name as teaching_class_name,
                       c.name as course_name, a.created_by, u.real_name as teacher_name,
                       a.status, a.start_time, a.end_time, a.duration_minutes, a.total_score,
                       a.description, a.published_at,
                       (select count(*) from assessment_question aq where aq.assessment_id = a.id) as question_count,
                       (select count(*) from submission s2 where s2.assessment_id = a.id and s2.status <> 'IN_PROGRESS') as submitted_count,
                       (select s.id from submission s where s.assessment_id = a.id and s.student_id = ?) as my_submission_id,
                       (select s.status from submission s where s.assessment_id = a.id and s.student_id = ?) as my_submission_status,
                       (select s.total_score from submission s where s.assessment_id = a.id and s.student_id = ?) as my_score
                from assessment a
                join teaching_class tc on tc.id = a.teaching_class_id
                join course c on c.id = tc.course_id
                join sys_user u on u.id = a.created_by
                """);
        List<Object> args = new ArrayList<>();
        args.add(myStudentId);
        args.add(myStudentId);
        args.add(myStudentId);
        if (AuthUtils.ROLE_STUDENT.equals(user.primaryRole())) {
            sql.append(" where a.status <> 'DRAFT' and exists (select 1 from enrollment e where e.teaching_class_id = a.teaching_class_id and e.student_id = ?) ");
            args.add(user.id());
        } else if (AuthUtils.ROLE_TEACHER.equals(user.primaryRole())) {
            sql.append(" where a.created_by = ? ");
            args.add(user.id());
        }
        sql.append(" order by a.id desc");
        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            AssessmentView base = mapView(rs);
            boolean gradedVisible = "GRADED".equals(base.status()) || "ARCHIVED".equals(base.status());
            return new AssessmentView(
                    base.id(), base.title(), base.type(), base.typeLabel(),
                    base.teachingClassId(), base.teachingClassName(), base.courseName(),
                    base.createdBy(), base.teacherName(), base.status(), base.statusLabel(),
                    base.startTime(), base.endTime(), base.durationMinutes(), base.totalScore(),
                    base.description(), base.publishedAt(), base.questionCount(), base.submittedCount(),
                    base.mySubmissionId(), base.mySubmissionStatus(),
                    gradedVisible ? base.myScore() : null, gradedVisible);
        }, args.toArray());
    }

    public AssessmentRow requireRow(long id) {
        List<AssessmentRow> rows = jdbcTemplate.query("""
                        select a.id, a.title, a.type, a.teaching_class_id, tc.name as teaching_class_name,
                               c.name as course_name, a.created_by, u.real_name as teacher_name,
                               a.status, a.start_time, a.end_time, a.duration_minutes, a.total_score,
                               a.description, a.published_at,
                               (select count(*) from assessment_question aq where aq.assessment_id = a.id) as question_count,
                               (select count(*) from submission s2 where s2.assessment_id = a.id and s2.status <> 'IN_PROGRESS') as submitted_count
                        from assessment a
                        join teaching_class tc on tc.id = a.teaching_class_id
                        join course c on c.id = tc.course_id
                        join sys_user u on u.id = a.created_by
                        where a.id = ?
                        """,
                (rs, rowNum) -> mapRow(rs), id);
        if (rows.isEmpty()) {
            throw new BusinessException("作业/考试不存在");
        }
        return rows.get(0);
    }

    public AssessmentDetailView getDetail(long id, UserInfo user) {
        syncStatuses();
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        return buildDetail(row);
    }

    @Transactional
    public AssessmentDetailView create(AssessmentSaveRequest request, UserInfo user) {
        if (!AuthUtils.isAdminRole(user.primaryRole()) && !AuthUtils.ROLE_TEACHER.equals(user.primaryRole())) {
            throw new BusinessException("只有教师或管理员可以创建作业/考试");
        }
        String type = AssessmentType.parse(request.type()).name();
        ensureTeachingClassPermission(request.teachingClassId(), user);
        validateTimes(request.startTime(), request.endTime());
        PaperAssembly assembly = assemble(request);
        int duration = request.durationMinutes() == null ? 60 : request.durationMinutes();
        if (duration <= 0) {
            throw new BusinessException("考试时长必须大于 0");
        }
        KeyHolder keyHolder = new GeneratedKeyHolder();
        String finalType = type;
        jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement ps = connection.prepareStatement("""
                    insert into assessment (title, type, teaching_class_id, created_by, status,
                                            start_time, end_time, duration_minutes, total_score, description)
                    values (?, ?, ?, ?, 'DRAFT', ?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            ps.setString(1, request.title().trim());
            ps.setString(2, finalType);
            ps.setLong(3, request.teachingClassId());
            ps.setLong(4, user.id());
            ps.setObject(5, request.startTime());
            ps.setObject(6, request.endTime());
            ps.setInt(7, duration);
            ps.setBigDecimal(8, assembly.totalScore());
            ps.setString(9, request.description());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new BusinessException("创建失败");
        }
        long id = key.longValue();
        insertQuestions(id, assembly);
        return buildDetail(requireRow(id));
    }

    @Transactional
    public AssessmentDetailView update(long id, AssessmentSaveRequest request, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        if (!AssessmentStatus.DRAFT.name().equals(row.status())) {
            throw new BusinessException("只有草稿状态的作业/考试可以编辑");
        }
        String type = AssessmentType.parse(request.type()).name();
        ensureTeachingClassPermission(request.teachingClassId(), user);
        validateTimes(request.startTime(), request.endTime());
        PaperAssembly assembly = assemble(request);
        int duration = request.durationMinutes() == null ? 60 : request.durationMinutes();
        jdbcTemplate.update("""
                        update assessment
                        set title = ?, type = ?, teaching_class_id = ?, start_time = ?, end_time = ?,
                            duration_minutes = ?, total_score = ?, description = ?, updated_at = now()
                        where id = ?
                        """,
                request.title().trim(), type, request.teachingClassId(), request.startTime(),
                request.endTime(), duration, assembly.totalScore(), request.description(), id);
        jdbcTemplate.update("delete from assessment_question where assessment_id = ?", id);
        insertQuestions(id, assembly);
        return buildDetail(requireRow(id));
    }

    @Transactional
    public void delete(long id, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        if (!AssessmentStatus.DRAFT.name().equals(row.status())) {
            throw new BusinessException("只有草稿状态的作业/考试可以删除");
        }
        jdbcTemplate.update("delete from assessment where id = ?", id);
    }

    @Transactional
    public AssessmentDetailView publish(long id, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        AssessmentStatus current = AssessmentStatus.parse(row.status());
        current.ensureCanTransitionTo(AssessmentStatus.PUBLISHED);
        if (row.questionCount() == 0) {
            throw new BusinessException("试卷还没有题目，无法发布");
        }
        jdbcTemplate.update(
                "update assessment set status = 'PUBLISHED', published_at = now(), updated_at = now() where id = ?", id);
        syncStatuses();
        AssessmentRow updated = requireRow(id);
        String label = AssessmentType.parse(updated.type()).getLabel();
        String title = "新" + label + "发布：" + updated.title();
        String content = updated.teacherName() + " 发布了" + label + "，请在 "
                + format(updated.endTime()) + " 前完成作答。";
        notificationService.sendToEnrolledStudents(updated.teachingClassId(), "ASSESSMENT_PUBLISHED", title, content);
        return buildDetail(updated);
    }

    @Transactional
    public AssessmentDetailView close(long id, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        AssessmentStatus current = AssessmentStatus.parse(row.status());
        current.ensureCanTransitionTo(AssessmentStatus.CLOSED);
        jdbcTemplate.update("update assessment set status = 'CLOSED', updated_at = now() where id = ?", id);
        return buildDetail(requireRow(id));
    }

    @Transactional
    public AssessmentDetailView publishGrades(long id, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        AssessmentStatus current = AssessmentStatus.parse(row.status());
        if (current == AssessmentStatus.GRADED || current == AssessmentStatus.ARCHIVED) {
            return buildDetail(row);
        }
        current.ensureCanTransitionTo(AssessmentStatus.GRADED);
        Long pending = jdbcTemplate.queryForObject(
                "select count(*) from submission where assessment_id = ? and status = 'SUBMITTED'", Long.class, id);
        if (pending != null && pending > 0) {
            throw new BusinessException("仍有 " + pending + " 份提交待批改，请完成批改后再发布成绩");
        }
        jdbcTemplate.update("update assessment set status = 'GRADED', updated_at = now() where id = ?", id);
        List<Map<String, Object>> students = jdbcTemplate.queryForList("""
                select s.student_id, s.total_score
                from submission s
                where s.assessment_id = ? and s.status in ('SUBMITTED', 'GRADED')
                """, id);
        for (Map<String, Object> student : students) {
            long studentId = ((Number) student.get("student_id")).longValue();
            Object score = student.get("total_score");
            notificationService.send(studentId, "GRADE_PUBLISHED", "成绩已发布：" + row.title(),
                    "你的《" + row.title() + "》成绩为 " + (score == null ? "0" : score) + " / " + row.totalScore() + "。");
        }
        return buildDetail(requireRow(id));
    }

    @Transactional
    public AssessmentDetailView archive(long id, UserInfo user) {
        AssessmentRow row = requireRow(id);
        ensureOwnerOrAdmin(row, user);
        AssessmentStatus current = AssessmentStatus.parse(row.status());
        current.ensureCanTransitionTo(AssessmentStatus.ARCHIVED);
        jdbcTemplate.update("update assessment set status = 'ARCHIVED', updated_at = now() where id = ?", id);
        return buildDetail(requireRow(id));
    }

    public void ensureOwnerOrAdmin(AssessmentRow row, UserInfo user) {
        if (AuthUtils.isAdminRole(user.primaryRole()) || row.createdBy().equals(user.id())) {
            return;
        }
        throw new BusinessException("无权操作该作业/考试");
    }

    private void ensureTeachingClassPermission(Long teachingClassId, UserInfo user) {
        List<Long> teacherIds = jdbcTemplate.queryForList(
                "select teacher_id from teaching_class where id = ?", Long.class, teachingClassId);
        if (teacherIds.isEmpty()) {
            throw new BusinessException("教学班不存在");
        }
        if (!AuthUtils.isAdminRole(user.primaryRole()) && !teacherIds.get(0).equals(user.id())) {
            throw new BusinessException("只能为自己授课的教学班创建作业/考试");
        }
    }

    private void validateTimes(OffsetDateTime startTime, OffsetDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessException("开始和结束时间不能为空");
        }
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
    }

    private PaperAssembly assemble(AssessmentSaveRequest request) {
        String assemblyType = StringUtils.hasText(request.assembly())
                ? request.assembly().trim().toUpperCase()
                : "MANUAL";
        PaperAssemblyStrategy strategy = assemblyStrategies.get(assemblyType);
        if (strategy == null) {
            throw new BusinessException("不支持的组卷方式：" + request.assembly());
        }
        PaperAssembly assembly = strategy.assemble(request);
        for (var item : assembly.questions()) {
            Long count = jdbcTemplate.queryForObject(
                    "select count(*) from question where id = ? and enabled = true", Long.class, item.questionId());
            if (count == null || count == 0) {
                throw new BusinessException("题目不存在或已停用：id=" + item.questionId());
            }
        }
        return assembly;
    }

    private void insertQuestions(long assessmentId, PaperAssembly assembly) {
        for (var item : assembly.questions()) {
            jdbcTemplate.update(
                    "insert into assessment_question (assessment_id, question_id, score, sort_order) values (?, ?, ?, ?)",
                    assessmentId, item.questionId(), item.score(), item.sortOrder());
        }
    }

    private AssessmentDetailView buildDetail(AssessmentRow row) {
        List<AssessmentQuestionView> questions = jdbcTemplate.query("""
                        select aq.question_id, aq.score, aq.sort_order, q.type, q.title, q.difficulty,
                               q.knowledge_point, q.standard_answer, q.programming_language
                        from assessment_question aq
                        join question q on q.id = aq.question_id
                        where aq.assessment_id = ?
                        order by aq.sort_order, aq.id
                        """,
                (rs, rowNum) -> {
                    QuestionType type = QuestionType.parse(rs.getString("type"));
                    return new AssessmentQuestionView(
                            rs.getLong("question_id"),
                            rs.getInt("sort_order"),
                            rs.getBigDecimal("score"),
                            type.name(),
                            type.getLabel(),
                            rs.getString("title"),
                            rs.getString("difficulty"),
                            rs.getString("knowledge_point"),
                            optionsOf(rs.getLong("question_id")),
                            rs.getString("standard_answer"),
                            rs.getString("programming_language"));
                }, row.id());
        return new AssessmentDetailView(toView(row, null, null, null), questions);
    }

    private AssessmentView toView(AssessmentRow row, Long mySubmissionId, String mySubmissionStatus, BigDecimal myScore) {
        AssessmentType type = AssessmentType.parse(row.type());
        AssessmentStatus status = AssessmentStatus.parse(row.status());
        boolean gradedVisible = status == AssessmentStatus.GRADED || status == AssessmentStatus.ARCHIVED;
        return new AssessmentView(
                row.id(), row.title(), type.name(), type.getLabel(),
                row.teachingClassId(), row.teachingClassName(), row.courseName(),
                row.createdBy(), row.teacherName(), status.name(), status.getLabel(),
                row.startTime(), row.endTime(), row.durationMinutes(), row.totalScore(),
                row.description(), row.publishedAt(), row.questionCount(), row.submittedCount(),
                mySubmissionId, mySubmissionStatus, gradedVisible ? myScore : null, gradedVisible);
    }

    private AssessmentView mapView(java.sql.ResultSet rs) throws java.sql.SQLException {
        Object myIdObj = rs.getObject("my_submission_id");
        Long mySubmissionId = myIdObj == null ? null : ((Number) myIdObj).longValue();
        String myStatus = rs.getString("my_submission_status");
        BigDecimal myScore = rs.getBigDecimal("my_score");
        AssessmentRow row = mapRow(rs);
        return toView(row, mySubmissionId, myStatus, myScore);
    }

    private AssessmentRow mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new AssessmentRow(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("type"),
                rs.getLong("teaching_class_id"),
                rs.getString("teaching_class_name"),
                rs.getString("course_name"),
                rs.getLong("created_by"),
                rs.getString("teacher_name"),
                rs.getString("status"),
                rs.getObject("start_time", OffsetDateTime.class),
                rs.getObject("end_time", OffsetDateTime.class),
                rs.getObject("duration_minutes", Integer.class),
                rs.getBigDecimal("total_score"),
                rs.getString("description"),
                rs.getObject("published_at", OffsetDateTime.class),
                rs.getLong("question_count"),
                rs.getLong("submitted_count"));
    }

    private List<QuestionOptionView> optionsOf(long questionId) {
        return jdbcTemplate.query(
                "select option_key, content from question_option where question_id = ? order by sort_order, id",
                (rs, rowNum) -> new QuestionOptionView(rs.getString("option_key"), rs.getString("content")),
                questionId);
    }

    private String format(OffsetDateTime time) {
        return time == null ? "-" : time.atZoneSameInstant(ZoneId.of("Asia/Shanghai")).format(TIME_FORMAT);
    }
}
