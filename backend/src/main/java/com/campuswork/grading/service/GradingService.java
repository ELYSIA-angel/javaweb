package com.campuswork.grading.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.campuswork.attempt.SubmissionStatus;
import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.grading.dto.AnswerDetailView;
import com.campuswork.grading.dto.AppealCreateRequest;
import com.campuswork.grading.dto.AppealHandleRequest;
import com.campuswork.grading.dto.AppealView;
import com.campuswork.grading.dto.GradeItemRequest;
import com.campuswork.grading.dto.GradeSubmissionRequest;
import com.campuswork.grading.dto.SubmissionDetailView;
import com.campuswork.grading.dto.SubmissionRowView;
import com.campuswork.grading.strategy.GradingStrategyRegistry;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.notification.service.NotificationService;
import com.campuswork.question.QuestionType;
import com.campuswork.question.dto.QuestionOptionView;

/**
 * 成绩与申诉：分数汇总、人工批改、成绩详情、申诉提交与处理。
 */
@Service
public class GradingService {

    private static final String APPEAL_SELECT = """
            select ga.id, ga.submission_id, s.assessment_id, a.title as assessment_title,
                   a.status as assessment_status, ga.student_id, u.real_name as student_name,
                   ga.reason, ga.status, ga.handle_comment, ga.created_at, ga.handled_at,
                   s.total_score, a.total_score as assessment_total_score
            from grade_appeal ga
            join submission s on s.id = ga.submission_id
            join assessment a on a.id = s.assessment_id
            join sys_user u on u.id = ga.student_id
            """;

    private final JdbcTemplate jdbcTemplate;
    private final GradingStrategyRegistry gradingStrategyRegistry;
    private final NotificationService notificationService;

    public GradingService(JdbcTemplate jdbcTemplate,
                          GradingStrategyRegistry gradingStrategyRegistry,
                          NotificationService notificationService) {
        this.jdbcTemplate = jdbcTemplate;
        this.gradingStrategyRegistry = gradingStrategyRegistry;
        this.notificationService = notificationService;
    }

    public GradingStrategyRegistry gradingRegistry() {
        return gradingStrategyRegistry;
    }

    /**
     * 重新汇总分数：客观题 / 编程题 / 主观题 分别汇总；所有题都已判分时把提交置为 GRADED。
     */
    @Transactional
    public void recalculateAndComplete(long submissionId) {
        Map<String, Object> sums = jdbcTemplate.queryForMap("""
                select coalesce(sum(case when q.type in ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_BLANK')
                                     then coalesce(a.score, 0) else 0 end), 0) as objective,
                       coalesce(sum(case when q.type = 'PROGRAMMING' then coalesce(a.score, 0) else 0 end), 0) as judge_score,
                       coalesce(sum(case when q.type = 'SHORT_ANSWER' then coalesce(a.score, 0) else 0 end), 0) as subjective
                from answer a
                join submission s on s.id = a.submission_id
                join question q on q.id = a.question_id
                join assessment_question aq on aq.assessment_id = s.assessment_id and aq.question_id = a.question_id
                where a.submission_id = ?
                """, submissionId);
        BigDecimal objective = toAmount(sums.get("objective"));
        BigDecimal judge = toAmount(sums.get("judge_score"));
        BigDecimal subjective = toAmount(sums.get("subjective"));
        BigDecimal total = objective.add(judge).add(subjective);

        Long pending = jdbcTemplate.queryForObject("""
                select count(*)
                from assessment_question aq
                left join answer a on a.submission_id = ? and a.question_id = aq.question_id
                where aq.assessment_id = (select assessment_id from submission where id = ?)
                  and coalesce(a.graded, false) = false
                """, Long.class, submissionId, submissionId);
        boolean allGraded = pending == null || pending == 0;

        List<String> statuses = jdbcTemplate.queryForList(
                "select status from submission where id = ?", String.class, submissionId);
        if (statuses.isEmpty()) {
            throw new BusinessException("提交记录不存在");
        }
        String currentStatus = statuses.get(0);
        String newStatus = ("SUBMITTED".equals(currentStatus) && allGraded) ? "GRADED" : currentStatus;
        jdbcTemplate.update("""
                        update submission
                        set objective_score = ?, judge_score = ?, subjective_score = ?, total_score = ?,
                            status = ?, updated_at = now()
                        where id = ?
                        """,
                objective, judge, subjective, total, newStatus, submissionId);
    }

