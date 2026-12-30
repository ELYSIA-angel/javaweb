package com.campuswork.attempt.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campuswork.assessment.AssessmentRow;
import com.campuswork.assessment.service.AssessmentService;
import com.campuswork.attempt.SubmissionStatus;
import com.campuswork.attempt.dto.AutosaveRequest;
import com.campuswork.attempt.dto.AutosaveResult;
import com.campuswork.attempt.dto.PaperQuestion;
import com.campuswork.attempt.dto.PaperView;
import com.campuswork.attempt.dto.SubmitRequest;
import com.campuswork.attempt.dto.SubmitResult;
import com.campuswork.common.exception.BusinessException;
import com.campuswork.common.security.AuthUtils;
import com.campuswork.grading.service.GradingService;
import com.campuswork.identity.dto.UserInfo;
import com.campuswork.question.QuestionType;
import com.campuswork.question.dto.QuestionOptionView;

/**
 * 学生作答：进入试卷、自动保存（乐观锁）、交卷（幂等 + 自动判分 + 入判题队列）、超时自动交卷。
 */
@Service
public class AttemptService {

    private static final int SUBMIT_GRACE_SECONDS = 30;

    private final JdbcTemplate jdbcTemplate;
    private final AssessmentService assessmentService;
    private final GradingService gradingService;

    public AttemptService(JdbcTemplate jdbcTemplate,
                          AssessmentService assessmentService,
                          GradingService gradingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.assessmentService = assessmentService;
        this.gradingService = gradingService;
    }

    @Transactional
    public PaperView getPaper(long assessmentId, UserInfo user) {
        if (!AuthUtils.ROLE_STUDENT.equals(user.primaryRole())) {
            throw new BusinessException("只有学生可以进入作答");
        }
        assessmentService.syncStatuses();
        AssessmentRow assessment = assessmentService.requireRow(assessmentId);
        Long enrolled = jdbcTemplate.queryForObject(
                "select count(*) from enrollment where teaching_class_id = ? and student_id = ?",
                Long.class, assessment.teachingClassId(), user.id());
        if (enrolled == null || enrolled == 0) {
            throw new BusinessException("你未选修该教学班，无权作答");
        }
        if ("DRAFT".equals(assessment.status())) {
            throw new BusinessException("试卷尚未发布");
        }
        if ("PUBLISHED".equals(assessment.status())) {
            throw new BusinessException("尚未到作答开始时间");
        }
        if (!"RUNNING".equals(assessment.status()) && !"CLOSED".equals(assessment.status())
                && !"GRADING".equals(assessment.status()) && !"GRADED".equals(assessment.status())
                && !"ARCHIVED".equals(assessment.status())) {
            throw new BusinessException("当前状态无法作答");
        }

        if ("RUNNING".equals(assessment.status())) {
            jdbcTemplate.update(
                    "insert into submission (assessment_id, student_id) values (?, ?) on conflict (assessment_id, student_id) do nothing",
                    assessmentId, user.id());
        }
        List<SubmissionRow> subs = jdbcTemplate.query(
                "select id, assessment_id, student_id, status, version from submission where assessment_id = ? and student_id = ?",
                (rs, rowNum) -> mapSubmission(rs), assessmentId, user.id());
        if (subs.isEmpty()) {
            throw new BusinessException("考试已结束，未找到作答记录");
        }
        SubmissionRow submission = subs.get(0);
        boolean readOnly = !"IN_PROGRESS".equals(submission.status()) || !"RUNNING".equals(assessment.status());

        List<PaperQuestion> questions = jdbcTemplate.query("""
                        select aq.question_id, aq.sort_order, aq.score, q.type, q.title,
                               q.programming_language, a.answer as saved_answer
                        from assessment_question aq
                        join question q on q.id = aq.question_id
                        left join answer a on a.submission_id = ? and a.question_id = aq.question_id
                        where aq.assessment_id = ?
                        order by aq.sort_order, aq.id
                        """,
                (rs, rowNum) -> {
                    QuestionType type = QuestionType.parse(rs.getString("type"));
                    long questionId = rs.getLong("question_id");
                    return new PaperQuestion(
                            questionId,
                            rs.getInt("sort_order"),
                            rs.getBigDecimal("score"),
                            type.name(),
                            type.getLabel(),
                            rs.getString("title"),
                            type.isChoice() ? optionsOf(questionId) : List.of(),
                            rs.getString("programming_language"),
                            rs.getString("saved_answer"));
                }, submission.id(), assessmentId);

        return new PaperView(
                assessmentId,
                assessment.title(),
                assessment.type(),
                typeLabel(assessment.type()),
                assessment.description(),
                assessment.totalScore(),
                assessment.durationMinutes(),
                assessment.startTime(),
                assessment.endTime(),
                OffsetDateTime.now(),
                submission.id(),
                submission.status(),
                submission.version(),
                readOnly,
                questions);
    }

