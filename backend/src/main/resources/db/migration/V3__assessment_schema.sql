-- =====================================================================
-- 阶段 P2~P4 业务表：题库、作业/考试、作答、判题、成绩申诉、通知
-- =====================================================================

-- 题目（题库）
create table question
(
    id                   bigserial primary key,
    type                 varchar(32)  not null,
    title                text         not null,
    difficulty           varchar(16)  not null default 'MEDIUM',
    knowledge_point      varchar(128),
    default_score        numeric(5, 1) not null default 5,
    standard_answer      text,
    programming_language varchar(32),
    created_by           bigint       not null references sys_user (id),
    enabled              boolean      not null default true,
    created_at           timestamptz  not null default now(),
    updated_at           timestamptz  not null default now()
);
create index idx_question_type on question (type);
create index idx_question_created_by on question (created_by);

-- 选择题选项
create table question_option
(
    id          bigserial primary key,
    question_id bigint      not null references question (id) on delete cascade,
    option_key  varchar(8)  not null,
    content     text        not null,
    sort_order  integer     not null default 0,
    constraint uk_question_option unique (question_id, option_key)
);

-- 作业 / 考试
create table assessment
(
    id                bigserial primary key,
    title             varchar(200)   not null,
    type              varchar(16)    not null,
    teaching_class_id bigint         not null references teaching_class (id),
    created_by        bigint         not null references sys_user (id),
    status            varchar(16)    not null default 'DRAFT',
    start_time        timestamptz    not null,
    end_time          timestamptz    not null,
    duration_minutes  integer        not null default 60,
    total_score       numeric(6, 1)  not null default 100,
    description       text,
    published_at      timestamptz,
    created_at        timestamptz    not null default now(),
    updated_at        timestamptz    not null default now()
);
create index idx_assessment_teaching_class on assessment (teaching_class_id);
create index idx_assessment_created_by on assessment (created_by);
create index idx_assessment_status on assessment (status);

-- 试卷题目
create table assessment_question
(
    id            bigserial primary key,
    assessment_id bigint         not null references assessment (id) on delete cascade,
    question_id   bigint         not null references question (id),
    score         numeric(5, 1)  not null,
    sort_order    integer        not null default 0,
    constraint uk_assessment_question unique (assessment_id, question_id)
);

-- 作答记录（同一学生同一试卷仅一份）
create table submission
(
    id                bigserial primary key,
    assessment_id     bigint         not null references assessment (id) on delete cascade,
    student_id        bigint         not null references sys_user (id),
    status            varchar(16)    not null default 'IN_PROGRESS',
    started_at        timestamptz    not null default now(),
    submitted_at      timestamptz,
    version           integer        not null default 0,
    objective_score   numeric(6, 1)  not null default 0,
    judge_score       numeric(6, 1)  not null default 0,
    subjective_score  numeric(6, 1)  not null default 0,
    total_score       numeric(6, 1)  not null default 0,
    submit_request_id varchar(64),
    created_at        timestamptz    not null default now(),
    updated_at        timestamptz    not null default now(),
    constraint uk_submission unique (assessment_id, student_id)
);
create index idx_submission_student on submission (student_id);
create index idx_submission_status on submission (status);

-- 每题作答明细
create table answer
(
    id            bigserial primary key,
    submission_id bigint         not null references submission (id) on delete cascade,
    question_id   bigint         not null references question (id),
    answer        text,
    score         numeric(5, 1),
    correct       boolean,
    feedback      text,
    graded        boolean        not null default false,
    updated_at    timestamptz    not null default now(),
    constraint uk_answer unique (submission_id, question_id)
);
create index idx_answer_submission on answer (submission_id);

-- 编程题评测任务（数据库队列：生产者 = 交卷接口，消费者 = JudgeWorker）
create table judge_task
(
    id            bigserial primary key,
    submission_id bigint      not null references submission (id) on delete cascade,
    question_id   bigint      not null references question (id),
    code          text        not null,
    language      varchar(32),
    status        varchar(16) not null default 'PENDING',
    verdict       varchar(32),
    passed_cases  integer,
    total_cases   integer,
    message       text,
    attempts      integer     not null default 0,
    created_at    timestamptz not null default now(),
    finished_at   timestamptz,
    constraint uk_judge_task unique (submission_id, question_id)
);
create index idx_judge_task_status on judge_task (status);

-- 成绩申诉
create table grade_appeal
(
    id             bigserial primary key,
    submission_id  bigint      not null references submission (id) on delete cascade,
    student_id     bigint      not null references sys_user (id),
    reason         text        not null,
    status         varchar(16) not null default 'PENDING',
    handle_comment text,
    handled_by     bigint references sys_user (id),
    created_at     timestamptz not null default now(),
    handled_at     timestamptz
);
create index idx_grade_appeal_student on grade_appeal (student_id);
create index idx_grade_appeal_status on grade_appeal (status);

-- 站内通知
create table notification
(
    id         bigserial primary key,
    user_id    bigint       not null references sys_user (id) on delete cascade,
    title      varchar(200) not null,
    content    text,
    type       varchar(32)  not null default 'SYSTEM',
    read_flag  boolean      not null default false,
    created_at timestamptz  not null default now()
);
create index idx_notification_user on notification (user_id, read_flag);