    public SubmissionDetailView getSubmissionDetail(long submissionId, UserInfo user) {
        SubmissionInfo info = requireSubmission(submissionId);
        boolean student = AuthUtils.ROLE_STUDENT.equals(user.primaryRole());
        if (student) {
            if (!info.studentId().equals(user.id())) {
                throw new BusinessException("无权查看该提交");
            }
            if (!"GRADED".equals(info.assessmentStatus()) && !"ARCHIVED".equals(info.assessmentStatus())) {
                throw new BusinessException("成绩尚未发布");
            }
        } else if (AuthUtils.ROLE_TEACHER.equals(user.primaryRole())) {
            if (!info.assessmentCreatedBy().equals(user.id())) {
                throw new BusinessException("无权查看该提交");
            }
        } else if (!AuthUtils.isAdminRole(user.primaryRole())) {
            throw new BusinessException("无权查看该提交");
        }

        List<AnswerDetailView> answers = jdbcTemplate.query("""
                        select aq.question_id, aq.score as max_score, aq.sort_order, q.type, q.title,
                               q.standard_answer, a.answer, a.score, a.correct,
                               coalesce(a.graded, false) as graded, a.feedback
                        from assessment_question aq
                        join question q on q.id = aq.question_id
                        left join answer a on a.submission_id = ? and a.question_id = aq.question_id
                        where aq.assessment_id = ?
                        order by aq.sort_order, aq.id
                        """,
                (rs, rowNum) -> {
                    QuestionType type = QuestionType.parse(rs.getString("type"));
                    Object correctObj = rs.getObject("correct");
                    Boolean correct = correctObj == null ? null : rs.getBoolean("correct");
                    long questionId = rs.getLong("question_id");
                    return new AnswerDetailView(
                            questionId,
                            rs.getInt("sort_order"),
                            type.name(),
                            type.getLabel(),
                            rs.getString("title"),
                            optionsOf(questionId),
                            rs.getString("standard_answer"),
                            rs.getBigDecimal("max_score"),
                            rs.getString("answer"),
                            rs.getBigDecimal("score"),
                            correct,
                            rs.getBoolean("graded"),
                            rs.getString("feedback"));
                }, submissionId, info.assessmentId());

        SubmissionStatus status = SubmissionStatus.valueOf(info.status());
        return new SubmissionDetailView(
                info.id(), info.assessmentId(), info.assessmentTitle(), info.assessmentStatus(),
                info.assessmentType(), info.studentId(), info.studentName(), info.studentNo(),
                info.className(), info.status(), status.getLabel(), info.startedAt(), info.submittedAt(),
                info.objectiveScore(), info.judgeScore(), info.subjectiveScore(), info.totalScore(),
                info.assessmentTotalScore(), answers);
    }

    public List<SubmissionRowView> listSubmissions(long assessmentId, UserInfo user) {
        List<Long> owners = jdbcTemplate.queryForList(
                "select created_by from assessment where id = ?", Long.class, assessmentId);
        if (owners.isEmpty()) {
            throw new BusinessException("作业/考试不存在");
        }
        if (!AuthUtils.isAdminRole(user.primaryRole())
                && !(AuthUtils.ROLE_TEACHER.equals(user.primaryRole()) && owners.get(0).equals(user.id()))) {
            throw new BusinessException("无权查看该试卷的提交");
        }
        return jdbcTemplate.query("""
                        select s.id, s.student_id, u.real_name as student_name, u.student_no,
                               cg.name as class_name, s.status, s.submitted_at, s.total_score,
                               exists(select 1 from grade_appeal ga
                                      where ga.submission_id = s.id and ga.status = 'PENDING') as has_pending_appeal
                        from submission s
                        join sys_user u on u.id = s.student_id
                        left join class_group cg on cg.id = u.class_id
                        where s.assessment_id = ?
                        order by s.id
                        """,
                (rs, rowNum) -> {
                    String statusCode = rs.getString("status");
                    String statusLabel = SubmissionStatus.valueOf(statusCode).getLabel();
                    return new SubmissionRowView(
                            rs.getLong("id"),
                            rs.getLong("student_id"),
                            rs.getString("student_name"),
                            rs.getString("student_no"),
                            rs.getString("class_name"),
                            statusCode,
                            statusLabel,
                            rs.getObject("submitted_at", OffsetDateTime.class),
                            rs.getBigDecimal("total_score"),
                            rs.getBoolean("has_pending_appeal"));
                }, assessmentId);
    }

    @Transactional
    public SubmissionDetailView manualGrade(long submissionId, GradeSubmissionRequest request, UserInfo teacher) {
        SubmissionInfo info = requireSubmission(submissionId);
        ensureTeacherGradingPermission(info, teacher);
        if ("ARCHIVED".equals(info.assessmentStatus())) {
            throw new BusinessException("已归档的试卷不能再批改");
        }
        applyAdjustments(info.assessmentId(), submissionId, request.items());
        if ("CLOSED".equals(info.assessmentStatus())) {
            jdbcTemplate.update("update assessment set status = 'GRADING', updated_at = now() where id = ?",
                    info.assessmentId());
        }
        recalculateAndComplete(submissionId);
        return getSubmissionDetail(submissionId, teacher);
    }