    @Transactional
    public AutosaveResult autosave(long submissionId, AutosaveRequest request, UserInfo user) {
        SubmissionRow submission = requireSubmission(submissionId);
        if (!submission.studentId().equals(user.id())) {
            throw new BusinessException("无权操作该作答记录");
        }
        if (!"IN_PROGRESS".equals(submission.status())) {
            throw new BusinessException("已交卷，无法继续保存");
        }
        AssessmentRow assessment = assessmentService.requireRow(submission.assessmentId());
        if (!"RUNNING".equals(assessment.status()) || OffsetDateTime.now().isAfter(assessment.endTime())) {
            throw new BusinessException("当前不在作答时间内，无法保存");
        }
        Long inPaper = jdbcTemplate.queryForObject(
                "select count(*) from assessment_question where assessment_id = ? and question_id = ?",
                Long.class, assessment.id(), request.questionId());
        if (inPaper == null || inPaper == 0) {
            throw new BusinessException("题目不在本试卷中");
        }

        // 乐观锁：版本号必须匹配，避免多窗口静默覆盖
        int updated = jdbcTemplate.update("""
                        update submission set version = version + 1, updated_at = now()
                        where id = ? and version = ? and status = 'IN_PROGRESS'
                        """,
                submissionId, request.expectedVersion());
        if (updated == 0) {
            throw new BusinessException("答案已在其他窗口更新，请刷新后重试");
        }
        jdbcTemplate.update("""
                        insert into answer (submission_id, question_id, answer)
                        values (?, ?, ?)
                        on conflict (submission_id, question_id) do update
                        set answer = excluded.answer, updated_at = now()
                        """,
                submissionId, request.questionId(), request.answer());
        return new AutosaveResult(request.expectedVersion() + 1, OffsetDateTime.now());
    }

    @Transactional
    public SubmitResult submit(long submissionId, SubmitRequest request, UserInfo user) {
        SubmissionRow submission = requireSubmissionForUpdate(submissionId);
        if (!submission.studentId().equals(user.id())) {
            throw new BusinessException("无权操作该作答记录");
        }
        return doSubmit(submission, request.requestId(), false);
    }

    /**
     * 超时 / 教师提前结束 / 交卷后仍有未提交的作答 → 自动收卷。
     */
    @Scheduled(fixedDelay = 15000, initialDelay = 10000)
    @Transactional
    public void autoSubmitExpired() {
        List<Long> ids = jdbcTemplate.queryForList("""
                select s.id
                from submission s
                join assessment a on a.id = s.assessment_id
                where s.status = 'IN_PROGRESS'
                  and (a.status in ('CLOSED', 'GRADING', 'GRADED', 'ARCHIVED') or a.end_time < now())
                """, Long.class);
        for (Long id : ids) {
            try {
                SubmissionRow submission = requireSubmissionForUpdate(id);
                if ("IN_PROGRESS".equals(submission.status())) {
                    doSubmit(submission, "auto-" + id, true);
                }
            } catch (Exception ex) {
                // 单个自动交卷失败不影响其他学生
                org.slf4j.LoggerFactory.getLogger(AttemptService.class)
                        .warn("自动交卷失败 submissionId={}: {}", id, ex.getMessage());
            }
        }
    }

