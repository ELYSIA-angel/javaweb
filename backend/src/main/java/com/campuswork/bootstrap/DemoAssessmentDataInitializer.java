package com.campuswork.bootstrap;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.time.OffsetDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

/**
 * 题库为空时写入演示题目、演示试卷（进行中的考试 / 草稿作业 / 已出分测验）。
 * 只在首次初始化业务数据时执行，不覆盖已有数据。
 */
@Component
@Order(2)
public class DemoAssessmentDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAssessmentDataInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public DemoAssessmentDataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long questionCount = jdbcTemplate.queryForObject("select count(*) from question", Long.class);
        if (questionCount != null && questionCount > 0) {
            return;
        }
        Long teacherId = userId("teacher1");
        Long teachingClassId = teachingClassId("数据结构 A 班");
        Long student1 = userId("student1");
        Long student2 = userId("student2");
        if (teacherId == null || teachingClassId == null) {
            return;
        }

        long qSingle1 = insertSingle("栈这种数据结构的特点是？", "B",
                List.of("先进先出", "先进后出", "可以随机访问任意元素", "只能在中间插入元素"),
                "EASY", "数据结构", 5);
        long qSingle2 = insertSingle("在长度为 n 的顺序表中，按索引访问第 i 个元素的时间复杂度是？", "A",
                List.of("O(1)", "O(log n)", "O(n)", "O(n^2)"),
                "EASY", "数据结构", 5);
        long qSingle3 = insertSingle("HTTP 协议默认使用的端口号是？", "C",
                List.of("21", "22", "80", "443"),
                "EASY", "计算机网络", 5);
        long qSingle4 = insertSingle("数据库事务的 ACID 特性中，I 表示？", "C",
                List.of("原子性", "一致性", "隔离性", "持久性"),
                "MEDIUM", "数据库", 5);
        long qMulti1 = insertMultiple("下列属于进程基本状态的有？", "A,B,C",
                List.of("就绪", "运行", "阻塞", "编译"),
                "MEDIUM", "操作系统", 5);
        long qMulti2 = insertMultiple("以下属于线性数据结构的有？", "A,B,C",
                List.of("数组", "链表", "栈", "二叉树"),
                "MEDIUM", "数据结构", 5);
        long qTrue1 = insertNonChoice("TRUE_FALSE", "TCP 是一种面向连接的、可靠的传输层协议。", "true",
                "EASY", "计算机网络", 5, null);
        long qTrue2 = insertNonChoice("TRUE_FALSE", "数据库索引越多，写入性能一定越好。", "false",
                "EASY", "数据库", 5, null);
        long qFill1 = insertNonChoice("FILL_BLANK", "SQL 中用于去除查询结果中重复行的关键字是 ____。", "DISTINCT",
                "EASY", "数据库", 5, null);
        long qFill2 = insertNonChoice("FILL_BLANK", "二叉树遍历中，先访问根节点再访问左右子树的遍历方式称为 ____ 遍历。",
                "先序|前序|先根", "MEDIUM", "数据结构", 5, null);
        long qShort1 = insertNonChoice("SHORT_ANSWER", "简述进程与线程的主要区别。",
                "进程是资源分配的基本单位，线程是 CPU 调度的基本单位；同一进程内的线程共享地址空间与资源，进程之间相互独立；进程切换开销大于线程。",
                "MEDIUM", "操作系统", 10, null);
        long qProgramming = insertNonChoice("PROGRAMMING", "编写一个 Java 程序，在控制台输出 Hello World。",
                "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }",
                "EASY", "Java程序设计", 10, "java");

        OffsetDateTime now = OffsetDateTime.now();

        // 1) 进行中的演示考试（发布后由状态机自动进入 RUNNING）
        long examId = insertAssessment(teacherId, teachingClassId, "计算机基础综合测验（演示）", "EXAM",
                now.minusMinutes(30), now.plusDays(7), 90, new BigDecimal("40"),
                "涵盖数据结构、操作系统、计算机网络、数据库与编程题，用于演示作答、判分、批改与复核全流程。",
                "PUBLISHED", now);
        insertAssessmentQuestion(examId, qSingle1, 5, 0);
        insertAssessmentQuestion(examId, qMulti1, 5, 1);
        insertAssessmentQuestion(examId, qTrue1, 5, 2);
        insertAssessmentQuestion(examId, qFill1, 5, 3);
        insertAssessmentQuestion(examId, qShort1, 10, 4);
        insertAssessmentQuestion(examId, qProgramming, 10, 5);

        // 2) 草稿作业（用于演示编辑与发布）
        long draftId = insertAssessment(teacherId, teachingClassId, "第一章课后作业（草稿）", "HOMEWORK",
                now.plusDays(1), now.plusDays(8), 60, new BigDecimal("10"), "演示草稿状态，可编辑后发布。",
                "DRAFT", null);
        insertAssessmentQuestion(draftId, qSingle2, 5, 0);
        insertAssessmentQuestion(draftId, qTrue2, 5, 1);

        // 3) 已出分的随堂测验（用于演示成绩查看与申诉）
        long gradedId = insertAssessment(teacherId, teachingClassId, "计算机网络随堂测验（已出分）", "EXAM",
                now.minusDays(5), now.minusDays(5).plusHours(1), 30, new BigDecimal("10"),
                "演示已发布成绩的试卷，可查看答卷、申请复核。", "GRADED", now.minusDays(5));
        insertAssessmentQuestion(gradedId, qSingle3, 5, 0);
        insertAssessmentQuestion(gradedId, qSingle4, 5, 1);
        if (student1 != null) {
            long sub1 = insertSubmission(gradedId, student1, "GRADED", now.minusDays(5).plusMinutes(25),
                    new BigDecimal("5"), "demo-sub-1");
            insertAnswer(sub1, qSingle3, "C", new BigDecimal("5"), true, true, "回答正确");
            insertAnswer(sub1, qSingle4, "A", BigDecimal.ZERO, false, true, "回答错误");
            sendNotification(student1, "GRADE_PUBLISHED", "成绩已发布：计算机网络随堂测验（已出分）",
                    "你的《计算机网络随堂测验（已出分）》成绩为 5 / 10。");
        }
        if (student2 != null) {
            long sub2 = insertSubmission(gradedId, student2, "GRADED", now.minusDays(5).plusMinutes(30),
                    new BigDecimal("10"), "demo-sub-2");
            insertAnswer(sub2, qSingle3, "C", new BigDecimal("5"), true, true, "回答正确");
            insertAnswer(sub2, qSingle4, "C", new BigDecimal("5"), true, true, "回答正确");
            sendNotification(student2, "GRADE_PUBLISHED", "成绩已发布：计算机网络随堂测验（已出分）",
                    "你的《计算机网络随堂测验（已出分）》成绩为 10 / 10。");
        }

        log.info("演示业务数据初始化完成：12 道题、1 场进行中考试、1 份草稿作业、1 份已出分测验（试卷 {}、{}、{}）",
                examId, draftId, gradedId);
    }

    private Long userId(String username) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select id from sys_user where username = ?", Long.class, username);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private Long teachingClassId(String name) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select id from teaching_class where name = ?", Long.class, name);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private long insertSingle(String title, String answer, List<String> optionTexts,
                              String difficulty, String knowledgePoint, double score) {
        long id = insertQuestionRow("SINGLE_CHOICE", title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, null);
        insertOptions(id, optionTexts);
        return id;
    }

    private long insertMultiple(String title, String answer, List<String> optionTexts,
                                String difficulty, String knowledgePoint, double score) {
        long id = insertQuestionRow("MULTIPLE_CHOICE", title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, null);
        insertOptions(id, optionTexts);
        return id;
    }

    private long insertNonChoice(String type, String title, String answer, String difficulty,
                                 String knowledgePoint, double score, String language) {
        return insertQuestionRow(type, title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, language);
    }

    private long insertQuestionRow(String type, String title, String difficulty, String knowledgePoint,
                                   BigDecimal score, String standardAnswer, String language) {
        Long teacherId = userId("teacher1");
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into question (type, title, difficulty, knowledge_point, default_score,
                                          standard_answer, programming_language, created_by)
                    values (?, ?, ?, ?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            ps.setString(1, type);
            ps.setString(2, title);
            ps.setString(3, difficulty);
            ps.setString(4, knowledgePoint);
            ps.setBigDecimal(5, score);
            ps.setString(6, standardAnswer);
            ps.setString(7, language);
            ps.setLong(8, teacherId == null ? 0L : teacherId);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("演示题目创建失败");
        }
        return key.longValue();
    }

    private void insertOptions(long questionId, List<String> texts) {
        for (int i = 0; i < texts.size(); i++) {
            String key = String.valueOf((char) ('A' + i));
            jdbcTemplate.update(
                    "insert into question_option (question_id, option_key, content, sort_order) values (?, ?, ?, ?)",
                    questionId, key, texts.get(i), i);
        }
    }

    private long insertAssessment(Long teacherId, Long teachingClassId, String title, String type,
                                  OffsetDateTime startTime, OffsetDateTime endTime, int durationMinutes,
                                  BigDecimal totalScore, String description, String status,
                                  OffsetDateTime publishedAt) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into assessment (title, type, teaching_class_id, created_by, status,
                                            start_time, end_time, duration_minutes, total_score, description, published_at)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, new String[]{"id"});
            ps.setString(1, title);
            ps.setString(2, type);
            ps.setLong(3, teachingClassId);
            ps.setLong(4, teacherId);
            ps.setString(5, status);
            ps.setObject(6, startTime);
            ps.setObject(7, endTime);
            ps.setInt(8, durationMinutes);
            ps.setBigDecimal(9, totalScore);
            ps.setString(10, description);
            ps.setObject(11, publishedAt);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("演示试卷创建失败");
        }
        return key.longValue();
    }

    private void insertAssessmentQuestion(long assessmentId, long questionId, double score, int sortOrder) {
        jdbcTemplate.update(
                "insert into assessment_question (assessment_id, question_id, score, sort_order) values (?, ?, ?, ?)",
                assessmentId, questionId, BigDecimal.valueOf(score), sortOrder);
    }

    private long insertSubmission(long assessmentId, long studentId, String status, OffsetDateTime submittedAt,
                                  BigDecimal totalScore, String requestId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into submission (assessment_id, student_id, status, started_at, submitted_at,
                                            version, objective_score, judge_score, subjective_score, total_score, submit_request_id)
                    values (?, ?, ?, ?, ?, 1, ?, 0, 0, ?, ?)
                    """, new String[]{"id"});
            ps.setLong(1, assessmentId);
            ps.setLong(2, studentId);
            ps.setString(3, status);
            ps.setObject(4, submittedAt.minusMinutes(10));
            ps.setObject(5, submittedAt);
            ps.setBigDecimal(6, totalScore);
            ps.setBigDecimal(7, totalScore);
            ps.setString(8, requestId);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("演示提交创建失败");
        }
        return key.longValue();
    }

    private void insertAnswer(long submissionId, long questionId, String answer, BigDecimal score,
                              boolean correct, boolean graded, String feedback) {
        jdbcTemplate.update("""
                        insert into answer (submission_id, question_id, answer, score, correct, feedback, graded)
                        values (?, ?, ?, ?, ?, ?, ?)
                        """,
                submissionId, questionId, answer, score, correct, feedback, graded);
    }

    private void sendNotification(long userId, String type, String title, String content) {
        jdbcTemplate.update(
                "insert into notification (user_id, type, title, content) values (?, ?, ?, ?)",
                userId, type, title, content);
    }
}
