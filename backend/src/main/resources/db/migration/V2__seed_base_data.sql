-- 基础字典与演示数据（用户、教学班、选课由 DemoDataInitializer 在首次启动时写入）

insert into sys_role (code, name)
values ('SUPER_ADMIN', '超级管理员'),
       ('EDU_ADMIN', '教务管理员'),
       ('TEACHER', '教师'),
       ('STUDENT', '学生');

insert into semester (name, start_date, end_date, active)
values ('2025-2026学年第一学期', '2025-09-01', '2026-01-20', true),
       ('2025-2026学年第二学期', '2026-02-23', '2026-07-10', false),
       ('2026-2027学年第一学期', '2026-09-01', '2027-01-20', false);

insert into major (code, name)
values ('CS', '计算机科学与技术'),
       ('SE', '软件工程'),
       ('DS', '数据科学与大数据技术'),
       ('AI', '人工智能');

insert into class_group (name, grade, major_id)
values ('计科2301', 2023, (select id from major where code = 'CS')),
       ('计科2302', 2023, (select id from major where code = 'CS')),
       ('软工2301', 2023, (select id from major where code = 'SE')),
       ('软工2302', 2023, (select id from major where code = 'SE')),
       ('数据2301', 2023, (select id from major where code = 'DS')),
       ('智能2301', 2023, (select id from major where code = 'AI'));

insert into course (code, name, credits, description)
values ('CS101', '数据结构', 4.0, '线性表、树、图、查找与排序'),
       ('CS102', '操作系统', 4.0, '进程、线程、内存管理与文件系统'),
       ('CS103', '计算机网络', 3.0, 'TCP/IP 协议栈与网络编程基础'),
       ('CS104', '数据库原理', 3.0, '关系模型、SQL、事务与索引'),
       ('CS105', 'Java程序设计', 3.0, '面向对象与 Java 核心 API'),
       ('CS106', '算法设计与分析', 3.0, '分治、动态规划、贪心与图算法'),
       ('CS107', '人工智能导论', 2.0, '搜索、知识表示与机器学习概览'),
       ('CS108', '机器学习基础', 3.0, '监督学习、模型评估与调优');