    private SubmitResult doSubmit(SubmissionRow submission, String requestId, boolean auto) {
        if (!"IN_PROGRESS".equals(submission.status())) {
            return buildResult(submission.id(), submission.status(), true);
        }
        AssessmentRow assessment = assessmentService.requireRow(submission.assessmentId());
        OffsetDateTime now = OffsetDateTime.now();
        if (!auto) {
            if ("PUBLISHED".equals(assessment.status())) {
                throw new BusinessException("考试尚未开始，无法交卷");
            }
            boolean withinGrace = !now.isAfter(assessment.endTime().plusSeconds(SUBMIT_GRACE_SECONDS));
            if (!"RUNNING".equals(assessment.status()) && !withinGrace) {
                throw new BusinessException("考试已结束，无法交卷");
            }
        }

        List<QuestionRow> questions = jdbcTemplate.query("""
                        select aq.question_id, aq.score, q.type, q.standard_answer
                        from assessment_question aq
                        join question q on q.id = aq.question_id
                        where aq.assessment_id = ?
                        order by aq.sort_order, aq.id
                        """,
                (rs, rowNum) -> new QuestionRow(
                        rs.getLong("question_id"),
                        rs.getBigDecimal("score"),
                        QuestionType.parse(rs.getString("type")),
                        rs.getString("standard_answer")),
                assessment.id());

        Map<Long, String> answers = new HashMap<>();
        jdbcTemplate.query("select question_id, answer from answer where submission_id = ?",
                rs -> {
                    answers.put(rs.getLong("question_id"), rs.getString("answer"));
                }, submission.id());

        for (QuestionRow question : questions) {
            String answerText = answers.get(question.questionId());
            if (question.type().isObjective()) {
                var result = gradingService.gradingRegistry().grade(
                        question.type().name(), question.standardAnswer(), answerText, question.maxScore());
                upsertGradedAnswer(submission.id(), question.questionId(), answerText, result.score(),
                        result.correct(), result.feedback(), true);
            } else if (question.type() == QuestionType.SHORT_ANSWER) {
                boolean blank = answerText == null || answerText.isBlank();
                upsertGradedAnswer(submission.id(), question.questionId(), answerText,
                        blank ? BigDecimal.ZERO : null, null,
                        blank ? "未作答" : "待教师批改", blank);
            } else if (question.type() == QuestionType.PROGRAMMING) {
                boolean blank = answerText == null || answerText.isBlank();
                if (blank) {
                    upsertGradedAnswer(submission.id(), question.questionId(), null,
                            BigDecimal.ZERO, false, "未作答", true);
                } else {
                    jdbcTemplate.update("""
                                    insert into answer (submission_id, question_id, answer, graded, feedback, updated_at)
                                    values (?, ?, ?, false, '等待判题', now())
                                    on conflict (submission_id, question_id) do update
                                    set answer = excluded.answer, graded = false,
                                        score = null, correct = null, feedback = '等待判题', updated_at = now()
                                    """,
                            submission.id(), question.questionId(), answerText);
                    jdbcTemplate.update("""
                                    insert into judge_task (submission_id, question_id, code, language)
                                    values (?, ?, ?, 'java')
                                    on conflict (submission_id, question_id) do nothing
                                    """,
                            submission.id(), question.questionId(), answerText);
                }
            }
        }

        jdbcTemplate.update("""
                        update submission
                        set status = 'SUBMITTED', submit_request_id = ?, submitted_at = now(),
                            version = version + 1, updated_at = now()
                        where id = ? and status = 'IN_PROGRESS'
                        """,
                requestId, submission.id());
        gradingService.recalculateAndComplete(submission.id());
        return buildResult(submission.id(), "SUBMITTED", false);
    }

    private void upsertGradedAnswer(long submissionId, long questionId, String answer, BigDecimal score,
                                    Boolean correct, String feedback, boolean graded) {
        jdbcTemplate.update("""
                        insert into answer (submission_id, question_id, answer, score, correct, feedback, graded, updated_at)
                        values (?, ?, ?, ?, ?, ?, ?, now())
                        on conflict (submission_id, question_id) do update
                        set answer = coalesce(excluded.answer, answer.answer), score = excluded.score,
                            correct = excluded.correct, feedback = excluded.feedback,
                            graded = excluded.graded, updated_at = now()
                        """,
                submissionId, questionId, answer, score, correct, feedback, graded);
    }

