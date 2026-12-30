package com.campuswork.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.campuswork.identity.repository.SysUserRepository;

/**
 * 首次启动时写入演示账号（统一初始密码 123456）、教学班与选课关系。
 * 依赖 V2 迁移写入的角色、专业、班级、学期、课程字典数据。
 * 账号规模：1 超管 + 1 教务 + 4 教师 + 24 学生（6 个行政班每班 4 人，覆盖 4 个专业）。
 */
@Component
@Order(1)
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String DEMO_PASSWORD = "123456";

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private final SysUserRepository userRepository;

    public DemoDataInitializer(JdbcTemplate jdbcTemplate,
                               PasswordEncoder passwordEncoder,
                               SysUserRepository userRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        String passwordHash = passwordEncoder.encode(DEMO_PASSWORD);

        long adminId = createUser("admin", passwordHash, "系统管理员", null, null, null);
        long eduAdminId = createUser("jiaowu", passwordHash, "教务管理员", null, null, null);
        long teacher1Id = createUser("teacher1", passwordHash, "张明", null, null, null);
        long teacher2Id = createUser("teacher2", passwordHash, "李华", null, null, null);
        long teacher3Id = createUser("teacher3", passwordHash, "王芳", null, null, null);
        long teacher4Id = createUser("teacher4", passwordHash, "赵强", null, null, null);

        assignRole(adminId, "SUPER_ADMIN");
        assignRole(eduAdminId, "EDU_ADMIN");
        assignRole(teacher1Id, "TEACHER");
        assignRole(teacher2Id, "TEACHER");
        assignRole(teacher3Id, "TEACHER");
        assignRole(teacher4Id, "TEACHER");

        long[] s = new long[25];
        s[1] = createStudent("student1", passwordHash, "王小明", "计科2301", "2023010101");
        s[2] = createStudent("student2", passwordHash, "李思思", "计科2301", "2023010102");
        s[3] = createStudent("student3", passwordHash, "张伟", "计科2301", "2023010103");
        s[4] = createStudent("student4", passwordHash, "刘洋", "计科2302", "2023010201");
        s[5] = createStudent("student5", passwordHash, "陈静", "计科2302", "2023010202");
        s[6] = createStudent("student6", passwordHash, "赵磊", "软工2301", "2023020101");
        s[7] = createStudent("student7", passwordHash, "孙悦", "软工2301", "2023020102");
        s[8] = createStudent("student8", passwordHash, "周涛", "数据2301", "2023030101");
        s[9] = createStudent("student9", passwordHash, "赵敏", "计科2301", "2023010104");
        s[10] = createStudent("student10", passwordHash, "杨帆", "计科2302", "2023010203");
        s[11] = createStudent("student11", passwordHash, "吴迪", "计科2302", "2023010204");
        s[12] = createStudent("student12", passwordHash, "郑爽", "软工2301", "2023020103");
        s[13] = createStudent("student13", passwordHash, "冯雪", "软工2301", "2023020104");
        s[14] = createStudent("student14", passwordHash, "陈晨", "软工2302", "2023020201");
        s[15] = createStudent("student15", passwordHash, "林晓", "软工2302", "2023020202");
        s[16] = createStudent("student16", passwordHash, "黄磊", "软工2302", "2023020203");
        s[17] = createStudent("student17", passwordHash, "何美", "软工2302", "2023020204");
        s[18] = createStudent("student18", passwordHash, "马超", "数据2301", "2023030102");
        s[19] = createStudent("student19", passwordHash, "朱琳", "数据2301", "2023030103");
        s[20] = createStudent("student20", passwordHash, "秦岚", "数据2301", "2023030104");
        s[21] = createStudent("student21", passwordHash, "唐宁", "智能2301", "2023040101");
        s[22] = createStudent("student22", passwordHash, "许阳", "智能2301", "2023040102");
        s[23] = createStudent("student23", passwordHash, "苏晴", "智能2301", "2023040103");
        s[24] = createStudent("student24", passwordHash, "韩磊", "智能2301", "2023040104");

        Long semesterId = jdbcTemplate.queryForObject(
                "select id from semester where active = true limit 1", Long.class);
        Long prevSemesterId = jdbcTemplate.queryForObject(
                "select id from semester where name = '2025-2026学年第二学期'", Long.class);

        long dsClassId = createTeachingClass("数据结构 A 班", "数据结构", semesterId, teacher1Id);
        long osClassId = createTeachingClass("操作系统 A 班", "操作系统", semesterId, teacher1Id);
        long netClassId = createTeachingClass("计算机网络 A 班", "计算机网络", semesterId, teacher2Id);
        long dbClassId = createTeachingClass("数据库原理 A 班", "数据库原理", semesterId, teacher2Id);
        long javaClassId = createTeachingClass("Java程序设计 A 班", "Java程序设计", semesterId, teacher3Id);
        long algoClassId = createTeachingClass("算法设计与分析 A 班", "算法设计与分析", semesterId, teacher3Id);
        long aiClassId = createTeachingClass("人工智能导论 A 班", "人工智能导论", semesterId, teacher4Id);
        long mlClassId = createTeachingClass("机器学习基础 A 班", "机器学习基础", semesterId, teacher4Id);
        long osBClassId = createTeachingClass("操作系统 B 班", "操作系统", prevSemesterId, teacher1Id);
        long netBClassId = createTeachingClass("计算机网络 B 班", "计算机网络", prevSemesterId, teacher2Id);

        enroll(dsClassId, s[1], s[2], s[3], s[4], s[5], s[9], s[10]);
        enroll(osClassId, s[1], s[2], s[6], s[7], s[9]);
        enroll(netClassId, s[4], s[6], s[7], s[8], s[10], s[11]);
        enroll(dbClassId, s[3], s[5], s[8], s[9], s[10], s[11]);
        enroll(javaClassId, s[1], s[4], s[6], s[9], s[10], s[12], s[14], s[15]);
        enroll(algoClassId, s[2], s[3], s[5], s[7], s[11], s[13], s[16], s[17]);
        enroll(aiClassId, s[8], s[18], s[19], s[20], s[21], s[22], s[23], s[24]);
        enroll(mlClassId, s[18], s[19], s[20], s[21], s[22], s[23], s[24]);
        enroll(osBClassId, s[1], s[2], s[3], s[4], s[5], s[6]);
        enroll(netBClassId, s[4], s[6], s[7], s[8], s[9], s[10]);

        Long enrollmentCount = jdbcTemplate.queryForObject("select count(*) from enrollment", Long.class);
        log.info("演示数据初始化完成：30 个账号（密码 {}），10 个教学班，{} 条选课记录", DEMO_PASSWORD, enrollmentCount);
    }

    private long createUser(String username, String passwordHash, String realName,
                            String studentNo, Long majorId, Long classId) {
        jdbcTemplate.update(
                "insert into sys_user (username, password_hash, real_name, student_no, major_id, class_id) "
                        + "values (?, ?, ?, ?, ?, ?)",
                username, passwordHash, realName, studentNo, majorId, classId);
        Long id = jdbcTemplate.queryForObject(
                "select id from sys_user where username = ?", Long.class, username);
        return id == null ? 0L : id;
    }

    private long createStudent(String username, String passwordHash, String realName,
                               String className, String studentNo) {
        Long classId = jdbcTemplate.queryForObject(
                "select id from class_group where name = ?", Long.class, className);
        Long majorId = jdbcTemplate.queryForObject(
                "select major_id from class_group where id = ?", Long.class, classId);
        long userId = createUser(username, passwordHash, realName, studentNo, majorId, classId);
        assignRole(userId, "STUDENT");
        return userId;
    }

    private void assignRole(long userId, String roleCode) {
        jdbcTemplate.update(
                "insert into sys_user_role (user_id, role_id) "
                        + "select ?, id from sys_role where code = ?",
                userId, roleCode);
    }

    private long createTeachingClass(String name, String courseName, Long semesterId, long teacherId) {
        jdbcTemplate.update(
                "insert into teaching_class (course_id, semester_id, teacher_id, name) "
                        + "values ((select id from course where name = ?), ?, ?, ?)",
                courseName, semesterId, teacherId, name);
        Long id = jdbcTemplate.queryForObject(
                "select id from teaching_class where name = ? and semester_id = ?",
                Long.class, name, semesterId);
        return id == null ? 0L : id;
    }

    private void enroll(long teachingClassId, long... studentIds) {
        for (long studentId : studentIds) {
            jdbcTemplate.update(
                    "insert into enrollment (teaching_class_id, student_id) values (?, ?) "
                            + "on conflict (teaching_class_id, student_id) do nothing",
                    teachingClassId, studentId);
        }
    }
}