    @Transactional
    public AppealView createAppeal(long submissionId, AppealCreateRequest request, UserInfo student) {
        SubmissionInfo info = requireSubmission(submissionId);
        if (!AuthUtils.ROLE_STUDENT.equals(student.primaryRole()) || !info.studentId().equals(student.id())) {
            throw new BusinessException("只能为自己的成绩提交申诉");
        }
        if (!"GRADED".equals(info.assessmentStatus()) && !"ARCHIVED".equals(info.assessmentStatus())) {
            throw new BusinessException("成绩发布后才能申诉");
        }
        Long pending = jdbcTemplate.queryForObject(
                "select count(*) from grade_appeal where submission_id = ? and status = 'PENDING'",
                Long.class, submissionId);
        if (pending != null && pending > 0) {
            throw new BusinessException("该成绩已有待处理的申诉");
        }
        jdbcTemplate.update(
                "insert into grade_appeal (submission_id, student_id, reason) values (?, ?, ?)",
                submissionId, student.id(), request.reason().trim());
        Long id = jdbcTemplate.queryForObject(
                "select max(id) from grade_appeal where submission_id = ?", Long.class, submissionId);
        return getAppeal(id == null ? 0L : id);
    }

    public List<AppealView> listAppeals(UserInfo user) {
        StringBuilder sql = new StringBuilder(APPEAL_SELECT);
        List<Object> args = new ArrayList<>();
        if (AuthUtils.ROLE_STUDENT.equals(user.primaryRole())) {
            sql.append(" where ga.student_id = ? ");
            args.add(user.id());
        } else if (AuthUtils.ROLE_TEACHER.equals(user.primaryRole())) {
            sql.append(" where a.created_by = ? ");
            args.add(user.id());
        }
        sql.append(" order by ga.id desc");
        return jdbcTemplate.query(sql.toString(),
                (rs, rowNum) -> mapAppeal(rs), args.toArray());
    }

    @Transactional
    public AppealView handleAppeal(long appealId, AppealHandleRequest request, UserInfo handler) {
        AppealView appeal = getAppeal(appealId);
        if (AuthUtils.ROLE_TEACHER.equals(handler.primaryRole())) {
            List<Long> owners = jdbcTemplate.queryForList(
                    "select created_by from assessment where id = ?", Long.class, appeal.assessmentId());
            if (owners.isEmpty() || !owners.get(0).equals(handler.id())) {
                throw new BusinessException("无权处理该申诉");
            }
        } else if (!AuthUtils.isAdminRole(handler.primaryRole())) {
            throw new BusinessException("无权处理该申诉");
        }
        if (!"PENDING".equals(appeal.status())) {
            throw new BusinessException("该申诉已处理");
        }
        boolean accept = Boolean.TRUE.equals(request.accept());
        boolean adjusted = false;
        if (accept && request.adjustments() != null && !request.adjustments().isEmpty()) {
            applyAdjustments(appeal.assessmentId(), appeal.submissionId(), request.adjustments());
            recalculateAndComplete(appeal.submissionId());
            adjusted = true;
        }
        String status = accept ? "ACCEPTED" : "REJECTED";
        jdbcTemplate.update(
                "update grade_appeal set status = ?, handle_comment = ?, handled_by = ?, handled_at = now() where id = ?",
                status, request.comment(), handler.id(), appealId);
        StringBuilder content = new StringBuilder();
        content.append("你关于《").append(appeal.assessmentTitle()).append("》的申诉已")
                .append(accept ? "通过" : "被驳回").append("。");
        if (StringUtils.hasText(request.comment())) {
            content.append(" 处理意见：").append(request.comment().trim());
        }
        if (adjusted) {
            content.append(" 成绩已重新核算。");
        }
        notificationService.send(appeal.studentId(), "APPEAL_RESULT",
                "申诉处理结果：" + appeal.assessmentTitle(), content.toString());
        return getAppeal(appealId);
    }

    public AppealView getAppeal(long appealId) {
        List<AppealView> rows = jdbcTemplate.query(APPEAL_SELECT + " where ga.id = ?",
                (rs, rowNum) -> mapAppeal(rs), appealId);
        if (rows.isEmpty()) {
            throw new BusinessException("申诉记录不存在");
        }
        return rows.get(0);
    }

    private void ensureTeacherGradingPermission(SubmissionInfo info, UserInfo teacher) {
        if (AuthUtils.isAdminRole(teacher.primaryRole())) {
            return;
        }
        if (AuthUtils.ROLE_TEACHER.equals(teacher.primaryRole())
                && info.assessmentCreatedBy().equals(teacher.id())) {
            return;
        }
        throw new BusinessException("无权批改该提交");
    }