    private SubmitResult buildResult(long submissionId, String fallbackStatus, boolean alreadySubmitted) {
        SubmissionRow submission = requireSubmission(submissionId);
        Long pending = jdbcTemplate.queryForObject("""
                select count(*)
                from assessment_question aq
                left join answer a on a.submission_id = ? and a.question_id = aq.question_id
                where aq.assessment_id = ? and coalesce(a.graded, false) = false
                """, Long.class, submissionId, submission.assessmentId());
        return new SubmitResult(
                submission.id(),
                submission.status(),
                SubmissionStatus.valueOf(submission.status()).getLabel(),
                submission.objectiveScore(),
                submission.judgeScore(),
                submission.subjectiveScore(),
                submission.totalScore(),
                pending == null ? 0 : pending.intValue(),
                alreadySubmitted);
    }

    private SubmissionRow requireSubmission(long submissionId) {
        List<SubmissionRow> rows = jdbcTemplate.query("""
                        select s.id, s.assessment_id, s.student_id, s.status, s.started_at, s.submitted_at, s.version,
                               s.objective_score, s.judge_score, s.subjective_score, s.total_score
                        from submission s where s.id = ?
                        """,
                (rs, rowNum) -> mapFullSubmission(rs), submissionId);
        if (rows.isEmpty()) {
            throw new BusinessException("作答记录不存在");
        }
        return rows.get(0);
    }

    private SubmissionRow requireSubmissionForUpdate(long submissionId) {
        List<SubmissionRow> rows = jdbcTemplate.query("""
                        select s.id, s.assessment_id, s.student_id, s.status, s.started_at, s.submitted_at, s.version,
                               s.objective_score, s.judge_score, s.subjective_score, s.total_score
                        from submission s where s.id = ? for update
                        """,
                (rs, rowNum) -> mapFullSubmission(rs), submissionId);
        if (rows.isEmpty()) {
            throw new BusinessException("作答记录不存在");
        }
        return rows.get(0);
    }

    private SubmissionRow mapSubmission(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new SubmissionRow(rs.getLong("id"), rs.getLong("assessment_id"), rs.getLong("student_id"),
                rs.getString("status"), null, null, rs.getInt("version"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    private SubmissionRow mapFullSubmission(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new SubmissionRow(
                rs.getLong("id"),
                rs.getLong("assessment_id"),
                rs.getLong("student_id"),
                rs.getString("status"),
                rs.getObject("started_at", OffsetDateTime.class),
                rs.getObject("submitted_at", OffsetDateTime.class),
                rs.getInt("version"),
                rs.getBigDecimal("objective_score"),
                rs.getBigDecimal("judge_score"),
                rs.getBigDecimal("subjective_score"),
                rs.getBigDecimal("total_score"));
    }

    private List<QuestionOptionView> optionsOf(long questionId) {
        return jdbcTemplate.query(
                "select option_key, content from question_option where question_id = ? order by sort_order, id",
                (rs, rowNum) -> new QuestionOptionView(rs.getString("option_key"), rs.getString("content")),
                questionId);
    }

    private String typeLabel(String typeCode) {
        return switch (typeCode) {
            case "HOMEWORK" -> "作业";
            case "EXAM" -> "考试";
            default -> typeCode;
        };
    }

    private record QuestionRow(Long questionId, BigDecimal maxScore, QuestionType type, String standardAnswer) {
    }

    private record SubmissionRow(
            Long id,
            Long assessmentId,
            Long studentId,
            String status,
            OffsetDateTime startedAt,
            OffsetDateTime submittedAt,
            int version,
            BigDecimal objectiveScore,
            BigDecimal judgeScore,
            BigDecimal subjectiveScore,
            BigDecimal totalScore) {
    }
}
