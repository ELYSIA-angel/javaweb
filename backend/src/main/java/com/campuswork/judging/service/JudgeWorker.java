package com.campuswork.judging.service;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.campuswork.grading.service.GradingService;
import com.campuswork.judging.adapter.JudgeAdapter;
import com.campuswork.judging.adapter.JudgeRequest;
import com.campuswork.judging.adapter.JudgeResult;

/**
 * 判题消费者（生产者-消费者模式）：轮询 judge_task 表，调用 JudgeAdapter 评测后回写答案分数。
 * 数据库任务表即队列；后续可无缝替换为消息队列。
 */
@Component
public class JudgeWorker {

    private static final Logger log = LoggerFactory.getLogger(JudgeWorker.class);
    private static final int MAX_ATTEMPTS = 3;

    private final JdbcTemplate jdbcTemplate;
    private final JudgeAdapter judgeAdapter;
    private final GradingService gradingService;

    public JudgeWorker(JdbcTemplate jdbcTemplate, JudgeAdapter judgeAdapter, GradingService gradingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.judgeAdapter = judgeAdapter;
        this.gradingService = gradingService;
    }

    @Scheduled(fixedDelay = 1000, initialDelay = 4000)
    public void poll() {
        List<TaskRow> tasks = jdbcTemplate.query("""
                select t.id, t.submission_id, t.question_id, t.code, t.language, t.attempts,
                       aq.score as max_score
                from judge_task t
                join submission s on s.id = t.submission_id
                join assessment_question aq on aq.assessment_id = s.assessment_id and aq.question_id = t.question_id
                where t.status = 'PENDING'
                order by t.id
                limit 5
                """, (rs, rowNum) -> new TaskRow(
                rs.getLong("id"),
                rs.getLong("submission_id"),
                rs.getLong("question_id"),
                rs.getString("code"),
                rs.getString("language"),
                rs.getInt("attempts"),
                rs.getBigDecimal("max_score")));
        for (TaskRow task : tasks) {
            int claimed = jdbcTemplate.update(
                    "update judge_task set status = 'RUNNING', attempts = attempts + 1 where id = ? and status = 'PENDING'",
                    task.id());
            if (claimed == 0) {
                continue;
            }
            try {
                JudgeResult result = judgeAdapter.judge(
                        new JudgeRequest(task.code(), task.language(), task.questionId()));
                BigDecimal score = result.accepted() ? task.maxScore() : BigDecimal.ZERO;
                jdbcTemplate.update("""
                        update judge_task
                        set status = 'DONE', verdict = ?, passed_cases = ?, total_cases = ?, message = ?, finished_at = now()
                        where id = ?
                        """, result.verdict(), result.passedCases(), result.totalCases(), result.message(), task.id());
                jdbcTemplate.update("""
                        insert into answer (submission_id, question_id, answer, score, correct, feedback, graded)
                        values (?, ?, ?, ?, ?, ?, true)
                        on conflict (submission_id, question_id) do update
                        set score = excluded.score, correct = excluded.correct,
                            feedback = excluded.feedback, graded = true, updated_at = now()
                        """,
                        task.submissionId(), task.questionId(), task.code(), score, result.accepted(),
                        result.verdict() + "：" + result.message());
                gradingService.recalculateAndComplete(task.submissionId());
            } catch (Exception ex) {
                log.warn("判题任务 {} 执行失败：{}", task.id(), ex.getMessage());
                if (task.attempts() + 1 >= MAX_ATTEMPTS) {
                    jdbcTemplate.update("""
                            update judge_task set status = 'FAILED', verdict = 'JUDGE_ERROR', message = ?, finished_at = now()
                            where id = ?
                            """, ex.getMessage(), task.id());
                    jdbcTemplate.update("""
                            update answer set feedback = '判题服务异常，请教师人工复核', updated_at = now()
                            where submission_id = ? and question_id = ?
                            """, task.submissionId(), task.questionId());
                } else {
                    jdbcTemplate.update("update judge_task set status = 'PENDING' where id = ?", task.id());
                }
            }
        }
    }

    private record TaskRow(
            Long id,
            Long submissionId,
            Long questionId,
            String code,
            String language,
            int attempts,
            BigDecimal maxScore) {
    }
}