    private void applyAdjustments(long assessmentId, long submissionId, List<GradeItemRequest> items) {
        for (GradeItemRequest item : items) {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                    select q.type, aq.score as max_score
                    from assessment_question aq join question q on q.id = aq.question_id
                    where aq.assessment_id = ? and aq.question_id = ?
                    """, assessmentId, item.questionId());
            if (rows.isEmpty()) {
                throw new BusinessException("题目不在该试卷中");
            }
            Map<String, Object> row = rows.get(0);
            QuestionType type = QuestionType.parse(String.valueOf(row.get("type")));
            if (type.isObjective()) {
                throw new BusinessException("客观题由系统自动判分，无需人工改分");
            }
            BigDecimal maxScore = toAmount(row.get("max_score"));
            if (item.score() == null || item.score().compareTo(BigDecimal.ZERO) < 0
                    || item.score().compareTo(maxScore) > 0) {
                throw new BusinessException("分数必须在 0 到 " + maxScore + " 之间");
            }
            jdbcTemplate.update("""
                            insert into answer (submission_id, question_id, answer, score, feedback, graded, correct, updated_at)
                            values (?, ?, null, ?, ?, true, null, now())
                            on conflict (submission_id, question_id) do update
                            set score = excluded.score, feedback = excluded.feedback, graded = true,
                                correct = null, updated_at = now()
                            """,
                    submissionId, item.questionId(), item.score(), item.feedback());
        }
    }

    private SubmissionInfo requireSubmission(long submissionId) {
        List<SubmissionInfo> rows = jdbcTemplate.query("""
                        select s.id, s.assessment_id, s.student_id, s.status, s.started_at, s.submitted_at,
                               s.objective_score, s.judge_score, s.subjective_score, s.total_score,
                               a.created_by as assessment_created_by, a.title as assessment_title, a.status as assessment_status,
                               a.type as assessment_type, a.total_score as assessment_total_score,
                               u.real_name as student_name, u.student_no, cg.name as class_name
                        from submission s
                        join assessment a on a.id = s.assessment_id
                        join sys_user u on u.id = s.student_id
                        left join class_group cg on cg.id = u.class_id
                        where s.id = ?
                        """,
                (rs, rowNum) -> new SubmissionInfo(
                        rs.getLong("id"),
                        rs.getLong("assessment_id"),
                        rs.getLong("student_id"),
                        rs.getString("status"),
                        rs.getObject("started_at", OffsetDateTime.class),
                        rs.getObject("submitted_at", OffsetDateTime.class),
                        rs.getBigDecimal("objective_score"),
                        rs.getBigDecimal("judge_score"),
                        rs.getBigDecimal("subjective_score"),
                        rs.getBigDecimal("total_score"),
                        rs.getLong("assessment_created_by"),
                        rs.getString("assessment_title"),
                        rs.getString("assessment_status"),
                        rs.getString("assessment_type"),
                        rs.getBigDecimal("assessment_total_score"),
                        rs.getString("student_name"),
                        rs.getString("student_no"),
                        rs.getString("class_name")),
                submissionId);
        if (rows.isEmpty()) {
            throw new BusinessException("提交记录不存在");
        }
        return rows.get(0);
    }

    private AppealView mapAppeal(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new AppealView(
                rs.getLong("id"),
                rs.getLong("submission_id"),
                rs.getLong("assessment_id"),
                rs.getString("assessment_title"),
                rs.getString("assessment_status"),
                rs.getLong("student_id"),
                rs.getString("student_name"),
                rs.getString("reason"),
                rs.getString("status"),
                rs.getString("handle_comment"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("handled_at", OffsetDateTime.class),
                rs.getBigDecimal("total_score"),
                rs.getBigDecimal("assessment_total_score"));
    }

    private List<QuestionOptionView> optionsOf(long questionId) {
        return jdbcTemplate.query(
                "select option_key, content from question_option where question_id = ? order by sort_order, id",
                (rs, rowNum) -> new QuestionOptionView(rs.getString("option_key"), rs.getString("content")),
                questionId);
    }

    private BigDecimal toAmount(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    private record SubmissionInfo(
            Long id,
            Long assessmentId,
            Long studentId,
            String status,
            OffsetDateTime startedAt,
            OffsetDateTime submittedAt,
            BigDecimal objectiveScore,
            BigDecimal judgeScore,
            BigDecimal subjectiveScore,
            BigDecimal totalScore,
            Long assessmentCreatedBy,
            String assessmentTitle,
            String assessmentStatus,
            String assessmentType,
            BigDecimal assessmentTotalScore,
            String studentName,
            String studentNo,
            String className) {
    }
}
