-- =====================================================================
-- 阶段 P1 基础表结构：身份权限、组织架构、课程与教学班
-- 说明：题库、作业/考试、作答、判分、通知等表将在对应阶段通过新迁移脚本追加
-- =====================================================================

-- 角色
create table sys_role
(
    id   bigserial primary key,
    code varchar(32) not null unique,
    name varchar(64) not null
);

-- 专业
create table major
(
    id   bigserial primary key,
    code varchar(32) not null unique,
    name varchar(64) not null
);

-- 行政班级
create table class_group
(
    id       bigserial primary key,
    name     varchar(64) not null,
    grade    integer     not null,
    major_id bigint      not null references major (id),
    constraint uk_class_group unique (name, major_id)
);

-- 用户
create table sys_user
(
    id            bigserial primary key,
    username      varchar(64)  not null unique,
    password_hash varchar(100) not null,
    real_name     varchar(64)  not null,
    email         varchar(128),
    phone         varchar(32),
    enabled       boolean      not null default true,
    student_no    varchar(32) unique,
    major_id      bigint references major (id),
    class_id      bigint references class_group (id),
    created_at    timestamptz  not null default now()
);

-- 用户-角色
create table sys_user_role
(
    user_id bigint not null references sys_user (id) on delete cascade,
    role_id bigint not null references sys_role (id) on delete cascade,
    primary key (user_id, role_id)
);

-- 学期
create table semester
(
    id         bigserial primary key,
    name       varchar(64) not null unique,
    start_date date        not null,
    end_date   date        not null,
    active     boolean     not null default false
);

-- 课程
create table course
(
    id          bigserial primary key,
    code        varchar(32)  not null unique,
    name        varchar(128) not null,
    credits     numeric(3, 1) not null default 0,
    description text,
    created_at  timestamptz  not null default now()
);

-- 教学班
create table teaching_class
(
    id          bigserial primary key,
    course_id   bigint      not null references course (id),
    semester_id bigint      not null references semester (id),
    teacher_id  bigint      not null references sys_user (id),
    name        varchar(64) not null,
    created_at  timestamptz not null default now(),
    constraint uk_teaching_class unique (name, semester_id)
);

-- 选课关系
create table enrollment
(
    id                bigserial primary key,
    teaching_class_id bigint      not null references teaching_class (id) on delete cascade,
    student_id        bigint      not null references sys_user (id) on delete cascade,
    enrolled_at       timestamptz not null default now(),
    constraint uk_enrollment unique (teaching_class_id, student_id)
);

create index idx_class_group_major on class_group (major_id);
create index idx_sys_user_class on sys_user (class_id);
create index idx_teaching_class_teacher on teaching_class (teacher_id);
create index idx_teaching_class_semester on teaching_class (semester_id);
create index idx_enrollment_student on enrollment (student_id);
