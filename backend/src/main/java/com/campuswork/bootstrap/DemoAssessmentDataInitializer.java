package com.campuswork.bootstrap;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import com.campuswork.grading.strategy.GradingResult;
import com.campuswork.grading.strategy.GradingStrategyRegistry;
import com.campuswork.judging.adapter.JudgeAdapter;
import com.campuswork.judging.adapter.JudgeRequest;
import com.campuswork.judging.adapter.JudgeResult;

/**
 * 题库与业务数据为空时写入完整的演示数据：
 * - 36 道题（覆盖 6 种题型、3 个难度、8 门课程知识点，创建人分布在 4 位教师）
 * - 14 份作业/考试（覆盖 10 个教学班、4 位教师、全部状态：草稿/待开考/进行中/待批改/批改中/待发布/已出分/已归档）
 * - 约 50 份学生提交与作答明细（含自动判分、异步判题 5 种结果、人工批改、自动保存草稿）
 * - 8 条成绩申诉（待处理/已通过/已驳回）、约 70 条站内通知
 * 只在首次初始化业务数据时执行，不覆盖已有数据。
 */
@Component
@Order(2)
public class DemoAssessmentDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAssessmentDataInitializer.class);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String CODE_SUM = """
            public class Main {
                public static int sum(int n) {
                    int s = 0;
                    for (int i = 1; i <= n; i++) {
                        s += i;
                    }
                    return s;
                }
                public static void main(String[] args) {
                    System.out.println(sum(100));
                }
            }
            """;

    private static final String CODE_PALINDROME = """
            public class Main {
                public static boolean isPalindrome(String s) {
                    int i = 0, j = s.length() - 1;
                    while (i < j) {
                        if (s.charAt(i++) != s.charAt(j--)) {
                            return false;
                        }
                    }
                    return true;
                }
                public static void main(String[] args) {
                    System.out.println(isPalindrome("level"));
                }
            }
            """;

    private static final String CODE_WRONG = """
            public class Main {
                // WRONG: 实现有误，仅通过部分测试用例
                public static void main(String[] args) {
                    System.out.println(false);
                }
            }
            """;

    private static final String CODE_SYNTAX = """
            public class Main {
                // SYNTAX_ERROR: 缺少表达式，演示编译错误
                public static void main(String[] args) {
                    int x = ;
                    System.out.println(x);
                }
            }
            """;

    private static final String CODE_TIMEOUT = """
            public class Main {
                // TIMEOUT: 死循环导致运行超时
                public static void main(String[] args) {
                    while (true) {
                    }
                }
            }
            """;

    private static final String CODE_RUNTIME = """
            public class Main {
                // RUNTIME_ERROR: 除零异常
                public static void main(String[] args) {
                    System.out.println(1 / 0);
                }
            }
            """;

    private static final String SHORT_OS = "进程是资源分配的基本单位，线程是 CPU 调度的基本单位；同一进程内的线程共享地址空间与资源，进程之间相互独立；进程切换开销大于线程。";
    private static final String SHORT_STACK = "栈是后进先出（LIFO）结构，队列是先进先出（FIFO）结构；栈常用于函数调用、括号匹配、表达式求值，队列常用于任务排队、缓冲与 BFS 广度优先搜索。";
    private static final String SHORT_INDEX = "索引可以加快查询与检索速度，减少全表扫描；但会占用额外存储空间，并在插入、更新、删除时增加维护开销，降低写入性能。";
    private static final String SHORT_AI = "监督学习使用带标签的数据训练模型，用于分类和回归；无监督学习使用无标签数据，通过聚类、降维等方式发现数据内在结构。";
    private static final String SHORT_ALGO = "public static int binarySearch(int[] a, int target) { int l = 0, r = a.length - 1; while (l <= r) { int m = (l + r) >>> 1; if (a[m] == target) return m; if (a[m] < target) l = m + 1; else r = m - 1; } return -1; }";

    private final JdbcTemplate jdbcTemplate;
    private final GradingStrategyRegistry gradingStrategyRegistry;
    private final JudgeAdapter judgeAdapter;

    public DemoAssessmentDataInitializer(JdbcTemplate jdbcTemplate,
                                         GradingStrategyRegistry gradingStrategyRegistry,
                                         JudgeAdapter judgeAdapter) {
        this.jdbcTemplate = jdbcTemplate;
        this.gradingStrategyRegistry = gradingStrategyRegistry;
        this.judgeAdapter = judgeAdapter;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long assessmentCount = jdbcTemplate.queryForObject("select count(*) from assessment", Long.class);
        if (assessmentCount != null && assessmentCount > 0) {
            return;
        }
        Long questionCount = jdbcTemplate.queryForObject("select count(*) from question", Long.class);
        if (questionCount != null && questionCount > 0) {
            return;
        }
        Long t1 = userId("teacher1");
        Long t2 = userId("teacher2");
        Long t3 = userId("teacher3");
        Long t4 = userId("teacher4");
        if (t1 == null || t2 == null || t3 == null || t4 == null) {
            return;
        }
        long[] s = new long[25];
        for (int i = 1; i <= 24; i++) {
            Long id = userId("student" + i);
            if (id == null) {
                return;
            }
            s[i] = id;
        }
        Long adminId = userId("admin");
        Long eduAdminId = userId("jiaowu");

        long tc1 = teachingClassId("数据结构 A 班");
        long tc2 = teachingClassId("操作系统 A 班");
        long tc3 = teachingClassId("计算机网络 A 班");
        long tc4 = teachingClassId("数据库原理 A 班");
        long tc5 = teachingClassId("Java程序设计 A 班");
        long tc6 = teachingClassId("算法设计与分析 A 班");
        long tc7 = teachingClassId("人工智能导论 A 班");
        long tc8 = teachingClassId("机器学习基础 A 班");
        long tc9 = teachingClassId("操作系统 B 班");
        long tc10 = teachingClassId("计算机网络 B 班");

        long b = t1;
        long q1 = insertSingle("栈这种数据结构的特点是？", "B",
                List.of("先进先出", "先进后出", "可以随机访问任意元素", "只能在中间插入元素"),
                "EASY", "数据结构", 5, b);
        long q2 = insertSingle("在长度为 n 的顺序表中，按索引访问第 i 个元素的时间复杂度是？", "A",
                List.of("O(1)", "O(log n)", "O(n)", "O(n^2)"),
                "EASY", "数据结构", 5, b);
        long q3 = insertSingle("HTTP 协议默认使用的端口号是？", "C",
                List.of("21", "22", "80", "443"),
                "EASY", "计算机网络", 5, b);
        long q4 = insertSingle("数据库事务的 ACID 特性中，I 表示？", "C",
                List.of("原子性", "一致性", "隔离性", "持久性"),
                "MEDIUM", "数据库", 5, b);
        long q5 = insertMultiple("下列属于进程基本状态的有？", "A,B,C",
                List.of("就绪", "运行", "阻塞", "编译"),
                "MEDIUM", "操作系统", 5, b);
        long q6 = insertMultiple("以下属于线性数据结构的有？", "A,B,C",
                List.of("数组", "链表", "栈", "二叉树"),
                "MEDIUM", "数据结构", 5, b);
        long q7 = insertNonChoice("TRUE_FALSE", "TCP 是一种面向连接的、可靠的传输层协议。", "true",
                "EASY", "计算机网络", 5, null, b);
        long q8 = insertNonChoice("TRUE_FALSE", "数据库索引越多，写入性能一定越好。", "false",
                "EASY", "数据库", 5, null, b);
        long q9 = insertNonChoice("FILL_BLANK", "SQL 中用于去除查询结果中重复行的关键字是 ____。", "DISTINCT",
                "EASY", "数据库", 5, null, b);
        long q10 = insertNonChoice("FILL_BLANK", "二叉树遍历中，先访问根节点再访问左右子树的遍历方式称为 ____ 遍历。",
                "先序|前序|先根", "MEDIUM", "数据结构", 5, null, b);
        long q11 = insertNonChoice("SHORT_ANSWER", "简述进程与线程的主要区别。", SHORT_OS,
                "MEDIUM", "操作系统", 10, null, b);
        long q12 = insertNonChoice("PROGRAMMING", "编写一个 Java 程序，在控制台输出 Hello World。",
                "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }",
                "EASY", "Java程序设计", 10, "java", b);

        // 以下为扩充题目，覆盖 8 门课程知识点，创建人分布在 4 位教师
        long q13 = insertSingle("快速排序的平均时间复杂度是？", "A",
                List.of("O(n log n)", "O(n^2)", "O(log n)", "O(n)"),
                "MEDIUM", "算法设计与分析", 5, t3);
        long q14 = insertSingle("Java 中用于继承类的关键字是？", "A",
                List.of("extends", "implements", "super", "this"),
                "EASY", "Java程序设计", 5, t3);
        long q15 = insertSingle("下列哪项属于监督学习任务？", "B",
                List.of("聚类", "分类", "降维", "关联规则挖掘"),
                "EASY", "人工智能导论", 5, t4);
        long q16 = insertSingle("评估分类模型时，准确率（Accuracy）指的是？", "A",
                List.of("预测正确的样本占全部样本的比例", "正样本中被预测正确的比例",
                        "负样本中被预测正确的比例", "预测为正的样本中真正为正的比例"),
                "MEDIUM", "机器学习基础", 5, t4);
        long q17 = insertSingle("在页式存储管理中，页表的主要作用是？", "B",
                List.of("记录进程状态", "实现逻辑地址到物理地址的映射", "保存文件目录", "调度磁盘请求"),
                "HARD", "操作系统", 5, t1);
        long q18 = insertSingle("下列哪一层负责端到端的可靠传输？", "C",
                List.of("网络层", "数据链路层", "传输层", "物理层"),
                "MEDIUM", "计算机网络", 5, t2);
        long q19 = insertMultiple("下列属于进程间通信（IPC）方式的有？", "A,B,C",
                List.of("管道", "消息队列", "共享内存", "寄存器"),
                "MEDIUM", "操作系统", 5, t1);
        long q20 = insertMultiple("下列属于关系数据库事务 ACID 特性的有？", "A,B,C,D",
                List.of("原子性", "一致性", "隔离性", "持久性"),
                "MEDIUM", "数据库", 5, t2);
        long q21 = insertMultiple("下列算法中采用分治思想的有？", "A,B,C",
                List.of("归并排序", "快速排序", "二分查找", "冒泡排序"),
                "MEDIUM", "算法设计与分析", 5, t3);
        long q22 = insertMultiple("下列关于 Java 面向对象特性的说法正确的有？", "A,B,C",
                List.of("封装隐藏内部实现", "继承可以复用代码", "多态允许同一接口有不同实现", "Java 支持类的多重继承"),
                "EASY", "Java程序设计", 5, t3);
        long q23 = insertNonChoice("TRUE_FALSE", "动态规划求解的问题需要具备最优子结构和重叠子问题。", "true",
                "MEDIUM", "算法设计与分析", 5, null, t3);
        long q24 = insertNonChoice("TRUE_FALSE", "Java 中的 String 是不可变类。", "true",
                "EASY", "Java程序设计", 5, null, t3);
        long q25 = insertNonChoice("TRUE_FALSE", "无监督学习需要使用带标签的训练数据。", "false",
                "EASY", "人工智能导论", 5, null, t4);
        long q26 = insertNonChoice("TRUE_FALSE", "过拟合是指模型在训练集上表现很好但在测试集上表现较差。", "true",
                "MEDIUM", "机器学习基础", 5, null, t4);
        long q27 = insertNonChoice("FILL_BLANK", "进程的三种基本状态包括就绪、运行和 ____。", "阻塞|等待",
                "EASY", "操作系统", 5, null, t1);
        long q28 = insertNonChoice("FILL_BLANK", "TCP 建立连接需要经过 ____ 次握手。", "3|三",
                "EASY", "计算机网络", 5, null, t2);
        long q29 = insertNonChoice("FILL_BLANK", "Java 中用于定义常量的关键字是 ____。", "final",
                "EASY", "Java程序设计", 5, null, t3);
        long q30 = insertNonChoice("FILL_BLANK", "在无向图中，广度优先搜索（BFS）通常借助 ____ 数据结构实现。", "队列|queue",
                "MEDIUM", "算法设计与分析", 5, null, t3);
        long q31 = insertNonChoice("SHORT_ANSWER", "简述栈和队列的区别，并各举一个典型应用场景。", SHORT_STACK,
                "MEDIUM", "数据结构", 10, null, t1);
        long q32 = insertNonChoice("SHORT_ANSWER", "简述数据库索引的作用以及建立过多索引带来的代价。", SHORT_INDEX,
                "MEDIUM", "数据库", 10, null, t2);
        long q33 = insertNonChoice("SHORT_ANSWER", "简述监督学习与无监督学习的主要区别。", SHORT_AI,
                "EASY", "人工智能导论", 10, null, t4);
        long q34 = insertNonChoice("PROGRAMMING", "编写 Java 方法，计算 1 到 n 的整数之和并返回结果。",
                "public static int sum(int n) { int s = 0; for (int i = 1; i <= n; i++) s += i; return s; }",
                "MEDIUM", "Java程序设计", 10, "java", t3);
        long q35 = insertNonChoice("PROGRAMMING", "编写一个 Java 程序，判断给定字符串是否为回文串。",
                "public static boolean isPalindrome(String s) { int i = 0, j = s.length() - 1; while (i < j) { if (s.charAt(i++) != s.charAt(j--)) return false; } return true; }",
                "MEDIUM", "Java程序设计", 10, "java", t3);
        long q36 = insertNonChoice("PROGRAMMING", "编写 Java 程序，实现二分查找，在有序数组中查找目标值并返回下标（不存在返回 -1）。",
                SHORT_ALGO, "HARD", "算法设计与分析", 10, "java", t3);

        OffsetDateTime now = OffsetDateTime.now();

        // ===================== 1. 演示试卷（原 3 份保持不变，位于最前） =====================
        long exam1Id = insertAssessment(t1, tc1, "计算机基础综合测验（演示）", "EXAM",
                now.minusMinutes(30), now.plusDays(7), 90, new BigDecimal("40"),
                "涵盖数据结构、操作系统、计算机网络、数据库与编程题，用于演示作答、判分、批改与复核全流程。",
                "PUBLISHED", now.minusHours(2));
        insertAssessmentQuestion(exam1Id, q1, 5, 0);
        insertAssessmentQuestion(exam1Id, q5, 5, 1);
        insertAssessmentQuestion(exam1Id, q7, 5, 2);
        insertAssessmentQuestion(exam1Id, q9, 5, 3);
        insertAssessmentQuestion(exam1Id, q11, 10, 4);
        insertAssessmentQuestion(exam1Id, q12, 10, 5);

        long draft1Id = insertAssessment(t1, tc1, "第一章课后作业（草稿）", "HOMEWORK",
                now.plusDays(1), now.plusDays(8), 60, new BigDecimal("10"), "演示草稿状态，可编辑后发布。",
                "DRAFT", null);
        insertAssessmentQuestion(draft1Id, q2, 5, 0);
        insertAssessmentQuestion(draft1Id, q8, 5, 1);

        long quizNetId = insertAssessment(t1, tc1, "计算机网络随堂测验（已出分）", "EXAM",
                now.minusDays(5), now.minusDays(5).plusHours(1), 30, new BigDecimal("10"),
                "演示已发布成绩的试卷，可查看答卷、申请复核。", "GRADED", now.minusDays(5));
        insertAssessmentQuestion(quizNetId, q3, 5, 0);
        insertAssessmentQuestion(quizNetId, q4, 5, 1);

        // ===================== 2. 扩充的演示试卷（覆盖所有状态/教师/课程） =====================
        long examOsRunningId = insertAssessment(t1, tc2, "操作系统单元测验（进行中）", "EXAM",
                now.minusMinutes(45), now.plusDays(7), 60, new BigDecimal("30"),
                "进行中的考试，已有部分学生作答并自动保存草稿，可用于演示重入作答与自动保存。",
                "PUBLISHED", now.minusHours(1));
        insertAssessmentQuestion(examOsRunningId, q5, 5, 0);
        insertAssessmentQuestion(examOsRunningId, q17, 5, 1);
        insertAssessmentQuestion(examOsRunningId, q19, 5, 2);
        insertAssessmentQuestion(examOsRunningId, q27, 5, 3);
        insertAssessmentQuestion(examOsRunningId, q31, 10, 4);

        long javaHwDraftId = insertAssessment(t3, tc5, "Java 程序设计阶段作业（草稿）", "HOMEWORK",
                now.plusDays(2), now.plusDays(9), 60, new BigDecimal("30"),
                "教师王芳的草稿作业，包含单选、多选、判断、填空与编程题，可编辑后发布。",
                "DRAFT", null);
        insertAssessmentQuestion(javaHwDraftId, q14, 5, 0);
        insertAssessmentQuestion(javaHwDraftId, q22, 5, 1);
        insertAssessmentQuestion(javaHwDraftId, q24, 5, 2);
        insertAssessmentQuestion(javaHwDraftId, q29, 5, 3);
        insertAssessmentQuestion(javaHwDraftId, q34, 10, 4);

        long algoQuizPublishedId = insertAssessment(t3, tc6, "算法设计周测（已发布）", "EXAM",
                now.plusDays(2), now.plusDays(2).plusHours(3), 60, new BigDecimal("30"),
                "已发布待开考：包含单选、多选、判断、填空与二分查找编程题。",
                "PUBLISHED", now.minusHours(3));
        insertAssessmentQuestion(algoQuizPublishedId, q13, 5, 0);
        insertAssessmentQuestion(algoQuizPublishedId, q21, 5, 1);
        insertAssessmentQuestion(algoQuizPublishedId, q23, 5, 2);
        insertAssessmentQuestion(algoQuizPublishedId, q30, 5, 3);
        insertAssessmentQuestion(algoQuizPublishedId, q36, 10, 4);

        long aiMidPublishedId = insertAssessment(t4, tc7, "人工智能导论期中测验（已发布）", "EXAM",
                now.plusDays(3), now.plusDays(3).plusHours(2), 45, new BigDecimal("20"),
                "已发布待开考：单选题、判断题与简答题。",
                "PUBLISHED", now.minusHours(4));
        insertAssessmentQuestion(aiMidPublishedId, q15, 5, 0);
        insertAssessmentQuestion(aiMidPublishedId, q25, 5, 1);
        insertAssessmentQuestion(aiMidPublishedId, q33, 10, 2);

        long dbHwClosedId = insertAssessment(t2, tc4, "数据库原理阶段作业（已截止待批改）", "HOMEWORK",
                now.minusDays(2), now.minusDays(1), 60, new BigDecimal("30"),
                "已截止收卷：客观题已自动判分，简答题等待教师批改。",
                "CLOSED", now.minusDays(3));
        insertAssessmentQuestion(dbHwClosedId, q4, 5, 0);
        insertAssessmentQuestion(dbHwClosedId, q8, 5, 1);
        insertAssessmentQuestion(dbHwClosedId, q9, 5, 2);
        insertAssessmentQuestion(dbHwClosedId, q20, 5, 3);
        insertAssessmentQuestion(dbHwClosedId, q32, 10, 4);

        long mlHwGradingId = insertAssessment(t4, tc8, "机器学习基础作业一（批改中）", "HOMEWORK",
                now.minusDays(3), now.minusDays(2), 60, new BigDecimal("20"),
                "批改中：部分学生简答题已批改，部分仍待批改。",
                "GRADING", now.minusDays(4));
        insertAssessmentQuestion(mlHwGradingId, q16, 5, 0);
        insertAssessmentQuestion(mlHwGradingId, q26, 5, 1);
        insertAssessmentQuestion(mlHwGradingId, q33, 10, 2);

        long osHwClosedUnpublishedId = insertAssessment(t1, tc2, "操作系统阶段作业（已批改待发布）", "HOMEWORK",
                now.minusDays(4), now.minusDays(3), 60, new BigDecimal("30"),
                "所有提交已批改完成，成绩尚未发布，可演示教师发布成绩。",
                "CLOSED", now.minusDays(5));
        insertAssessmentQuestion(osHwClosedUnpublishedId, q5, 5, 0);
        insertAssessmentQuestion(osHwClosedUnpublishedId, q17, 5, 1);
        insertAssessmentQuestion(osHwClosedUnpublishedId, q19, 5, 2);
        insertAssessmentQuestion(osHwClosedUnpublishedId, q27, 5, 3);
        insertAssessmentQuestion(osHwClosedUnpublishedId, q31, 10, 4);

        long netUnitGradedId = insertAssessment(t2, tc3, "计算机网络单元测验（已出分）", "EXAM",
                now.minusDays(7), now.minusDays(7).plusHours(1), 45, new BigDecimal("20"),
                "随机组卷（按题型与难度抽取后固化）：单选题与填空题混合，覆盖 TCP/IP 基础。",
                "GRADED", now.minusDays(7));
        insertAssessmentQuestion(netUnitGradedId, q3, 5, 0);
        insertAssessmentQuestion(netUnitGradedId, q7, 5, 1);
        insertAssessmentQuestion(netUnitGradedId, q18, 5, 2);
        insertAssessmentQuestion(netUnitGradedId, q28, 5, 3);

        long javaMidGradedId = insertAssessment(t3, tc5, "Java 程序设计期中考试（已出分）", "EXAM",
                now.minusDays(10), now.minusDays(10).plusHours(2), 90, new BigDecimal("40"),
                "包含面向对象客观题与两道编程题，编程题由异步判题任务给出评测结果。",
                "GRADED", now.minusDays(10));
        insertAssessmentQuestion(javaMidGradedId, q14, 5, 0);
        insertAssessmentQuestion(javaMidGradedId, q22, 5, 1);
        insertAssessmentQuestion(javaMidGradedId, q24, 5, 2);
        insertAssessmentQuestion(javaMidGradedId, q29, 5, 3);
        insertAssessmentQuestion(javaMidGradedId, q34, 10, 4);
        insertAssessmentQuestion(javaMidGradedId, q35, 10, 5);

        long osFinalArchivedId = insertAssessment(t1, tc9, "操作系统期末测验（2025-2026 第二学期·已归档）", "EXAM",
                now.minusDays(160), now.minusDays(160).plusHours(2), 90, new BigDecimal("30"),
                "上学期已归档考试，用于演示历史学期数据与归档查询。",
                "ARCHIVED", now.minusDays(160));
        insertAssessmentQuestion(osFinalArchivedId, q5, 5, 0);
        insertAssessmentQuestion(osFinalArchivedId, q17, 5, 1);
        insertAssessmentQuestion(osFinalArchivedId, q19, 5, 2);
        insertAssessmentQuestion(osFinalArchivedId, q27, 5, 3);
        insertAssessmentQuestion(osFinalArchivedId, q31, 10, 4);

        long netFinalArchivedId = insertAssessment(t2, tc10, "计算机网络期末考试（2025-2026 第二学期·已归档）", "EXAM",
                now.minusDays(170), now.minusDays(170).plusHours(2), 90, new BigDecimal("20"),
                "上学期已归档考试，覆盖 TCP/IP 基础与传输层。",
                "ARCHIVED", now.minusDays(170));
        insertAssessmentQuestion(netFinalArchivedId, q3, 5, 0);
        insertAssessmentQuestion(netFinalArchivedId, q7, 5, 1);
        insertAssessmentQuestion(netFinalArchivedId, q18, 5, 2);
        insertAssessmentQuestion(netFinalArchivedId, q28, 5, 3);

        // ===================== 3. 提交与作答记录 =====================

        // 3.1 进行中考试的自动保存草稿（IN_PROGRESS）
        long subDraft2 = newSubmission(examOsRunningId, s[2], "IN_PROGRESS", now.minusMinutes(20), null, 2, null);
        saveRawAnswer(subDraft2, q5, "A,B,C");
        saveRawAnswer(subDraft2, q17, "B");
        finalizeScores(subDraft2, "IN_PROGRESS");
        long subDraft6 = newSubmission(examOsRunningId, s[6], "IN_PROGRESS", now.minusMinutes(8), null, 1, null);
        saveRawAnswer(subDraft6, q5, "A,B");
        finalizeScores(subDraft6, "IN_PROGRESS");

        // 3.2 计算机网络随堂测验（已出分，7 份提交）
        OffsetDateTime at3 = now.minusDays(5).plusMinutes(25);
        objectiveSubmission(quizNetId, s[1], Map.of(q3, "C", q4, "A"), at3, "GRADED");
        objectiveSubmission(quizNetId, s[2], Map.of(q3, "C", q4, "C"), at3.plusMinutes(4), "GRADED");
        objectiveSubmission(quizNetId, s[3], Map.of(q3, "C", q4, "C"), at3.plusMinutes(8), "GRADED");
        objectiveSubmission(quizNetId, s[4], Map.of(q3, "B", q4, "C"), at3.plusMinutes(12), "GRADED");
        objectiveSubmission(quizNetId, s[5], Map.of(q3, "A", q4, "A"), at3.plusMinutes(16), "GRADED");
        objectiveSubmission(quizNetId, s[9], Map.of(q3, "C", q4, "C"), at3.plusMinutes(20), "GRADED");
        objectiveSubmission(quizNetId, s[10], Map.of(q3, "C", q4, "A"), at3.plusMinutes(24), "GRADED");

        // 3.3 数据库原理阶段作业（已截止待批改，6 份提交，简答题未批改）
        OffsetDateTime at8 = now.minusDays(1).plusMinutes(20);
        pendingShortSubmission(dbHwClosedId, s[3], Map.of(q4, "C", q8, "false", q9, "DISTINCT", q20, "A,B,C,D"),
                q32, "索引可以加快查询速度，减少全表扫描；但会占用额外存储空间，并降低插入、更新、删除的性能。", at8);
        pendingShortSubmission(dbHwClosedId, s[5], Map.of(q4, "C", q8, "true", q9, "distinct", q20, "A,B,C"),
                q32, "索引能提高查询效率，但太多会影响插入和更新速度。", at8.plusMinutes(6));
        pendingShortSubmission(dbHwClosedId, s[8], Map.of(q4, "A", q8, "false", q9, "", q20, "A,B,C,D"),
                q32, "索引用于加速查找，建立太多会导致写入变慢、占用空间。", at8.plusMinutes(12));
        pendingShortSubmission(dbHwClosedId, s[9], Map.of(q4, "C", q8, "false", q9, "DISTINCT", q20, "A,B,C,D"),
                q32, null, at8.plusMinutes(18));
        pendingShortSubmission(dbHwClosedId, s[10], Map.of(q4, "C", q8, "false", q9, "DISTINCT", q20, "A,B,C,D"),
                q32, "索引加快查询，但是写入时需要维护索引，会降低性能。", at8.plusMinutes(24));
        pendingShortSubmission(dbHwClosedId, s[11], Map.of(q4, "C", q8, "true", q9, "Distinct", q20, "A,B,C,D"),
                q32, "索引的作用是提高查询速度，代价是占用空间和增加写入开销。", at8.plusMinutes(30));

        // 3.4 机器学习基础作业一（批改中，7 份提交：4 份已批改 + 3 份待批改）
        OffsetDateTime at9 = now.minusDays(2).plusMinutes(30);
        gradedWithShortSubmission(mlHwGradingId, s[18], Map.of(q16, "A", q26, "true"), q33,
                "监督学习使用带标签的数据训练模型，用于分类和回归；无监督学习使用无标签数据，通过聚类、降维等方式发现数据内在结构。",
                new BigDecimal("8"), "要点齐全，表述清晰", at9);
        gradedWithShortSubmission(mlHwGradingId, s[19], Map.of(q16, "A", q26, "true"), q33,
                "监督学习有标签，用于分类和回归；无监督学习没有标签，做聚类。",
                new BigDecimal("7"), "基本正确，可补充降维", at9.plusMinutes(4));
        gradedWithShortSubmission(mlHwGradingId, s[22], Map.of(q16, "A", q26, "true"), q33,
                "监督学习依赖标注数据学习输入到输出的映射；无监督学习从无标注数据中发现潜在结构，如聚类、降维。",
                new BigDecimal("9"), "回答完整，举例恰当", at9.plusMinutes(8));
        gradedWithShortSubmission(mlHwGradingId, s[23], Map.of(q16, "A", q26, "true"), q33,
                "监督学习数据带标签，无监督学习数据不带标签。",
                new BigDecimal("8"), "核心区别清楚，可补充应用场景", at9.plusMinutes(12));
        pendingShortSubmission(mlHwGradingId, s[20], Map.of(q16, "B", q26, "true"), q33,
                "监督学习需要标签，无监督学习不需要标签。", at9.plusMinutes(16));
        pendingShortSubmission(mlHwGradingId, s[21], Map.of(q16, "A", q26, "false"), q33,
                "监督学习用于分类回归，无监督学习用于聚类和降维。", at9.plusMinutes(20));
        pendingShortSubmission(mlHwGradingId, s[24], Map.of(q16, "A", q26, "true"), q33,
                "监督学习有标签，无监督学习没标签，前者用于预测，后者用于发现结构。", at9.plusMinutes(24));

        // 3.5 操作系统阶段作业（已批改待发布，5 份提交全部已批改）
        OffsetDateTime at10 = now.minusDays(3).plusMinutes(30);
        gradedWithShortSubmission(osHwClosedUnpublishedId, s[1],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B,C", q27, "阻塞"), q31,
                "栈是后进先出，队列是先进先出。栈用于函数调用、括号匹配；队列用于任务排队、BFS。",
                new BigDecimal("8"), "要点齐全", at10);
        gradedWithShortSubmission(osHwClosedUnpublishedId, s[2],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B", q27, "阻塞"), q31,
                "栈后进先出，队列先进先出；栈可以用来做括号匹配，队列可以用来做消息排队。",
                new BigDecimal("9"), "举例合理，表述清楚", at10.plusMinutes(4));
        gradedWithShortSubmission(osHwClosedUnpublishedId, s[6],
                Map.of(q5, "A,B,C", q17, "A", q19, "A,B,C", q27, "等待"), q31,
                "栈和队列都是线性结构，栈 LIFO 用于递归调用，队列 FIFO 用于缓冲排队。",
                new BigDecimal("7"), "答出要点，应用场景可更具体", at10.plusMinutes(8));
        gradedWithShortSubmission(osHwClosedUnpublishedId, s[7],
                Map.of(q5, "A,B", q17, "B", q19, "A,B", q27, "阻塞"), q31,
                "栈后进先出，队列先进先出；栈用于撤销操作，队列用于广度优先搜索。",
                new BigDecimal("8"), "区别与应用均正确", at10.plusMinutes(12));
        gradedWithShortSubmission(osHwClosedUnpublishedId, s[9],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B,C", q27, "等待"), q31,
                "栈是 LIFO 结构，常见应用是表达式求值；队列是 FIFO 结构，常见应用是任务调度和 BFS。",
                new BigDecimal("9"), "表述完整", at10.plusMinutes(16));

        // 3.6 计算机网络单元测验（已出分，6 份提交）
        OffsetDateTime at11 = now.minusDays(7).plusMinutes(20);
        objectiveSubmission(netUnitGradedId, s[4], Map.of(q3, "C", q7, "true", q18, "C", q28, "3"), at11, "GRADED");
        objectiveSubmission(netUnitGradedId, s[6], Map.of(q3, "C", q7, "true", q18, "C", q28, "三"), at11.plusMinutes(4), "GRADED");
        objectiveSubmission(netUnitGradedId, s[7], Map.of(q3, "C", q7, "false", q18, "C", q28, "3"), at11.plusMinutes(8), "GRADED");
        objectiveSubmission(netUnitGradedId, s[8], Map.of(q3, "C", q7, "true", q18, "B", q28, "4"), at11.plusMinutes(12), "GRADED");
        objectiveSubmission(netUnitGradedId, s[10], Map.of(q3, "B", q7, "true", q18, "C", q28, "3"), at11.plusMinutes(16), "GRADED");
        objectiveSubmission(netUnitGradedId, s[11], Map.of(q3, "C", q7, "false", q18, "C", q28, "3"), at11.plusMinutes(20), "GRADED");

        // 3.7 Java 程序设计期中考试（已出分，8 份提交，含异步判题 5 种结果）
        OffsetDateTime at12 = now.minusDays(10).plusMinutes(50);
        gradedProgrammingSubmission(javaMidGradedId, s[1],
                Map.of(q14, "A", q22, "A,B,C", q24, "true", q29, "final"),
                Map.of(q34, CODE_SUM, q35, CODE_WRONG), at12);
        gradedProgrammingSubmission(javaMidGradedId, s[4],
                Map.of(q14, "A", q22, "A,B,C", q24, "false", q29, "FINAL"),
                Map.of(q34, CODE_SUM, q35, CODE_SYNTAX), at12.plusMinutes(5));
        gradedProgrammingSubmission(javaMidGradedId, s[6],
                Map.of(q14, "A", q22, "A,B,C", q24, "true", q29, "final"),
                Map.of(q34, CODE_SUM, q35, CODE_WRONG), at12.plusMinutes(10));
        gradedProgrammingSubmission(javaMidGradedId, s[9],
                Map.of(q14, "B", q22, "A,B", q24, "true", q29, "final"),
                Map.of(q34, CODE_TIMEOUT, q35, CODE_PALINDROME), at12.plusMinutes(15));
        gradedProgrammingSubmission(javaMidGradedId, s[10],
                Map.of(q14, "A", q22, "A,B,C", q24, "false", q29, "final"),
                Map.of(q34, CODE_SUM, q35, CODE_TIMEOUT), at12.plusMinutes(20));
        gradedProgrammingSubmission(javaMidGradedId, s[12],
                Map.of(q14, "A", q22, "A,B,C", q24, "true", q29, "final"),
                Map.of(q34, CODE_RUNTIME, q35, CODE_WRONG), at12.plusMinutes(25));
        gradedProgrammingSubmission(javaMidGradedId, s[14],
                Map.of(q14, "A", q22, "A,B,C", q24, "true", q29, "final"),
                Map.of(q34, CODE_SUM, q35, CODE_PALINDROME), at12.plusMinutes(30));
        gradedProgrammingSubmission(javaMidGradedId, s[15],
                Map.of(q14, "A", q22, "A,C", q24, "true", q29, ""),
                Map.of(q34, CODE_SYNTAX, q35, CODE_PALINDROME), at12.plusMinutes(35));

        // 3.8 操作系统期末测验（已归档，5 份提交）
        OffsetDateTime at13 = now.minusDays(160).plusMinutes(40);
        gradedWithShortSubmission(osFinalArchivedId, s[1],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B,C", q27, "阻塞"), q31,
                "栈是后进先出，队列是先进先出。栈用于函数调用和括号匹配，队列用于 BFS 与任务调度。",
                new BigDecimal("9"), "回答完整", at13);
        gradedWithShortSubmission(osFinalArchivedId, s[2],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B", q27, "阻塞"), q31,
                "栈后进先出，队列先进先出；栈用于表达式求值，队列用于广度优先搜索。",
                new BigDecimal("8"), "举例正确", at13.plusMinutes(3));
        gradedWithShortSubmission(osFinalArchivedId, s[3],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B,C", q27, "等待"), q31,
                "栈与队列分别遵循 LIFO 与 FIFO；栈可做括号匹配，队列可做缓冲区与 BFS。",
                new BigDecimal("10"), "非常完整", at13.plusMinutes(6));
        gradedWithShortSubmission(osFinalArchivedId, s[4],
                Map.of(q5, "A,B", q17, "A", q19, "A,B", q27, "阻塞"), q31,
                "栈后进先出，队列先进先出，栈用于函数调用，队列用于排队。",
                new BigDecimal("7"), "基本正确", at13.plusMinutes(9));
        gradedWithShortSubmission(osFinalArchivedId, s[5],
                Map.of(q5, "A,B,C", q17, "B", q19, "A,B,C", q27, "阻塞"), q31,
                "栈是后进先出结构，适用于递归与撤销；队列是先进先出结构，适用于任务排队和 BFS。",
                new BigDecimal("8"), "要点齐全", at13.plusMinutes(12));

        // 3.9 计算机网络期末考试（已归档，5 份提交）
        OffsetDateTime at14 = now.minusDays(170).plusMinutes(35);
        objectiveSubmission(netFinalArchivedId, s[6], Map.of(q3, "C", q7, "true", q18, "C", q28, "3"), at14, "GRADED");
        objectiveSubmission(netFinalArchivedId, s[7], Map.of(q3, "C", q7, "false", q18, "C", q28, "3"), at14.plusMinutes(3), "GRADED");
        objectiveSubmission(netFinalArchivedId, s[8], Map.of(q3, "C", q7, "true", q18, "B", q28, "4"), at14.plusMinutes(6), "GRADED");
        objectiveSubmission(netFinalArchivedId, s[9], Map.of(q3, "B", q7, "true", q18, "C", q28, "3"), at14.plusMinutes(9), "GRADED");
        objectiveSubmission(netFinalArchivedId, s[10], Map.of(q3, "C", q7, "true", q18, "C", q28, "3"), at14.plusMinutes(12), "GRADED");

        // ===================== 4. 成绩申诉（待处理 3 / 已通过 3 / 已驳回 2） =====================
        addPendingAppeal(quizNetId, s[4], "第 1 题 HTTP 默认端口我选了 B，认为也合理，申请复核。", now.minusDays(2));
        addPendingAppeal(netUnitGradedId, s[8], "第 3 题端到端可靠传输我选了网络层，申请复核。", now.minusDays(1));
        addPendingAppeal(javaMidGradedId, s[9], "第 5 题编程题在本地可以运行，判为超时是网络原因，申请复核。", now.minusHours(12));

        addHandledAppeal(quizNetId, s[5], "第 2 题我认为选项 A（原子性）也可以，申请复核。",
                "REJECTED", "经核对，ACID 中 I 表示隔离性，原判无误，维持原判。", t1, now.minusDays(4), now.minusDays(3));
        addHandledAppeal(netUnitGradedId, s[10], "第 1 题端口号我选了 B，对选项有疑问，申请复核。",
                "REJECTED", "HTTP 默认端口为 80（选项 C），原判无误。", t2, now.minusDays(6), now.minusDays(5));

        // 已通过的申诉：调整主观/编程题得分后重新核算总分
        long subJava4 = subId(javaMidGradedId, s[4]);
        adjustAnswerScore(subJava4, q35, new BigDecimal("3"), "复核后酌情给 3 分");
        finalizeScores(subJava4, "GRADED");
        addHandledAppeal(javaMidGradedId, s[4], "第 6 题编程题因编译环境问题未通过，申请复核。",
                "ACCEPTED", "复核后酌情给分，成绩已重新核算。", t3, now.minusDays(3), now.minusDays(2));

        long subJava12 = subId(javaMidGradedId, s[12]);
        adjustAnswerScore(subJava12, q34, new BigDecimal("5"), "复核后给予部分分 5 分");
        finalizeScores(subJava12, "GRADED");
        addHandledAppeal(javaMidGradedId, s[12], "第 5 题求和程序思路正确，申请重新评阅。",
                "ACCEPTED", "复核后给予部分分，成绩已重新核算。", t3, now.minusDays(2), now.minusDays(1));

        long subOs2 = subId(osFinalArchivedId, s[2]);
        adjustAnswerScore(subOs2, q31, new BigDecimal("9"), "复核后补充得分点，加 1 分");
        finalizeScores(subOs2, "GRADED");
        addHandledAppeal(osFinalArchivedId, s[2], "简答题补充了 BFS 应用场景，申请复核加分。",
                "ACCEPTED", "复核后补充得分点，成绩已更新。", t1, now.minusDays(35), now.minusDays(30));

        // ===================== 5. 站内通知 =====================
        notifyGradePublished(quizNetId, "计算机网络随堂测验（已出分）", new BigDecimal("10"),
                new long[]{s[1], s[2], s[3], s[4], s[5], s[9], s[10]}, now.minusDays(5), false);
        notifyGradePublished(netUnitGradedId, "计算机网络单元测验（已出分）", new BigDecimal("20"),
                new long[]{s[4], s[6], s[7], s[8], s[10], s[11]}, now.minusDays(7), true);
        notifyGradePublished(javaMidGradedId, "Java 程序设计期中考试（已出分）", new BigDecimal("40"),
                new long[]{s[1], s[4], s[6], s[9], s[10], s[12], s[14], s[15]}, now.minusDays(10), false);
        notifyGradePublished(osFinalArchivedId, "操作系统期末测验（2025-2026 第二学期·已归档）", new BigDecimal("30"),
                new long[]{s[1], s[2], s[3], s[4], s[5]}, now.minusDays(158), true);
        notifyGradePublished(netFinalArchivedId, "计算机网络期末考试（2025-2026 第二学期·已归档）", new BigDecimal("20"),
                new long[]{s[6], s[7], s[8], s[9], s[10]}, now.minusDays(168), true);

        notifyAssessmentPublished(new long[]{s[1], s[2], s[3], s[4], s[5], s[9], s[10]}, "考试",
                "计算机基础综合测验（演示）", "考试已开始，截止时间 " + TIME_FMT.format(now.plusDays(7)), now.minusHours(2));
        notifyAssessmentPublished(new long[]{s[1], s[2], s[6], s[7], s[9]}, "考试",
                "操作系统单元测验（进行中）", "考试已开始，截止时间 " + TIME_FMT.format(now.plusDays(7)), now.minusHours(1));
        notifyAssessmentPublished(new long[]{s[2], s[3], s[5], s[7], s[11], s[13], s[16], s[17]}, "考试",
                "算法设计周测（已发布）", "考试开始时间 " + TIME_FMT.format(now.plusDays(2)), now.minusHours(3));
        notifyAssessmentPublished(new long[]{s[8], s[18], s[19], s[20], s[21], s[22], s[23], s[24]}, "考试",
                "人工智能导论期中测验（已发布）", "考试开始时间 " + TIME_FMT.format(now.plusDays(3)), now.minusHours(4));

        // 申诉处理结果通知
        sendNotification(s[5], "APPEAL_RESULT", "申诉处理结果：计算机网络随堂测验（已出分）",
                "你的申诉已处理：驳回。处理意见：经核对，ACID 中 I 表示隔离性，原判无误，维持原判。", true, now.minusDays(3));
        sendNotification(s[10], "APPEAL_RESULT", "申诉处理结果：计算机网络单元测验（已出分）",
                "你的申诉已处理：驳回。处理意见：HTTP 默认端口为 80（选项 C），原判无误。", true, now.minusDays(5));
        sendNotification(s[4], "APPEAL_RESULT", "申诉处理结果：Java 程序设计期中考试（已出分）",
                "你的申诉已处理：通过。处理意见：复核后酌情给分，成绩已重新核算。", true, now.minusDays(2));
        sendNotification(s[12], "APPEAL_RESULT", "申诉处理结果：Java 程序设计期中考试（已出分）",
                "你的申诉已处理：通过。处理意见：复核后给予部分分，成绩已重新核算。", false, now.minusDays(1));
        sendNotification(s[2], "APPEAL_RESULT", "申诉处理结果：操作系统期末测验（已归档）",
                "你的申诉已处理：通过。处理意见：复核后补充得分点，成绩已更新。", true, now.minusDays(30));

        // 教师/管理员待办与系统通知
        sendNotification(t2, "GRADING_TODO", "有 6 份提交待批改",
                "《数据库原理阶段作业（已截止待批改）》有 6 份提交等待批改。", false, now.minusHours(20));
        sendNotification(t4, "GRADING_TODO", "有 3 份提交待批改",
                "《机器学习基础作业一（批改中）》有 3 份提交等待批改。", false, now.minusHours(18));
        sendNotification(t1, "APPEAL_TODO", "有 1 条成绩申诉待处理",
                "《计算机网络随堂测验（已出分）》有 1 条学生申诉等待处理。", false, now.minusHours(12));
        sendNotification(t2, "APPEAL_TODO", "有 1 条成绩申诉待处理",
                "《计算机网络单元测验（已出分）》有 1 条学生申诉等待处理。", false, now.minusHours(10));
        sendNotification(t3, "APPEAL_TODO", "有 1 条成绩申诉待处理",
                "《Java 程序设计期中考试（已出分）》有 1 条学生申诉等待处理。", false, now.minusHours(6));
        if (adminId != null) {
            sendNotification(adminId, "SYSTEM", "演示数据已初始化",
                    "系统已生成 30 个账号、10 个教学班、36 道题、14 份作业/考试与完整业务记录，可用于功能演示与验收。", false, now.minusMinutes(5));
        }
        if (eduAdminId != null) {
            sendNotification(eduAdminId, "SYSTEM", "演示数据已初始化",
                    "教务视角：4 个专业、6 个班级、8 门课程、10 个教学班均已配置演示数据。", true, now.minusMinutes(5));
        }

        log.info("演示业务数据初始化完成：36 道题、14 份作业/考试、{} 份提交、{} 条通知",
                count("select count(*) from submission"), count("select count(*) from notification"));
    }

    // ===================== 通用查询与插入辅助方法 =====================

    private Long count(String sql) {
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    private Long userId(String username) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select id from sys_user where username = ?", Long.class, username);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private long teachingClassId(String name) {
        List<Long> ids = jdbcTemplate.queryForList(
                "select id from teaching_class where name = ? order by id limit 1", Long.class, name);
        if (ids.isEmpty()) {
            throw new IllegalStateException("演示数据依赖的教学班不存在：" + name);
        }
        return ids.get(0);
    }

    private long insertSingle(String title, String answer, List<String> optionTexts,
                              String difficulty, String knowledgePoint, double score, long createdBy) {
        long id = insertQuestionRow("SINGLE_CHOICE", title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, null, createdBy);
        insertOptions(id, optionTexts);
        return id;
    }

    private long insertMultiple(String title, String answer, List<String> optionTexts,
                                String difficulty, String knowledgePoint, double score, long createdBy) {
        long id = insertQuestionRow("MULTIPLE_CHOICE", title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, null, createdBy);
        insertOptions(id, optionTexts);
        return id;
    }

    private long insertNonChoice(String type, String title, String answer, String difficulty,
                                 String knowledgePoint, double score, String language, long createdBy) {
        return insertQuestionRow(type, title, difficulty, knowledgePoint,
                BigDecimal.valueOf(score), answer, language, createdBy);
    }

    private long insertQuestionRow(String type, String title, String difficulty, String knowledgePoint,
                                   BigDecimal score, String standardAnswer, String language, long createdBy) {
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
            ps.setLong(8, createdBy);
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

    private long insertAssessment(long teacherId, long teachingClassId, String title, String type,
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

    private long newSubmission(long assessmentId, long studentId, String status,
                               OffsetDateTime startedAt, OffsetDateTime submittedAt,
                               int version, String requestId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    insert into submission (assessment_id, student_id, status, started_at, submitted_at,
                                            version, objective_score, judge_score, subjective_score, total_score,
                                            submit_request_id, created_at, updated_at)
                    values (?, ?, ?, ?, ?, ?, 0, 0, 0, 0, ?, now(), now())
                    """, new String[]{"id"});
            ps.setLong(1, assessmentId);
            ps.setLong(2, studentId);
            ps.setString(3, status);
            ps.setObject(4, startedAt);
            ps.setObject(5, submittedAt);
            ps.setInt(6, version);
            ps.setString(7, requestId);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("演示提交创建失败");
        }
        return key.longValue();
    }

    private long subId(long assessmentId, long studentId) {
        Long id = jdbcTemplate.queryForObject(
                "select id from submission where assessment_id = ? and student_id = ?",
                Long.class, assessmentId, studentId);
        return id == null ? 0L : id;
    }

    private void saveRawAnswer(long submissionId, long questionId, String text) {
        jdbcTemplate.update("""
                insert into answer (submission_id, question_id, answer, graded, updated_at)
                values (?, ?, ?, false, now())
                on conflict (submission_id, question_id) do update
                set answer = excluded.answer, graded = false, score = null, correct = null,
                    feedback = null, updated_at = now()
                """, submissionId, questionId, text);
    }

    private void gradeObjectiveAll(long submissionId, long assessmentId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select q.id, q.type, q.standard_answer, aq.score as max_score, a.answer, a.graded
                from assessment_question aq
                join question q on q.id = aq.question_id
                left join answer a on a.submission_id = ? and a.question_id = aq.question_id
                where aq.assessment_id = ?
                  and q.type in ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_BLANK')
                order by aq.sort_order
                """, submissionId, assessmentId);
        for (Map<String, Object> row : rows) {
            if (Boolean.TRUE.equals(row.get("graded"))) {
                continue;
            }
            String type = String.valueOf(row.get("type"));
            String standard = row.get("standard_answer") == null ? "" : String.valueOf(row.get("standard_answer"));
            String answer = row.get("answer") == null ? "" : String.valueOf(row.get("answer"));
            BigDecimal maxScore = (BigDecimal) row.get("max_score");
            GradingResult result = gradingStrategyRegistry.grade(type, standard, answer, maxScore);
            jdbcTemplate.update("""
                    insert into answer (submission_id, question_id, answer, score, correct, feedback, graded, updated_at)
                    values (?, ?, ?, ?, ?, ?, true, now())
                    on conflict (submission_id, question_id) do update
                    set answer = excluded.answer, score = excluded.score, correct = excluded.correct,
                        feedback = excluded.feedback, graded = true, updated_at = now()
                    """, submissionId, row.get("id"), answer, result.score(), result.correct(), result.feedback());
        }
    }

    private void saveProgramming(long submissionId, long assessmentId, long questionId, String code,
                                 OffsetDateTime finishedAt) {
        Map<String, Object> row = jdbcTemplate.queryForMap("""
                select aq.score as max_score, q.programming_language
                from assessment_question aq
                join question q on q.id = aq.question_id
                where aq.assessment_id = ? and aq.question_id = ?
                """, assessmentId, questionId);
        BigDecimal maxScore = (BigDecimal) row.get("max_score");
        String language = (String) row.get("programming_language");
        JudgeResult result = judgeAdapter.judge(new JudgeRequest(code, language, questionId));
        BigDecimal score = result.accepted() ? maxScore : BigDecimal.ZERO;
        jdbcTemplate.update("""
                insert into judge_task (submission_id, question_id, code, language, status, verdict,
                                        passed_cases, total_cases, message, attempts, created_at, finished_at)
                values (?, ?, ?, ?, 'DONE', ?, ?, ?, ?, 1, ?, ?)
                """, submissionId, questionId, code, language, result.verdict(),
                result.passedCases(), result.totalCases(), result.message(),
                finishedAt.minusMinutes(2), finishedAt);
        jdbcTemplate.update("""
                insert into answer (submission_id, question_id, answer, score, correct, feedback, graded, updated_at)
                values (?, ?, ?, ?, ?, ?, true, now())
                on conflict (submission_id, question_id) do update
                set answer = excluded.answer, score = excluded.score, correct = excluded.correct,
                    feedback = excluded.feedback, graded = true, updated_at = now()
                """, submissionId, questionId, code, score, result.accepted(),
                result.verdict() + "：" + result.message());
    }

    private void gradeShort(long submissionId, long questionId, BigDecimal score, String feedback) {
        jdbcTemplate.update("""
                insert into answer (submission_id, question_id, answer, score, feedback, graded, updated_at)
                values (?, ?, null, ?, ?, true, now())
                on conflict (submission_id, question_id) do update
                set score = excluded.score, feedback = excluded.feedback, graded = true,
                    correct = null, updated_at = now()
                """, submissionId, questionId, score, feedback);
    }

    private void adjustAnswerScore(long submissionId, long questionId, BigDecimal score, String feedback) {
        jdbcTemplate.update("""
                update answer set score = ?, feedback = ?, graded = true, correct = null, updated_at = now()
                where submission_id = ? and question_id = ?
                """, score, feedback, submissionId, questionId);
    }

    /**
     * 按现有判分字段汇总三类得分并更新提交状态：
     * 客观题 → objective_score，编程题 → judge_score，简答题 → subjective_score。
     */
    private void finalizeScores(long submissionId, String status) {
        Map<String, Object> sums = jdbcTemplate.queryForMap("""
                select
                    coalesce(sum(case when q.type in ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_BLANK')
                                      then a.score end), 0) as objective,
                    coalesce(sum(case when q.type = 'PROGRAMMING' then a.score end), 0) as judge,
                    coalesce(sum(case when q.type = 'SHORT_ANSWER' then a.score end), 0) as subjective
                from answer a
                join question q on q.id = a.question_id
                where a.submission_id = ? and a.graded = true
                """, submissionId);
        BigDecimal objective = (BigDecimal) sums.get("objective");
        BigDecimal judge = (BigDecimal) sums.get("judge");
        BigDecimal subjective = (BigDecimal) sums.get("subjective");
        BigDecimal total = objective.add(judge).add(subjective);
        jdbcTemplate.update("""
                update submission
                set objective_score = ?, judge_score = ?, subjective_score = ?, total_score = ?,
                    status = ?, updated_at = now()
                where id = ?
                """, objective, judge, subjective, total, status, submissionId);
    }

    // ===================== 提交构建方法 =====================

    private long objectiveSubmission(long assessmentId, long studentId, Map<Long, String> answers,
                                     OffsetDateTime submittedAt, String status) {
        long sid = newSubmission(assessmentId, studentId, status, submittedAt.minusMinutes(25), submittedAt,
                1, "seed-" + assessmentId + "-" + studentId);
        answers.forEach((qid, text) -> saveRawAnswer(sid, qid, text));
        gradeObjectiveAll(sid, assessmentId);
        finalizeScores(sid, status);
        return sid;
    }

    private long pendingShortSubmission(long assessmentId, long studentId, Map<Long, String> answers,
                                        long shortQuestionId, String shortText, OffsetDateTime submittedAt) {
        long sid = newSubmission(assessmentId, studentId, "SUBMITTED", submittedAt.minusMinutes(25), submittedAt,
                1, "seed-" + assessmentId + "-" + studentId);
        answers.forEach((qid, text) -> saveRawAnswer(sid, qid, text));
        if (shortText != null && !shortText.isBlank()) {
            saveRawAnswer(sid, shortQuestionId, shortText);
        }
        gradeObjectiveAll(sid, assessmentId);
        finalizeScores(sid, "SUBMITTED");
        return sid;
    }

    private long gradedWithShortSubmission(long assessmentId, long studentId, Map<Long, String> answers,
                                           long shortQuestionId, String shortText, BigDecimal shortScore,
                                           String feedback, OffsetDateTime submittedAt) {
        long sid = newSubmission(assessmentId, studentId, "GRADED", submittedAt.minusMinutes(25), submittedAt,
                1, "seed-" + assessmentId + "-" + studentId);
        answers.forEach((qid, text) -> saveRawAnswer(sid, qid, text));
        if (shortText != null && !shortText.isBlank()) {
            saveRawAnswer(sid, shortQuestionId, shortText);
        }
        gradeObjectiveAll(sid, assessmentId);
        gradeShort(sid, shortQuestionId, shortScore, feedback);
        finalizeScores(sid, "GRADED");
        return sid;
    }

    private long gradedProgrammingSubmission(long assessmentId, long studentId, Map<Long, String> answers,
                                             Map<Long, String> programCodes, OffsetDateTime submittedAt) {
        long sid = newSubmission(assessmentId, studentId, "GRADED", submittedAt.minusMinutes(45), submittedAt,
                1, "seed-" + assessmentId + "-" + studentId);
        answers.forEach((qid, text) -> saveRawAnswer(sid, qid, text));
        gradeObjectiveAll(sid, assessmentId);
        programCodes.forEach((qid, code) -> saveProgramming(sid, assessmentId, qid, code, submittedAt));
        finalizeScores(sid, "GRADED");
        return sid;
    }

    // ===================== 申诉与通知 =====================

    private void addPendingAppeal(long assessmentId, long studentId, String reason, OffsetDateTime createdAt) {
        long sid = subId(assessmentId, studentId);
        jdbcTemplate.update("""
                insert into grade_appeal (submission_id, student_id, reason, status, created_at)
                values (?, ?, ?, 'PENDING', ?)
                """, sid, studentId, reason, createdAt);
    }

    private void addHandledAppeal(long assessmentId, long studentId, String reason, String status,
                                  String comment, long handledBy, OffsetDateTime createdAt, OffsetDateTime handledAt) {
        long sid = subId(assessmentId, studentId);
        jdbcTemplate.update("""
                insert into grade_appeal (submission_id, student_id, reason, status, handle_comment,
                                          handled_by, created_at, handled_at)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """, sid, studentId, reason, status, comment, handledBy, createdAt, handledAt);
    }

    private void sendNotification(long userId, String type, String title, String content,
                                  boolean read, OffsetDateTime createdAt) {
        jdbcTemplate.update("""
                insert into notification (user_id, type, title, content, read_flag, created_at)
                values (?, ?, ?, ?, ?, ?)
                """, userId, type, title, content, read, createdAt);
    }

    private BigDecimal scoreOf(long assessmentId, long studentId) {
        return jdbcTemplate.queryForObject("""
                select total_score from submission where assessment_id = ? and student_id = ?
                """, BigDecimal.class, assessmentId, studentId);
    }

    private String fmt(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private void notifyGradePublished(long assessmentId, String title, BigDecimal fullScore,
                                      long[] students, OffsetDateTime baseTime, boolean read) {
        int i = 0;
        for (long sid : students) {
            BigDecimal score = scoreOf(assessmentId, sid);
            sendNotification(sid, "GRADE_PUBLISHED", "成绩已发布：" + title,
                    "你的《" + title + "》成绩为 " + fmt(score) + " / " + fmt(fullScore) + "。",
                    read, baseTime.plusMinutes(i++));
        }
    }

    private void notifyAssessmentPublished(long[] students, String label, String title,
                                           String window, OffsetDateTime createdAt) {
        for (long sid : students) {
            sendNotification(sid, "ASSESSMENT_PUBLISHED", "新" + label + "发布：" + title,
                    "《" + title + "》已发布，" + window + "，请按时完成。", false, createdAt);
        }
    }
}
