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

        assignRole(adminId, "SUPER_ADMIN");
        assignRole(eduAdminId, "EDU_ADMIN");
        assignRole(teacher1Id, "TEACHER");
        assignRole(teacher2Id, "TEACHER");

        long student1 = createStudent("student1", passwordHash, "王小明", "计科2301", "2023010101");
        long student2 = createStudent("student2", passwordHash, "李思思", "计科2301", "2023010102");
        long student3 = createStudent("student3", passwordHash, "张伟", "计科2301", "2023010103");
        long student4 = createStudent("student4", passwordHash, "刘洋", "计科2302", "2023010201");
        long student5 = createStudent("student5", passwordHash, "陈静", "计科2302", "2023010202");
        long student6 = createStudent("student6", passwordHash, "赵磊", "软工2301", "2023020101");
        long student7 = createStudent("student7", passwordHash, "孙悦", "软工2301", "2023020102");
        long student8 = createStudent("student8", passwordHash, "周涛", "数据2301", "2023030101");

        Long semesterId = jdbcTemplate.queryForObject(
                "select id from semester where active = true limit 1", Long.class);

        long dsClassId = createTeachingClass("数据结构 A 班", "数据结构", semesterId, teacher1Id);
        long osClassId = createTeachingClass("操作系统 A 班", "操作系统", semesterId, teacher1Id);
        long netClassId = createTeachingClass("计算机网络 A 班", "计算机网络", semesterId, teacher2Id);
        long dbClassId = createTeachingClass("数据库原理 A 班", "数据库原理", semesterId, teacher2Id);

        enroll(dsClassId, student1, student2, student3, student4, student5);
        enroll(osClassId, student1, student2, student6);
        enroll(netClassId, student4, student6, student7, student8);
        enroll(dbClassId, student3, student5, student8);

        log.info("演示数据初始化完成：12 个账号（密码 {}），4 个教学班，若干选课记录", DEMO_PASSWORD);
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
