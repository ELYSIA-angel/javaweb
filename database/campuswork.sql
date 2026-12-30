-- ============================================================
-- 计算机学科在线作业系统 · 数据库备份（含全量演示数据）
-- 数据库: PostgreSQL 16, 库名 campuswork, 用户 campuswork
-- 导出方式: pg_dump --no-owner --no-privileges --clean --if-exists
-- 导出时间: 2026-12-30
-- 内容: 表结构(含 Flyway V1~V4 迁移记录) + 完整演示数据
--       30 账号(4 角色) / 4 专业 / 6 班级 / 8 课程 / 10 教学班 / 67 选课
--       36 道题 / 14 份作业考试(7 种状态) / 51 份提交 / 209 条作答
--       16 条判题任务 / 8 条申诉 / 71 条通知 / 5 个文件
-- 恢复方式(在项目根目录执行):
--   docker exec -i campuswork-postgres-1 psql -U campuswork -d campuswork < database/campuswork.sql
-- 说明: 系统首次启动会自动执行 Flyway V1~V4 建表并写入演示种子数据,
--       本文件为当前运行库的完整快照, 可直接还原。
-- ============================================================
--
-- PostgreSQL database dump
--

\restrict swRkhJqEQYwrL1THQJKPBXyaAkCz8TZogzqnb6T67GwVIqJprBE7oPR6bGB1Zsc

-- Dumped from database version 16.16
-- Dumped by pg_dump version 16.16

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

ALTER TABLE IF EXISTS ONLY public.teaching_class DROP CONSTRAINT IF EXISTS teaching_class_teacher_id_fkey;
ALTER TABLE IF EXISTS ONLY public.teaching_class DROP CONSTRAINT IF EXISTS teaching_class_semester_id_fkey;
ALTER TABLE IF EXISTS ONLY public.teaching_class DROP CONSTRAINT IF EXISTS teaching_class_course_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sys_user_role DROP CONSTRAINT IF EXISTS sys_user_role_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sys_user_role DROP CONSTRAINT IF EXISTS sys_user_role_role_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sys_user DROP CONSTRAINT IF EXISTS sys_user_major_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sys_user DROP CONSTRAINT IF EXISTS sys_user_class_id_fkey;
ALTER TABLE IF EXISTS ONLY public.submission DROP CONSTRAINT IF EXISTS submission_student_id_fkey;
ALTER TABLE IF EXISTS ONLY public.submission DROP CONSTRAINT IF EXISTS submission_assessment_id_fkey;
ALTER TABLE IF EXISTS ONLY public.question_option DROP CONSTRAINT IF EXISTS question_option_question_id_fkey;
ALTER TABLE IF EXISTS ONLY public.question DROP CONSTRAINT IF EXISTS question_created_by_fkey;
ALTER TABLE IF EXISTS ONLY public.notification DROP CONSTRAINT IF EXISTS notification_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.judge_task DROP CONSTRAINT IF EXISTS judge_task_submission_id_fkey;
ALTER TABLE IF EXISTS ONLY public.judge_task DROP CONSTRAINT IF EXISTS judge_task_question_id_fkey;
ALTER TABLE IF EXISTS ONLY public.grade_appeal DROP CONSTRAINT IF EXISTS grade_appeal_submission_id_fkey;
ALTER TABLE IF EXISTS ONLY public.grade_appeal DROP CONSTRAINT IF EXISTS grade_appeal_student_id_fkey;
ALTER TABLE IF EXISTS ONLY public.grade_appeal DROP CONSTRAINT IF EXISTS grade_appeal_handled_by_fkey;
ALTER TABLE IF EXISTS ONLY public.file_asset DROP CONSTRAINT IF EXISTS file_asset_uploaded_by_fkey;
ALTER TABLE IF EXISTS ONLY public.enrollment DROP CONSTRAINT IF EXISTS enrollment_teaching_class_id_fkey;
ALTER TABLE IF EXISTS ONLY public.enrollment DROP CONSTRAINT IF EXISTS enrollment_student_id_fkey;
ALTER TABLE IF EXISTS ONLY public.class_group DROP CONSTRAINT IF EXISTS class_group_major_id_fkey;
ALTER TABLE IF EXISTS ONLY public.assessment DROP CONSTRAINT IF EXISTS assessment_teaching_class_id_fkey;
ALTER TABLE IF EXISTS ONLY public.assessment_question DROP CONSTRAINT IF EXISTS assessment_question_question_id_fkey;
ALTER TABLE IF EXISTS ONLY public.assessment_question DROP CONSTRAINT IF EXISTS assessment_question_assessment_id_fkey;
ALTER TABLE IF EXISTS ONLY public.assessment DROP CONSTRAINT IF EXISTS assessment_created_by_fkey;
ALTER TABLE IF EXISTS ONLY public.answer DROP CONSTRAINT IF EXISTS answer_submission_id_fkey;
ALTER TABLE IF EXISTS ONLY public.answer DROP CONSTRAINT IF EXISTS answer_question_id_fkey;
DROP INDEX IF EXISTS public.idx_teaching_class_teacher;
DROP INDEX IF EXISTS public.idx_teaching_class_semester;
DROP INDEX IF EXISTS public.idx_sys_user_class;
DROP INDEX IF EXISTS public.idx_submission_student;
DROP INDEX IF EXISTS public.idx_submission_status;
DROP INDEX IF EXISTS public.idx_question_type;
DROP INDEX IF EXISTS public.idx_question_created_by;
DROP INDEX IF EXISTS public.idx_notification_user;
DROP INDEX IF EXISTS public.idx_judge_task_status;
DROP INDEX IF EXISTS public.idx_grade_appeal_student;
DROP INDEX IF EXISTS public.idx_grade_appeal_status;
DROP INDEX IF EXISTS public.idx_file_asset_uploaded_by;
DROP INDEX IF EXISTS public.idx_enrollment_student;
DROP INDEX IF EXISTS public.idx_class_group_major;
DROP INDEX IF EXISTS public.idx_assessment_teaching_class;
DROP INDEX IF EXISTS public.idx_assessment_status;
DROP INDEX IF EXISTS public.idx_assessment_created_by;
DROP INDEX IF EXISTS public.idx_answer_submission;
DROP INDEX IF EXISTS public.flyway_schema_history_s_idx;
ALTER TABLE IF EXISTS ONLY public.teaching_class DROP CONSTRAINT IF EXISTS uk_teaching_class;
ALTER TABLE IF EXISTS ONLY public.submission DROP CONSTRAINT IF EXISTS uk_submission;
ALTER TABLE IF EXISTS ONLY public.question_option DROP CONSTRAINT IF EXISTS uk_question_option;
ALTER TABLE IF EXISTS ONLY public.judge_task DROP CONSTRAINT IF EXISTS uk_judge_task;
ALTER TABLE IF EXISTS ONLY public.enrollment DROP CONSTRAINT IF EXISTS uk_enrollment;
ALTER TABLE IF EXISTS ONLY public.class_group DROP CONSTRAINT IF EXISTS uk_class_group;
ALTER TABLE IF EXISTS ONLY public.assessment_question DROP CONSTRAINT IF EXISTS uk_assessment_question;
ALTER TABLE IF EXISTS ONLY public.answer DROP CONSTRAINT IF EXISTS uk_answer;
ALTER TABLE IF EXISTS ONLY public.teaching_class DROP CONSTRAINT IF EXISTS teaching_class_pkey;
ALTER TABLE IF EXISTS ONLY public.sys_user DROP CONSTRAINT IF EXISTS sys_user_username_key;
ALTER TABLE IF EXISTS ONLY public.sys_user DROP CONSTRAINT IF EXISTS sys_user_student_no_key;
ALTER TABLE IF EXISTS ONLY public.sys_user_role DROP CONSTRAINT IF EXISTS sys_user_role_pkey;
ALTER TABLE IF EXISTS ONLY public.sys_user DROP CONSTRAINT IF EXISTS sys_user_pkey;
ALTER TABLE IF EXISTS ONLY public.sys_role DROP CONSTRAINT IF EXISTS sys_role_pkey;
ALTER TABLE IF EXISTS ONLY public.sys_role DROP CONSTRAINT IF EXISTS sys_role_code_key;
ALTER TABLE IF EXISTS ONLY public.submission DROP CONSTRAINT IF EXISTS submission_pkey;
ALTER TABLE IF EXISTS ONLY public.semester DROP CONSTRAINT IF EXISTS semester_pkey;
ALTER TABLE IF EXISTS ONLY public.semester DROP CONSTRAINT IF EXISTS semester_name_key;
ALTER TABLE IF EXISTS ONLY public.question DROP CONSTRAINT IF EXISTS question_pkey;
ALTER TABLE IF EXISTS ONLY public.question_option DROP CONSTRAINT IF EXISTS question_option_pkey;
ALTER TABLE IF EXISTS ONLY public.notification DROP CONSTRAINT IF EXISTS notification_pkey;
ALTER TABLE IF EXISTS ONLY public.major DROP CONSTRAINT IF EXISTS major_pkey;
ALTER TABLE IF EXISTS ONLY public.major DROP CONSTRAINT IF EXISTS major_code_key;
ALTER TABLE IF EXISTS ONLY public.judge_task DROP CONSTRAINT IF EXISTS judge_task_pkey;
ALTER TABLE IF EXISTS ONLY public.grade_appeal DROP CONSTRAINT IF EXISTS grade_appeal_pkey;
ALTER TABLE IF EXISTS ONLY public.flyway_schema_history DROP CONSTRAINT IF EXISTS flyway_schema_history_pk;
ALTER TABLE IF EXISTS ONLY public.file_asset DROP CONSTRAINT IF EXISTS file_asset_pkey;
ALTER TABLE IF EXISTS ONLY public.enrollment DROP CONSTRAINT IF EXISTS enrollment_pkey;
ALTER TABLE IF EXISTS ONLY public.course DROP CONSTRAINT IF EXISTS course_pkey;
ALTER TABLE IF EXISTS ONLY public.course DROP CONSTRAINT IF EXISTS course_code_key;
ALTER TABLE IF EXISTS ONLY public.class_group DROP CONSTRAINT IF EXISTS class_group_pkey;
ALTER TABLE IF EXISTS ONLY public.assessment_question DROP CONSTRAINT IF EXISTS assessment_question_pkey;
ALTER TABLE IF EXISTS ONLY public.assessment DROP CONSTRAINT IF EXISTS assessment_pkey;
ALTER TABLE IF EXISTS ONLY public.answer DROP CONSTRAINT IF EXISTS answer_pkey;
ALTER TABLE IF EXISTS public.teaching_class ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.sys_user ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.sys_role ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.submission ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.semester ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.question_option ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.question ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.notification ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.major ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.judge_task ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.grade_appeal ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.file_asset ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.enrollment ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.course ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.class_group ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.assessment_question ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.assessment ALTER COLUMN id DROP DEFAULT;
ALTER TABLE IF EXISTS public.answer ALTER COLUMN id DROP DEFAULT;
DROP SEQUENCE IF EXISTS public.teaching_class_id_seq;
DROP TABLE IF EXISTS public.teaching_class;
DROP TABLE IF EXISTS public.sys_user_role;
DROP SEQUENCE IF EXISTS public.sys_user_id_seq;
DROP TABLE IF EXISTS public.sys_user;
DROP SEQUENCE IF EXISTS public.sys_role_id_seq;
DROP TABLE IF EXISTS public.sys_role;
DROP SEQUENCE IF EXISTS public.submission_id_seq;
DROP TABLE IF EXISTS public.submission;
DROP SEQUENCE IF EXISTS public.semester_id_seq;
DROP TABLE IF EXISTS public.semester;
DROP SEQUENCE IF EXISTS public.question_option_id_seq;
DROP TABLE IF EXISTS public.question_option;
DROP SEQUENCE IF EXISTS public.question_id_seq;
DROP TABLE IF EXISTS public.question;
DROP SEQUENCE IF EXISTS public.notification_id_seq;
DROP TABLE IF EXISTS public.notification;
DROP SEQUENCE IF EXISTS public.major_id_seq;
DROP TABLE IF EXISTS public.major;
DROP SEQUENCE IF EXISTS public.judge_task_id_seq;
DROP TABLE IF EXISTS public.judge_task;
DROP SEQUENCE IF EXISTS public.grade_appeal_id_seq;
DROP TABLE IF EXISTS public.grade_appeal;
DROP TABLE IF EXISTS public.flyway_schema_history;
DROP SEQUENCE IF EXISTS public.file_asset_id_seq;
DROP TABLE IF EXISTS public.file_asset;
DROP SEQUENCE IF EXISTS public.enrollment_id_seq;
DROP TABLE IF EXISTS public.enrollment;
DROP SEQUENCE IF EXISTS public.course_id_seq;
DROP TABLE IF EXISTS public.course;
DROP SEQUENCE IF EXISTS public.class_group_id_seq;
DROP TABLE IF EXISTS public.class_group;
DROP SEQUENCE IF EXISTS public.assessment_question_id_seq;
DROP TABLE IF EXISTS public.assessment_question;
DROP SEQUENCE IF EXISTS public.assessment_id_seq;
DROP TABLE IF EXISTS public.assessment;
DROP SEQUENCE IF EXISTS public.answer_id_seq;
DROP TABLE IF EXISTS public.answer;
SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: answer; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.answer (
    id bigint NOT NULL,
    submission_id bigint NOT NULL,
    question_id bigint NOT NULL,
    answer text,
    score numeric(5,1),
    correct boolean,
    feedback text,
    graded boolean DEFAULT false NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: answer_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.answer_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: answer_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.answer_id_seq OWNED BY public.answer.id;


--
-- Name: assessment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.assessment (
    id bigint NOT NULL,
    title character varying(200) NOT NULL,
    type character varying(16) NOT NULL,
    teaching_class_id bigint NOT NULL,
    created_by bigint NOT NULL,
    status character varying(16) DEFAULT 'DRAFT'::character varying NOT NULL,
    start_time timestamp with time zone NOT NULL,
    end_time timestamp with time zone NOT NULL,
    duration_minutes integer DEFAULT 60 NOT NULL,
    total_score numeric(6,1) DEFAULT 100 NOT NULL,
    description text,
    published_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: assessment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.assessment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: assessment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.assessment_id_seq OWNED BY public.assessment.id;


--
-- Name: assessment_question; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.assessment_question (
    id bigint NOT NULL,
    assessment_id bigint NOT NULL,
    question_id bigint NOT NULL,
    score numeric(5,1) NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL
);


--
-- Name: assessment_question_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.assessment_question_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: assessment_question_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.assessment_question_id_seq OWNED BY public.assessment_question.id;


--
-- Name: class_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.class_group (
    id bigint NOT NULL,
    name character varying(64) NOT NULL,
    grade integer NOT NULL,
    major_id bigint NOT NULL
);


--
-- Name: class_group_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.class_group_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: class_group_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.class_group_id_seq OWNED BY public.class_group.id;


--
-- Name: course; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.course (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    name character varying(128) NOT NULL,
    credits numeric(3,1) DEFAULT 0 NOT NULL,
    description text,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: course_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.course_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: course_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.course_id_seq OWNED BY public.course.id;


--
-- Name: enrollment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.enrollment (
    id bigint NOT NULL,
    teaching_class_id bigint NOT NULL,
    student_id bigint NOT NULL,
    enrolled_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: enrollment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.enrollment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: enrollment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.enrollment_id_seq OWNED BY public.enrollment.id;


--
-- Name: file_asset; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.file_asset (
    id bigint NOT NULL,
    original_name character varying(255) NOT NULL,
    stored_name character varying(255) NOT NULL,
    content_type character varying(128),
    size_bytes bigint NOT NULL,
    uploaded_by bigint NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: file_asset_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.file_asset_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: file_asset_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.file_asset_id_seq OWNED BY public.file_asset.id;


--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


--
-- Name: grade_appeal; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.grade_appeal (
    id bigint NOT NULL,
    submission_id bigint NOT NULL,
    student_id bigint NOT NULL,
    reason text NOT NULL,
    status character varying(16) DEFAULT 'PENDING'::character varying NOT NULL,
    handle_comment text,
    handled_by bigint,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    handled_at timestamp with time zone
);


--
-- Name: grade_appeal_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.grade_appeal_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: grade_appeal_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.grade_appeal_id_seq OWNED BY public.grade_appeal.id;


--
-- Name: judge_task; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.judge_task (
    id bigint NOT NULL,
    submission_id bigint NOT NULL,
    question_id bigint NOT NULL,
    code text NOT NULL,
    language character varying(32),
    status character varying(16) DEFAULT 'PENDING'::character varying NOT NULL,
    verdict character varying(32),
    passed_cases integer,
    total_cases integer,
    message text,
    attempts integer DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    finished_at timestamp with time zone
);


--
-- Name: judge_task_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.judge_task_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: judge_task_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.judge_task_id_seq OWNED BY public.judge_task.id;


--
-- Name: major; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.major (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    name character varying(64) NOT NULL
);


--
-- Name: major_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.major_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: major_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.major_id_seq OWNED BY public.major.id;


--
-- Name: notification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notification (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    title character varying(200) NOT NULL,
    content text,
    type character varying(32) DEFAULT 'SYSTEM'::character varying NOT NULL,
    read_flag boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: notification_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.notification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: notification_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.notification_id_seq OWNED BY public.notification.id;


--
-- Name: question; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.question (
    id bigint NOT NULL,
    type character varying(32) NOT NULL,
    title text NOT NULL,
    difficulty character varying(16) DEFAULT 'MEDIUM'::character varying NOT NULL,
    knowledge_point character varying(128),
    default_score numeric(5,1) DEFAULT 5 NOT NULL,
    standard_answer text,
    programming_language character varying(32),
    created_by bigint NOT NULL,
    enabled boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: question_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.question_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: question_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.question_id_seq OWNED BY public.question.id;


--
-- Name: question_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.question_option (
    id bigint NOT NULL,
    question_id bigint NOT NULL,
    option_key character varying(8) NOT NULL,
    content text NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL
);


--
-- Name: question_option_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.question_option_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: question_option_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.question_option_id_seq OWNED BY public.question_option.id;


--
-- Name: semester; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.semester (
    id bigint NOT NULL,
    name character varying(64) NOT NULL,
    start_date date NOT NULL,
    end_date date NOT NULL,
    active boolean DEFAULT false NOT NULL
);


--
-- Name: semester_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.semester_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: semester_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.semester_id_seq OWNED BY public.semester.id;


--
-- Name: submission; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.submission (
    id bigint NOT NULL,
    assessment_id bigint NOT NULL,
    student_id bigint NOT NULL,
    status character varying(16) DEFAULT 'IN_PROGRESS'::character varying NOT NULL,
    started_at timestamp with time zone DEFAULT now() NOT NULL,
    submitted_at timestamp with time zone,
    version integer DEFAULT 0 NOT NULL,
    objective_score numeric(6,1) DEFAULT 0 NOT NULL,
    judge_score numeric(6,1) DEFAULT 0 NOT NULL,
    subjective_score numeric(6,1) DEFAULT 0 NOT NULL,
    total_score numeric(6,1) DEFAULT 0 NOT NULL,
    submit_request_id character varying(64),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: submission_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.submission_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: submission_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.submission_id_seq OWNED BY public.submission.id;


--
-- Name: sys_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sys_role (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    name character varying(64) NOT NULL
);


--
-- Name: sys_role_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.sys_role_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_role_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.sys_role_id_seq OWNED BY public.sys_role.id;


--
-- Name: sys_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sys_user (
    id bigint NOT NULL,
    username character varying(64) NOT NULL,
    password_hash character varying(100) NOT NULL,
    real_name character varying(64) NOT NULL,
    email character varying(128),
    phone character varying(32),
    enabled boolean DEFAULT true NOT NULL,
    student_no character varying(32),
    major_id bigint,
    class_id bigint,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: sys_user_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.sys_user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: sys_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.sys_user_id_seq OWNED BY public.sys_user.id;


--
-- Name: sys_user_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sys_user_role (
    user_id bigint NOT NULL,
    role_id bigint NOT NULL
);


--
-- Name: teaching_class; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.teaching_class (
    id bigint NOT NULL,
    course_id bigint NOT NULL,
    semester_id bigint NOT NULL,
    teacher_id bigint NOT NULL,
    name character varying(64) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: teaching_class_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.teaching_class_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: teaching_class_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.teaching_class_id_seq OWNED BY public.teaching_class.id;


--
-- Name: answer id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.answer ALTER COLUMN id SET DEFAULT nextval('public.answer_id_seq'::regclass);


--
-- Name: assessment id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment ALTER COLUMN id SET DEFAULT nextval('public.assessment_id_seq'::regclass);


--
-- Name: assessment_question id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment_question ALTER COLUMN id SET DEFAULT nextval('public.assessment_question_id_seq'::regclass);


--
-- Name: class_group id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.class_group ALTER COLUMN id SET DEFAULT nextval('public.class_group_id_seq'::regclass);


--
-- Name: course id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.course ALTER COLUMN id SET DEFAULT nextval('public.course_id_seq'::regclass);


--
-- Name: enrollment id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrollment ALTER COLUMN id SET DEFAULT nextval('public.enrollment_id_seq'::regclass);


--
-- Name: file_asset id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.file_asset ALTER COLUMN id SET DEFAULT nextval('public.file_asset_id_seq'::regclass);


--
-- Name: grade_appeal id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.grade_appeal ALTER COLUMN id SET DEFAULT nextval('public.grade_appeal_id_seq'::regclass);


--
-- Name: judge_task id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.judge_task ALTER COLUMN id SET DEFAULT nextval('public.judge_task_id_seq'::regclass);


--
-- Name: major id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.major ALTER COLUMN id SET DEFAULT nextval('public.major_id_seq'::regclass);


--
-- Name: notification id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification ALTER COLUMN id SET DEFAULT nextval('public.notification_id_seq'::regclass);


--
-- Name: question id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question ALTER COLUMN id SET DEFAULT nextval('public.question_id_seq'::regclass);


--
-- Name: question_option id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question_option ALTER COLUMN id SET DEFAULT nextval('public.question_option_id_seq'::regclass);


--
-- Name: semester id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.semester ALTER COLUMN id SET DEFAULT nextval('public.semester_id_seq'::regclass);


--
-- Name: submission id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.submission ALTER COLUMN id SET DEFAULT nextval('public.submission_id_seq'::regclass);


--
-- Name: sys_role id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_role ALTER COLUMN id SET DEFAULT nextval('public.sys_role_id_seq'::regclass);


--
-- Name: sys_user id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user ALTER COLUMN id SET DEFAULT nextval('public.sys_user_id_seq'::regclass);


--
-- Name: teaching_class id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class ALTER COLUMN id SET DEFAULT nextval('public.teaching_class_id_seq'::regclass);


--
-- Data for Name: answer; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.answer (id, submission_id, question_id, answer, score, correct, feedback, graded, updated_at) FROM stdin;
1	1	5	A,B,C	\N	\N	\N	f	2026-12-30 09:33:36.188084+08
2	1	17	B	\N	\N	\N	f	2026-12-30 09:33:36.191052+08
3	2	5	A,B	\N	\N	\N	f	2026-12-30 09:33:36.199353+08
5	3	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.215163+08
4	3	4	A	0.0	f	回答错误	t	2026-12-30 09:33:36.217939+08
9	4	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.232778+08
8	4	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.236067+08
13	5	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.252705+08
12	5	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.255716+08
17	6	3	B	0.0	f	回答错误	t	2026-12-30 09:33:36.269819+08
16	6	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.271384+08
21	7	3	A	0.0	f	回答错误	t	2026-12-30 09:33:36.286471+08
20	7	4	A	0.0	f	回答错误	t	2026-12-30 09:33:36.288754+08
25	8	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.303276+08
24	8	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.305863+08
29	9	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.32036+08
28	9	4	A	0.0	f	回答错误	t	2026-12-30 09:33:36.322734+08
36	10	32	索引可以加快查询速度，减少全表扫描；但会占用额外存储空间，并降低插入、更新、删除的性能。	\N	\N	\N	f	2026-12-30 09:33:36.34271+08
35	10	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.346529+08
33	10	8	false	5.0	t	回答正确	t	2026-12-30 09:33:36.348912+08
32	10	9	DISTINCT	5.0	t	回答正确	t	2026-12-30 09:33:36.352014+08
34	10	20	A,B,C,D	5.0	t	回答正确	t	2026-12-30 09:33:36.355262+08
45	11	32	索引能提高查询效率，但太多会影响插入和更新速度。	\N	\N	\N	f	2026-12-30 09:33:36.373857+08
44	11	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.377487+08
42	11	8	true	0.0	f	回答错误	t	2026-12-30 09:33:36.379898+08
41	11	9	distinct	5.0	t	回答正确	t	2026-12-30 09:33:36.382691+08
43	11	20	A,B,C	0.0	f	回答错误	t	2026-12-30 09:33:36.385029+08
54	12	32	索引用于加速查找，建立太多会导致写入变慢、占用空间。	\N	\N	\N	f	2026-12-30 09:33:36.403667+08
53	12	4	A	0.0	f	回答错误	t	2026-12-30 09:33:36.40603+08
51	12	8	false	5.0	t	回答正确	t	2026-12-30 09:33:36.408898+08
50	12	9		0.0	f	未作答	t	2026-12-30 09:33:36.411962+08
52	12	20	A,B,C,D	5.0	t	回答正确	t	2026-12-30 09:33:36.41502+08
62	13	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.434043+08
60	13	8	false	5.0	t	回答正确	t	2026-12-30 09:33:36.437003+08
59	13	9	DISTINCT	5.0	t	回答正确	t	2026-12-30 09:33:36.439826+08
61	13	20	A,B,C,D	5.0	t	回答正确	t	2026-12-30 09:33:36.442919+08
71	14	32	索引加快查询，但是写入时需要维护索引，会降低性能。	\N	\N	\N	f	2026-12-30 09:33:36.463791+08
70	14	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.467396+08
68	14	8	false	5.0	t	回答正确	t	2026-12-30 09:33:36.469789+08
67	14	9	DISTINCT	5.0	t	回答正确	t	2026-12-30 09:33:36.473001+08
69	14	20	A,B,C,D	5.0	t	回答正确	t	2026-12-30 09:33:36.476069+08
80	15	32	索引的作用是提高查询速度，代价是占用空间和增加写入开销。	\N	\N	\N	f	2026-12-30 09:33:36.496943+08
79	15	4	C	5.0	t	回答正确	t	2026-12-30 09:33:36.500105+08
77	15	8	true	0.0	f	回答错误	t	2026-12-30 09:33:36.502747+08
76	15	9	Distinct	5.0	t	回答正确	t	2026-12-30 09:33:36.50579+08
78	15	20	A,B,C,D	5.0	t	回答正确	t	2026-12-30 09:33:36.507975+08
85	16	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.527203+08
86	16	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.529796+08
87	16	33	监督学习使用带标签的数据训练模型，用于分类和回归；无监督学习使用无标签数据，通过聚类、降维等方式发现数据内在结构。	8.0	\N	要点齐全，表述清晰	t	2026-12-30 09:33:36.532934+08
91	17	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.550178+08
92	17	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.552793+08
93	17	33	监督学习有标签，用于分类和回归；无监督学习没有标签，做聚类。	7.0	\N	基本正确，可补充降维	t	2026-12-30 09:33:36.555783+08
97	18	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.574021+08
98	18	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.5769+08
99	18	33	监督学习依赖标注数据学习输入到输出的映射；无监督学习从无标注数据中发现潜在结构，如聚类、降维。	9.0	\N	回答完整，举例恰当	t	2026-12-30 09:33:36.579827+08
103	19	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.597101+08
104	19	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.599797+08
105	19	33	监督学习数据带标签，无监督学习数据不带标签。	8.0	\N	核心区别清楚，可补充应用场景	t	2026-12-30 09:33:36.602852+08
111	20	33	监督学习需要标签，无监督学习不需要标签。	\N	\N	\N	f	2026-12-30 09:33:36.617614+08
109	20	16	B	0.0	f	回答错误	t	2026-12-30 09:33:36.620043+08
110	20	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.623016+08
116	21	33	监督学习用于分类回归，无监督学习用于聚类和降维。	\N	\N	\N	f	2026-12-30 09:33:36.635031+08
114	21	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.636966+08
115	21	26	false	0.0	f	回答错误	t	2026-12-30 09:33:36.63978+08
121	22	33	监督学习有标签，无监督学习没标签，前者用于预测，后者用于发现结构。	\N	\N	\N	f	2026-12-30 09:33:36.654803+08
119	22	16	A	5.0	t	回答正确	t	2026-12-30 09:33:36.658217+08
120	22	26	true	5.0	t	回答正确	t	2026-12-30 09:33:36.660874+08
126	23	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.683047+08
125	23	17	B	5.0	t	回答正确	t	2026-12-30 09:33:36.685844+08
124	23	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.688872+08
127	23	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:36.692001+08
128	23	31	栈是后进先出，队列是先进先出。栈用于函数调用、括号匹配；队列用于任务排队、BFS。	8.0	\N	要点齐全	t	2026-12-30 09:33:36.694866+08
136	24	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.719267+08
135	24	17	B	5.0	t	回答正确	t	2026-12-30 09:33:36.721731+08
134	24	19	A,B	0.0	f	回答错误	t	2026-12-30 09:33:36.72475+08
344	46	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.482167+08
137	24	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:36.726786+08
138	24	31	栈后进先出，队列先进先出；栈可以用来做括号匹配，队列可以用来做消息排队。	9.0	\N	举例合理，表述清楚	t	2026-12-30 09:33:36.72978+08
146	25	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.748314+08
145	25	17	A	0.0	f	回答错误	t	2026-12-30 09:33:36.750862+08
144	25	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.753044+08
147	25	27	等待	5.0	t	回答正确	t	2026-12-30 09:33:36.755951+08
148	25	31	栈和队列都是线性结构，栈 LIFO 用于递归调用，队列 FIFO 用于缓冲排队。	7.0	\N	答出要点，应用场景可更具体	t	2026-12-30 09:33:36.75809+08
156	26	5	A,B	0.0	f	回答错误	t	2026-12-30 09:33:36.77795+08
155	26	17	B	5.0	t	回答正确	t	2026-12-30 09:33:36.780868+08
154	26	19	A,B	0.0	f	回答错误	t	2026-12-30 09:33:36.783948+08
157	26	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:36.78682+08
158	26	31	栈后进先出，队列先进先出；栈用于撤销操作，队列用于广度优先搜索。	8.0	\N	区别与应用均正确	t	2026-12-30 09:33:36.789888+08
166	27	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.811404+08
165	27	17	B	5.0	t	回答正确	t	2026-12-30 09:33:36.813804+08
164	27	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:36.816953+08
167	27	27	等待	5.0	t	回答正确	t	2026-12-30 09:33:36.819824+08
168	27	31	栈是 LIFO 结构，常见应用是表达式求值；队列是 FIFO 结构，常见应用是任务调度和 BFS。	9.0	\N	表述完整	t	2026-12-30 09:33:36.8229+08
174	28	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.844479+08
176	28	7	true	5.0	t	回答正确	t	2026-12-30 09:33:36.847751+08
175	28	18	C	5.0	t	回答正确	t	2026-12-30 09:33:36.850781+08
177	28	28	3	5.0	t	回答正确	t	2026-12-30 09:33:36.853805+08
182	29	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.871458+08
184	29	7	true	5.0	t	回答正确	t	2026-12-30 09:33:36.874001+08
183	29	18	C	5.0	t	回答正确	t	2026-12-30 09:33:36.876741+08
185	29	28	三	5.0	t	回答正确	t	2026-12-30 09:33:36.879769+08
190	30	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.899211+08
192	30	7	false	0.0	f	回答错误	t	2026-12-30 09:33:36.90208+08
191	30	18	C	5.0	t	回答正确	t	2026-12-30 09:33:36.904673+08
193	30	28	3	5.0	t	回答正确	t	2026-12-30 09:33:36.906863+08
198	31	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.926357+08
200	31	7	true	5.0	t	回答正确	t	2026-12-30 09:33:36.928911+08
199	31	18	B	0.0	f	回答错误	t	2026-12-30 09:33:36.931843+08
201	31	28	4	0.0	f	回答错误	t	2026-12-30 09:33:36.934793+08
206	32	3	B	0.0	f	回答错误	t	2026-12-30 09:33:36.956101+08
208	32	7	true	5.0	t	回答正确	t	2026-12-30 09:33:36.958854+08
207	32	18	C	5.0	t	回答正确	t	2026-12-30 09:33:36.961859+08
209	32	28	3	5.0	t	回答正确	t	2026-12-30 09:33:36.964876+08
214	33	3	C	5.0	t	回答正确	t	2026-12-30 09:33:36.984289+08
216	33	7	false	0.0	f	回答错误	t	2026-12-30 09:33:36.98681+08
215	33	18	C	5.0	t	回答正确	t	2026-12-30 09:33:36.989767+08
217	33	28	3	5.0	t	回答正确	t	2026-12-30 09:33:36.992999+08
224	34	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.014416+08
223	34	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.017028+08
222	34	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.019903+08
225	34	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.02163+08
230	34	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	0.0	f	WRONG_ANSWER：演示评测：仅通过 1/3 组测试用例	t	2026-12-30 09:33:37.027795+08
231	34	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.033699+08
234	35	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.055245+08
233	35	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.056763+08
232	35	24	false	0.0	f	回答错误	t	2026-12-30 09:33:37.059734+08
235	35	29	FINAL	5.0	t	回答正确	t	2026-12-30 09:33:37.062827+08
241	35	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.074854+08
244	36	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.093927+08
243	36	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.096964+08
242	36	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.099728+08
245	36	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.101973+08
250	36	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	0.0	f	WRONG_ANSWER：演示评测：仅通过 1/3 组测试用例	t	2026-12-30 09:33:37.108835+08
251	36	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.114771+08
254	37	14	B	0.0	f	回答错误	t	2026-12-30 09:33:37.136011+08
253	37	22	A,B	0.0	f	回答错误	t	2026-12-30 09:33:37.138865+08
252	37	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.141785+08
255	37	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.148145+08
345	46	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:37.489779+08
260	37	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.155123+08
261	37	34	public class Main {\n    // TIMEOUT: 死循环导致运行超时\n    public static void main(String[] args) {\n        while (true) {\n        }\n    }\n}\n	0.0	f	TIME_LIMIT_EXCEEDED：演示评测：超过运行时间限制	t	2026-12-30 09:33:37.160896+08
264	38	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.181338+08
263	38	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.183734+08
262	38	24	false	0.0	f	回答错误	t	2026-12-30 09:33:37.186699+08
265	38	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.188765+08
270	38	35	public class Main {\n    // TIMEOUT: 死循环导致运行超时\n    public static void main(String[] args) {\n        while (true) {\n        }\n    }\n}\n	0.0	f	TIME_LIMIT_EXCEEDED：演示评测：超过运行时间限制	t	2026-12-30 09:33:37.194911+08
271	38	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.20083+08
274	39	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.220612+08
273	39	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.222966+08
272	39	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.225615+08
275	39	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.227906+08
280	39	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	0.0	f	WRONG_ANSWER：演示评测：仅通过 1/3 组测试用例	t	2026-12-30 09:33:37.235197+08
284	40	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.260084+08
283	40	22	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.262875+08
282	40	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.265711+08
285	40	29	final	5.0	t	回答正确	t	2026-12-30 09:33:37.267672+08
290	40	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.273084+08
291	40	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.278719+08
294	41	14	A	5.0	t	回答正确	t	2026-12-30 09:33:37.300333+08
293	41	22	A,C	0.0	f	回答错误	t	2026-12-30 09:33:37.302877+08
292	41	24	true	5.0	t	回答正确	t	2026-12-30 09:33:37.305854+08
295	41	29		0.0	f	未作答	t	2026-12-30 09:33:37.308905+08
300	41	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	10.0	t	ACCEPTED：演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	t	2026-12-30 09:33:37.31583+08
301	41	34	public class Main {\n    // SYNTAX_ERROR: 缺少表达式，演示编译错误\n    public static void main(String[] args) {\n        int x = ;\n        System.out.println(x);\n    }\n}\n	0.0	f	COMPILE_ERROR：演示评测：代码包含 SYNTAX_ERROR，判定为编译错误	t	2026-12-30 09:33:37.321721+08
304	42	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.343081+08
303	42	17	B	5.0	t	回答正确	t	2026-12-30 09:33:37.345783+08
302	42	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.348804+08
305	42	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:37.350862+08
306	42	31	栈是后进先出，队列是先进先出。栈用于函数调用和括号匹配，队列用于 BFS 与任务调度。	9.0	\N	回答完整	t	2026-12-30 09:33:37.353716+08
314	43	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.377488+08
313	43	17	B	5.0	t	回答正确	t	2026-12-30 09:33:37.380155+08
312	43	19	A,B	0.0	f	回答错误	t	2026-12-30 09:33:37.382789+08
315	43	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:37.3858+08
324	44	5	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.413508+08
323	44	17	B	5.0	t	回答正确	t	2026-12-30 09:33:37.415736+08
322	44	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.419041+08
325	44	27	等待	5.0	t	回答正确	t	2026-12-30 09:33:37.422013+08
326	44	31	栈与队列分别遵循 LIFO 与 FIFO；栈可做括号匹配，队列可做缓冲区与 BFS。	10.0	\N	非常完整	t	2026-12-30 09:33:37.424742+08
334	45	5	A,B	0.0	f	回答错误	t	2026-12-30 09:33:37.449421+08
333	45	17	A	0.0	f	回答错误	t	2026-12-30 09:33:37.451674+08
332	45	19	A,B	0.0	f	回答错误	t	2026-12-30 09:33:37.454017+08
335	45	27	阻塞	5.0	t	回答正确	t	2026-12-30 09:33:37.456813+08
336	45	31	栈后进先出，队列先进先出，栈用于函数调用，队列用于排队。	7.0	\N	基本正确	t	2026-12-30 09:33:37.459768+08
343	46	17	B	5.0	t	回答正确	t	2026-12-30 09:33:37.483307+08
342	46	19	A,B,C	5.0	t	回答正确	t	2026-12-30 09:33:37.486834+08
281	39	34	public class Main {\n    // RUNTIME_ERROR: 除零异常\n    public static void main(String[] args) {\n        System.out.println(1 / 0);\n    }\n}\n	5.0	\N	复核后给予部分分 5 分	t	2026-12-30 09:33:37.668955+08
316	43	31	栈后进先出，队列先进先出；栈用于表达式求值，队列用于广度优先搜索。	9.0	\N	复核后补充得分点，加 1 分	t	2026-12-30 09:33:37.678202+08
346	46	31	栈是后进先出结构，适用于递归与撤销；队列是先进先出结构，适用于任务排队和 BFS。	8.0	\N	要点齐全	t	2026-12-30 09:33:37.492785+08
352	47	3	C	5.0	t	回答正确	t	2026-12-30 09:33:37.514422+08
354	47	7	true	5.0	t	回答正确	t	2026-12-30 09:33:37.516891+08
353	47	18	C	5.0	t	回答正确	t	2026-12-30 09:33:37.519956+08
355	47	28	3	5.0	t	回答正确	t	2026-12-30 09:33:37.522705+08
360	48	3	C	5.0	t	回答正确	t	2026-12-30 09:33:37.54429+08
362	48	7	false	0.0	f	回答错误	t	2026-12-30 09:33:37.546644+08
361	48	18	C	5.0	t	回答正确	t	2026-12-30 09:33:37.548707+08
363	48	28	3	5.0	t	回答正确	t	2026-12-30 09:33:37.550773+08
368	49	3	C	5.0	t	回答正确	t	2026-12-30 09:33:37.570997+08
370	49	7	true	5.0	t	回答正确	t	2026-12-30 09:33:37.573691+08
369	49	18	B	0.0	f	回答错误	t	2026-12-30 09:33:37.575882+08
371	49	28	4	0.0	f	回答错误	t	2026-12-30 09:33:37.578711+08
376	50	3	B	0.0	f	回答错误	t	2026-12-30 09:33:37.599182+08
378	50	7	true	5.0	t	回答正确	t	2026-12-30 09:33:37.601797+08
377	50	18	C	5.0	t	回答正确	t	2026-12-30 09:33:37.60473+08
379	50	28	3	5.0	t	回答正确	t	2026-12-30 09:33:37.608101+08
384	51	3	C	5.0	t	回答正确	t	2026-12-30 09:33:37.629236+08
386	51	7	true	5.0	t	回答正确	t	2026-12-30 09:33:37.631747+08
385	51	18	C	5.0	t	回答正确	t	2026-12-30 09:33:37.633824+08
387	51	28	3	5.0	t	回答正确	t	2026-12-30 09:33:37.63692+08
240	35	35	public class Main {\n    // SYNTAX_ERROR: 缺少表达式，演示编译错误\n    public static void main(String[] args) {\n        int x = ;\n        System.out.println(x);\n    }\n}\n	3.0	\N	复核后酌情给 3 分	t	2026-12-30 09:33:37.660004+08
\.


--
-- Data for Name: assessment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.assessment (id, title, type, teaching_class_id, created_by, status, start_time, end_time, duration_minutes, total_score, description, published_at, created_at, updated_at) FROM stdin;
2	第一章课后作业（草稿）	HOMEWORK	1	3	DRAFT	2026-12-31 09:33:35.984698+08	2027-01-07 09:33:35.984698+08	60	10.0	演示草稿状态，可编辑后发布。	\N	2026-12-30 09:33:36.003901+08	2026-12-30 09:33:36.003901+08
3	计算机网络随堂测验（已出分）	EXAM	1	3	GRADED	2026-12-25 09:33:35.984698+08	2026-12-25 10:33:35.984698+08	30	10.0	演示已发布成绩的试卷，可查看答卷、申请复核。	2026-12-25 09:33:35.984698+08	2026-12-30 09:33:36.01129+08	2026-12-30 09:33:36.01129+08
5	Java 程序设计阶段作业（草稿）	HOMEWORK	5	5	DRAFT	2027-01-01 09:33:35.984698+08	2027-01-08 09:33:35.984698+08	60	30.0	教师王芳的草稿作业，包含单选、多选、判断、填空与编程题，可编辑后发布。	\N	2026-12-30 09:33:36.036034+08	2026-12-30 09:33:36.036034+08
6	算法设计周测（已发布）	EXAM	6	5	PUBLISHED	2027-01-01 09:33:35.984698+08	2027-01-01 12:33:35.984698+08	60	30.0	已发布待开考：包含单选、多选、判断、填空与二分查找编程题。	2026-12-30 06:33:35.984698+08	2026-12-30 09:33:36.05419+08	2026-12-30 09:33:36.05419+08
7	人工智能导论期中测验（已发布）	EXAM	7	6	PUBLISHED	2027-01-02 09:33:35.984698+08	2027-01-02 11:33:35.984698+08	45	20.0	已发布待开考：单选题、判断题与简答题。	2026-12-30 05:33:35.984698+08	2026-12-30 09:33:36.06982+08	2026-12-30 09:33:36.06982+08
8	数据库原理阶段作业（已截止待批改）	HOMEWORK	4	4	CLOSED	2026-12-28 09:33:35.984698+08	2026-12-29 09:33:35.984698+08	60	30.0	已截止收卷：客观题已自动判分，简答题等待教师批改。	2026-12-27 09:33:35.984698+08	2026-12-30 09:33:36.078236+08	2026-12-30 09:33:36.078236+08
9	机器学习基础作业一（批改中）	HOMEWORK	8	6	GRADING	2026-12-27 09:33:35.984698+08	2026-12-28 09:33:35.984698+08	60	20.0	批改中：部分学生简答题已批改，部分仍待批改。	2026-12-26 09:33:35.984698+08	2026-12-30 09:33:36.092244+08	2026-12-30 09:33:36.092244+08
10	操作系统阶段作业（已批改待发布）	HOMEWORK	2	3	CLOSED	2026-12-26 09:33:35.984698+08	2026-12-27 09:33:35.984698+08	60	30.0	所有提交已批改完成，成绩尚未发布，可演示教师发布成绩。	2026-12-25 09:33:35.984698+08	2026-12-30 09:33:36.101344+08	2026-12-30 09:33:36.101344+08
11	计算机网络单元测验（已出分）	EXAM	3	4	GRADED	2026-12-23 09:33:35.984698+08	2026-12-23 10:33:35.984698+08	45	20.0	随机组卷（按题型与难度抽取后固化）：单选题与填空题混合，覆盖 TCP/IP 基础。	2026-12-23 09:33:35.984698+08	2026-12-30 09:33:36.11888+08	2026-12-30 09:33:36.11888+08
12	Java 程序设计期中考试（已出分）	EXAM	5	5	GRADED	2026-12-20 09:33:35.984698+08	2026-12-20 11:33:35.984698+08	90	40.0	包含面向对象客观题与两道编程题，编程题由异步判题任务给出评测结果。	2026-12-20 09:33:35.984698+08	2026-12-30 09:33:36.132908+08	2026-12-30 09:33:36.132908+08
13	操作系统期末测验（2025-2026 第二学期·已归档）	EXAM	9	3	ARCHIVED	2026-07-23 09:33:35.984698+08	2026-07-23 11:33:35.984698+08	90	30.0	上学期已归档考试，用于演示历史学期数据与归档查询。	2026-07-23 09:33:35.984698+08	2026-12-30 09:33:36.153957+08	2026-12-30 09:33:36.153957+08
14	计算机网络期末考试（2025-2026 第二学期·已归档）	EXAM	10	4	ARCHIVED	2026-07-13 09:33:35.984698+08	2026-07-13 11:33:35.984698+08	90	20.0	上学期已归档考试，覆盖 TCP/IP 基础与传输层。	2026-07-13 09:33:35.984698+08	2026-12-30 09:33:36.170024+08	2026-12-30 09:33:36.170024+08
1	计算机基础综合测验（演示）	EXAM	1	3	RUNNING	2026-12-30 09:03:35.984698+08	2027-01-06 09:33:35.984698+08	90	40.0	涵盖数据结构、操作系统、计算机网络、数据库与编程题，用于演示作答、判分、批改与复核全流程。	2026-12-30 07:33:35.984698+08	2026-12-30 09:33:35.98587+08	2026-12-30 09:33:42.959519+08
4	操作系统单元测验（进行中）	EXAM	2	3	RUNNING	2026-12-30 08:48:35.984698+08	2027-01-06 09:33:35.984698+08	60	30.0	进行中的考试，已有部分学生作答并自动保存草稿，可用于演示重入作答与自动保存。	2026-12-30 08:33:35.984698+08	2026-12-30 09:33:36.019881+08	2026-12-30 09:33:42.959519+08
\.


--
-- Data for Name: assessment_question; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.assessment_question (id, assessment_id, question_id, score, sort_order) FROM stdin;
1	1	1	5.0	0
2	1	5	5.0	1
3	1	7	5.0	2
4	1	9	5.0	3
5	1	11	10.0	4
6	1	12	10.0	5
7	2	2	5.0	0
8	2	8	5.0	1
9	3	3	5.0	0
10	3	4	5.0	1
11	4	5	5.0	0
12	4	17	5.0	1
13	4	19	5.0	2
14	4	27	5.0	3
15	4	31	10.0	4
16	5	14	5.0	0
17	5	22	5.0	1
18	5	24	5.0	2
19	5	29	5.0	3
20	5	34	10.0	4
21	6	13	5.0	0
22	6	21	5.0	1
23	6	23	5.0	2
24	6	30	5.0	3
25	6	36	10.0	4
26	7	15	5.0	0
27	7	25	5.0	1
28	7	33	10.0	2
29	8	4	5.0	0
30	8	8	5.0	1
31	8	9	5.0	2
32	8	20	5.0	3
33	8	32	10.0	4
34	9	16	5.0	0
35	9	26	5.0	1
36	9	33	10.0	2
37	10	5	5.0	0
38	10	17	5.0	1
39	10	19	5.0	2
40	10	27	5.0	3
41	10	31	10.0	4
42	11	3	5.0	0
43	11	7	5.0	1
44	11	18	5.0	2
45	11	28	5.0	3
46	12	14	5.0	0
47	12	22	5.0	1
48	12	24	5.0	2
49	12	29	5.0	3
50	12	34	10.0	4
51	12	35	10.0	5
52	13	5	5.0	0
53	13	17	5.0	1
54	13	19	5.0	2
55	13	27	5.0	3
56	13	31	10.0	4
57	14	3	5.0	0
58	14	7	5.0	1
59	14	18	5.0	2
60	14	28	5.0	3
\.


--
-- Data for Name: class_group; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.class_group (id, name, grade, major_id) FROM stdin;
1	计科2301	2023	1
2	计科2302	2023	1
3	软工2301	2023	2
4	软工2302	2023	2
5	数据2301	2023	3
6	智能2301	2023	4
\.


--
-- Data for Name: course; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.course (id, code, name, credits, description, created_at) FROM stdin;
1	CS101	数据结构	4.0	线性表、树、图、查找与排序	2026-12-30 09:33:32.959214+08
2	CS102	操作系统	4.0	进程、线程、内存管理与文件系统	2026-12-30 09:33:32.959214+08
3	CS103	计算机网络	3.0	TCP/IP 协议栈与网络编程基础	2026-12-30 09:33:32.959214+08
4	CS104	数据库原理	3.0	关系模型、SQL、事务与索引	2026-12-30 09:33:32.959214+08
5	CS105	Java程序设计	3.0	面向对象与 Java 核心 API	2026-12-30 09:33:32.959214+08
6	CS106	算法设计与分析	3.0	分治、动态规划、贪心与图算法	2026-12-30 09:33:32.959214+08
7	CS107	人工智能导论	2.0	搜索、知识表示与机器学习概览	2026-12-30 09:33:32.959214+08
8	CS108	机器学习基础	3.0	监督学习、模型评估与调优	2026-12-30 09:33:32.959214+08
\.


--
-- Data for Name: enrollment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.enrollment (id, teaching_class_id, student_id, enrolled_at) FROM stdin;
1	1	7	2026-12-30 09:33:35.517065+08
2	1	8	2026-12-30 09:33:35.520877+08
3	1	9	2026-12-30 09:33:35.522451+08
4	1	10	2026-12-30 09:33:35.524774+08
5	1	11	2026-12-30 09:33:35.527785+08
6	1	15	2026-12-30 09:33:35.530913+08
7	1	16	2026-12-30 09:33:35.533916+08
8	2	7	2026-12-30 09:33:35.536819+08
9	2	8	2026-12-30 09:33:35.539884+08
10	2	12	2026-12-30 09:33:35.542876+08
11	2	13	2026-12-30 09:33:35.545758+08
12	2	15	2026-12-30 09:33:35.548793+08
13	3	10	2026-12-30 09:33:35.551868+08
14	3	12	2026-12-30 09:33:35.554801+08
15	3	13	2026-12-30 09:33:35.557801+08
16	3	14	2026-12-30 09:33:35.560809+08
17	3	16	2026-12-30 09:33:35.563901+08
18	3	17	2026-12-30 09:33:35.566793+08
19	4	9	2026-12-30 09:33:35.569752+08
20	4	11	2026-12-30 09:33:35.572776+08
21	4	14	2026-12-30 09:33:35.575753+08
22	4	15	2026-12-30 09:33:35.578867+08
23	4	16	2026-12-30 09:33:35.581671+08
24	4	17	2026-12-30 09:33:35.584774+08
25	5	7	2026-12-30 09:33:35.587961+08
26	5	10	2026-12-30 09:33:35.590764+08
27	5	12	2026-12-30 09:33:35.593694+08
28	5	15	2026-12-30 09:33:35.596791+08
29	5	16	2026-12-30 09:33:35.599746+08
30	5	18	2026-12-30 09:33:35.602896+08
31	5	20	2026-12-30 09:33:35.605656+08
32	5	21	2026-12-30 09:33:35.608783+08
33	6	8	2026-12-30 09:33:35.612375+08
34	6	9	2026-12-30 09:33:35.614852+08
35	6	11	2026-12-30 09:33:35.617815+08
36	6	13	2026-12-30 09:33:35.620844+08
37	6	17	2026-12-30 09:33:35.62272+08
38	6	19	2026-12-30 09:33:35.625874+08
39	6	22	2026-12-30 09:33:35.628756+08
40	6	23	2026-12-30 09:33:35.630702+08
41	7	14	2026-12-30 09:33:35.63394+08
42	7	24	2026-12-30 09:33:35.636852+08
43	7	25	2026-12-30 09:33:35.63995+08
44	7	26	2026-12-30 09:33:35.642788+08
45	7	27	2026-12-30 09:33:35.645723+08
46	7	28	2026-12-30 09:33:35.648924+08
47	7	29	2026-12-30 09:33:35.651901+08
48	7	30	2026-12-30 09:33:35.654715+08
49	8	24	2026-12-30 09:33:35.657882+08
50	8	25	2026-12-30 09:33:35.660781+08
51	8	26	2026-12-30 09:33:35.663762+08
52	8	27	2026-12-30 09:33:35.666839+08
53	8	28	2026-12-30 09:33:35.669914+08
54	8	29	2026-12-30 09:33:35.672917+08
55	8	30	2026-12-30 09:33:35.675735+08
56	9	7	2026-12-30 09:33:35.678954+08
57	9	8	2026-12-30 09:33:35.681998+08
58	9	9	2026-12-30 09:33:35.684671+08
59	9	10	2026-12-30 09:33:35.687798+08
60	9	11	2026-12-30 09:33:35.69083+08
61	9	12	2026-12-30 09:33:35.693921+08
62	10	10	2026-12-30 09:33:35.696796+08
63	10	12	2026-12-30 09:33:35.699746+08
64	10	13	2026-12-30 09:33:35.702761+08
65	10	14	2026-12-30 09:33:35.705801+08
66	10	15	2026-12-30 09:33:35.708885+08
67	10	16	2026-12-30 09:33:35.711732+08
\.


--
-- Data for Name: file_asset; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.file_asset (id, original_name, stored_name, content_type, size_bytes, uploaded_by, created_at) FROM stdin;
1	数据结构教学大纲.txt	f5d5aad7ccd04b73a900bd9320875a1f.txt	text/plain	412	3	2026-12-18 09:33:37.89892+08
2	实验指导书-链表与栈.md	9f4b45bc0e3a47aba1244fd5ab74c4a6.md	text/markdown	448	3	2026-12-20 09:33:37.89892+08
3	回文串判断-参考代码.java	e6a26582d4404bbd8e1b1b9734f022a4.java	text/plain	426	3	2026-12-22 09:33:37.89892+08
4	作业提交说明.txt	7fbe43d976104fb98a2193ff30163a8c.txt	text/plain	258	7	2026-12-25 09:33:37.89892+08
5	课程资料示例.zip	59fe06e4ce7342e5b183faa2f5e4c43e.zip	application/zip	451	1	2026-12-27 09:33:37.89892+08
\.


--
-- Data for Name: flyway_schema_history; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) FROM stdin;
1	1	init schema	SQL	V1__init_schema.sql	-485013388	campuswork	2026-12-30 09:33:32.761588	156	t
2	2	seed base data	SQL	V2__seed_base_data.sql	187595634	campuswork	2026-12-30 09:33:32.954019	6	t
3	3	assessment schema	SQL	V3__assessment_schema.sql	-369727947	campuswork	2026-12-30 09:33:32.971391	175	t
4	4	file asset	SQL	V4__file_asset.sql	-1804306138	campuswork	2026-12-30 09:33:33.159218	18	t
\.


--
-- Data for Name: grade_appeal; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.grade_appeal (id, submission_id, student_id, reason, status, handle_comment, handled_by, created_at, handled_at) FROM stdin;
1	6	10	第 1 题 HTTP 默认端口我选了 B，认为也合理，申请复核。	PENDING	\N	\N	2026-12-28 09:33:35.984698+08	\N
2	31	14	第 3 题端到端可靠传输我选了网络层，申请复核。	PENDING	\N	\N	2026-12-29 09:33:35.984698+08	\N
3	37	15	第 5 题编程题在本地可以运行，判为超时是网络原因，申请复核。	PENDING	\N	\N	2026-12-29 21:33:35.984698+08	\N
4	7	11	第 2 题我认为选项 A（原子性）也可以，申请复核。	REJECTED	经核对，ACID 中 I 表示隔离性，原判无误，维持原判。	3	2026-12-26 09:33:35.984698+08	2026-12-27 09:33:35.984698+08
5	32	16	第 1 题端口号我选了 B，对选项有疑问，申请复核。	REJECTED	HTTP 默认端口为 80（选项 C），原判无误。	4	2026-12-24 09:33:35.984698+08	2026-12-25 09:33:35.984698+08
6	35	10	第 6 题编程题因编译环境问题未通过，申请复核。	ACCEPTED	复核后酌情给分，成绩已重新核算。	5	2026-12-27 09:33:35.984698+08	2026-12-28 09:33:35.984698+08
7	39	18	第 5 题求和程序思路正确，申请重新评阅。	ACCEPTED	复核后给予部分分，成绩已重新核算。	5	2026-12-28 09:33:35.984698+08	2026-12-29 09:33:35.984698+08
8	43	8	简答题补充了 BFS 应用场景，申请复核加分。	ACCEPTED	复核后补充得分点，成绩已更新。	3	2026-11-25 09:33:35.984698+08	2026-11-30 09:33:35.984698+08
\.


--
-- Data for Name: judge_task; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.judge_task (id, submission_id, question_id, code, language, status, verdict, passed_cases, total_cases, message, attempts, created_at, finished_at) FROM stdin;
1	34	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	java	DONE	WRONG_ANSWER	1	3	演示评测：仅通过 1/3 组测试用例	1	2026-12-20 10:21:35.984698+08	2026-12-20 10:23:35.984698+08
2	34	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:21:35.984698+08	2026-12-20 10:23:35.984698+08
3	35	35	public class Main {\n    // SYNTAX_ERROR: 缺少表达式，演示编译错误\n    public static void main(String[] args) {\n        int x = ;\n        System.out.println(x);\n    }\n}\n	java	DONE	COMPILE_ERROR	0	3	演示评测：代码包含 SYNTAX_ERROR，判定为编译错误	1	2026-12-20 10:26:35.984698+08	2026-12-20 10:28:35.984698+08
4	35	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:26:35.984698+08	2026-12-20 10:28:35.984698+08
5	36	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	java	DONE	WRONG_ANSWER	1	3	演示评测：仅通过 1/3 组测试用例	1	2026-12-20 10:31:35.984698+08	2026-12-20 10:33:35.984698+08
6	36	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:31:35.984698+08	2026-12-20 10:33:35.984698+08
7	37	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:36:35.984698+08	2026-12-20 10:38:35.984698+08
8	37	34	public class Main {\n    // TIMEOUT: 死循环导致运行超时\n    public static void main(String[] args) {\n        while (true) {\n        }\n    }\n}\n	java	DONE	TIME_LIMIT_EXCEEDED	0	3	演示评测：超过运行时间限制	1	2026-12-20 10:36:35.984698+08	2026-12-20 10:38:35.984698+08
9	38	35	public class Main {\n    // TIMEOUT: 死循环导致运行超时\n    public static void main(String[] args) {\n        while (true) {\n        }\n    }\n}\n	java	DONE	TIME_LIMIT_EXCEEDED	0	3	演示评测：超过运行时间限制	1	2026-12-20 10:41:35.984698+08	2026-12-20 10:43:35.984698+08
10	38	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:41:35.984698+08	2026-12-20 10:43:35.984698+08
11	39	35	public class Main {\n    // WRONG: 实现有误，仅通过部分测试用例\n    public static void main(String[] args) {\n        System.out.println(false);\n    }\n}\n	java	DONE	WRONG_ANSWER	1	3	演示评测：仅通过 1/3 组测试用例	1	2026-12-20 10:46:35.984698+08	2026-12-20 10:48:35.984698+08
12	39	34	public class Main {\n    // RUNTIME_ERROR: 除零异常\n    public static void main(String[] args) {\n        System.out.println(1 / 0);\n    }\n}\n	java	DONE	RUNTIME_ERROR	0	3	演示评测：运行时异常	1	2026-12-20 10:46:35.984698+08	2026-12-20 10:48:35.984698+08
13	40	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:51:35.984698+08	2026-12-20 10:53:35.984698+08
14	40	34	public class Main {\n    public static int sum(int n) {\n        int s = 0;\n        for (int i = 1; i <= n; i++) {\n            s += i;\n        }\n        return s;\n    }\n    public static void main(String[] args) {\n        System.out.println(sum(100));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:51:35.984698+08	2026-12-20 10:53:35.984698+08
15	41	35	public class Main {\n    public static boolean isPalindrome(String s) {\n        int i = 0, j = s.length() - 1;\n        while (i < j) {\n            if (s.charAt(i++) != s.charAt(j--)) {\n                return false;\n            }\n        }\n        return true;\n    }\n    public static void main(String[] args) {\n        System.out.println(isPalindrome("level"));\n    }\n}\n	java	DONE	ACCEPTED	3	3	演示评测：通过全部 3 组测试用例（Mock 模式，非真实沙箱）	1	2026-12-20 10:56:35.984698+08	2026-12-20 10:58:35.984698+08
16	41	34	public class Main {\n    // SYNTAX_ERROR: 缺少表达式，演示编译错误\n    public static void main(String[] args) {\n        int x = ;\n        System.out.println(x);\n    }\n}\n	java	DONE	COMPILE_ERROR	0	3	演示评测：代码包含 SYNTAX_ERROR，判定为编译错误	1	2026-12-20 10:56:35.984698+08	2026-12-20 10:58:35.984698+08
\.


--
-- Data for Name: major; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.major (id, code, name) FROM stdin;
1	CS	计算机科学与技术
2	SE	软件工程
3	DS	数据科学与大数据技术
4	AI	人工智能
\.


--
-- Data for Name: notification; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.notification (id, user_id, title, content, type, read_flag, created_at) FROM stdin;
1	7	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 5 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:33:35.984698+08
2	8	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 10 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:34:35.984698+08
3	9	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 10 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:35:35.984698+08
4	10	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 5 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:36:35.984698+08
5	11	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 0 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:37:35.984698+08
6	15	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 10 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:38:35.984698+08
7	16	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 5 / 10。	GRADE_PUBLISHED	f	2026-12-25 09:39:35.984698+08
8	10	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 20 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:33:35.984698+08
9	12	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 20 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:34:35.984698+08
10	13	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 15 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:35:35.984698+08
11	14	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 10 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:36:35.984698+08
12	16	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 15 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:37:35.984698+08
13	17	成绩已发布：计算机网络单元测验（已出分）	你的《计算机网络单元测验（已出分）》成绩为 15 / 20。	GRADE_PUBLISHED	t	2026-12-23 09:38:35.984698+08
14	7	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 30 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:33:35.984698+08
15	10	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 28 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:34:35.984698+08
16	12	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 30 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:35:35.984698+08
17	15	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 20 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:36:35.984698+08
18	16	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 25 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:37:35.984698+08
19	18	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 25 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:38:35.984698+08
20	20	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 40 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:39:35.984698+08
21	21	成绩已发布：Java 程序设计期中考试（已出分）	你的《Java 程序设计期中考试（已出分）》成绩为 20 / 40。	GRADE_PUBLISHED	f	2026-12-20 09:40:35.984698+08
22	7	成绩已发布：操作系统期末测验（2025-2026 第二学期·已归档）	你的《操作系统期末测验（2025-2026 第二学期·已归档）》成绩为 29 / 30。	GRADE_PUBLISHED	t	2026-07-25 09:33:35.984698+08
23	8	成绩已发布：操作系统期末测验（2025-2026 第二学期·已归档）	你的《操作系统期末测验（2025-2026 第二学期·已归档）》成绩为 24 / 30。	GRADE_PUBLISHED	t	2026-07-25 09:34:35.984698+08
24	9	成绩已发布：操作系统期末测验（2025-2026 第二学期·已归档）	你的《操作系统期末测验（2025-2026 第二学期·已归档）》成绩为 30 / 30。	GRADE_PUBLISHED	t	2026-07-25 09:35:35.984698+08
25	10	成绩已发布：操作系统期末测验（2025-2026 第二学期·已归档）	你的《操作系统期末测验（2025-2026 第二学期·已归档）》成绩为 12 / 30。	GRADE_PUBLISHED	t	2026-07-25 09:36:35.984698+08
26	11	成绩已发布：操作系统期末测验（2025-2026 第二学期·已归档）	你的《操作系统期末测验（2025-2026 第二学期·已归档）》成绩为 28 / 30。	GRADE_PUBLISHED	t	2026-07-25 09:37:35.984698+08
27	12	成绩已发布：计算机网络期末考试（2025-2026 第二学期·已归档）	你的《计算机网络期末考试（2025-2026 第二学期·已归档）》成绩为 20 / 20。	GRADE_PUBLISHED	t	2026-07-15 09:33:35.984698+08
28	13	成绩已发布：计算机网络期末考试（2025-2026 第二学期·已归档）	你的《计算机网络期末考试（2025-2026 第二学期·已归档）》成绩为 15 / 20。	GRADE_PUBLISHED	t	2026-07-15 09:34:35.984698+08
29	14	成绩已发布：计算机网络期末考试（2025-2026 第二学期·已归档）	你的《计算机网络期末考试（2025-2026 第二学期·已归档）》成绩为 10 / 20。	GRADE_PUBLISHED	t	2026-07-15 09:35:35.984698+08
30	15	成绩已发布：计算机网络期末考试（2025-2026 第二学期·已归档）	你的《计算机网络期末考试（2025-2026 第二学期·已归档）》成绩为 15 / 20。	GRADE_PUBLISHED	t	2026-07-15 09:36:35.984698+08
31	16	成绩已发布：计算机网络期末考试（2025-2026 第二学期·已归档）	你的《计算机网络期末考试（2025-2026 第二学期·已归档）》成绩为 20 / 20。	GRADE_PUBLISHED	t	2026-07-15 09:37:35.984698+08
32	7	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
33	8	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
34	9	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
35	10	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
36	11	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
37	15	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
38	16	新考试发布：计算机基础综合测验（演示）	《计算机基础综合测验（演示）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 07:33:35.984698+08
39	7	新考试发布：操作系统单元测验（进行中）	《操作系统单元测验（进行中）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 08:33:35.984698+08
40	8	新考试发布：操作系统单元测验（进行中）	《操作系统单元测验（进行中）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 08:33:35.984698+08
41	12	新考试发布：操作系统单元测验（进行中）	《操作系统单元测验（进行中）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 08:33:35.984698+08
42	13	新考试发布：操作系统单元测验（进行中）	《操作系统单元测验（进行中）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 08:33:35.984698+08
43	15	新考试发布：操作系统单元测验（进行中）	《操作系统单元测验（进行中）》已发布，考试已开始，截止时间 2027-01-06 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 08:33:35.984698+08
44	8	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
45	9	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
46	11	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
47	13	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
48	17	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
49	19	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
50	22	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
51	23	新考试发布：算法设计周测（已发布）	《算法设计周测（已发布）》已发布，考试开始时间 2027-01-01 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 06:33:35.984698+08
52	14	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
53	24	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
54	25	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
55	26	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
56	27	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
57	28	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
58	29	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
59	30	新考试发布：人工智能导论期中测验（已发布）	《人工智能导论期中测验（已发布）》已发布，考试开始时间 2027-01-02 09:33，请按时完成。	ASSESSMENT_PUBLISHED	f	2026-12-30 05:33:35.984698+08
60	11	申诉处理结果：计算机网络随堂测验（已出分）	你的申诉已处理：驳回。处理意见：经核对，ACID 中 I 表示隔离性，原判无误，维持原判。	APPEAL_RESULT	t	2026-12-27 09:33:35.984698+08
61	16	申诉处理结果：计算机网络单元测验（已出分）	你的申诉已处理：驳回。处理意见：HTTP 默认端口为 80（选项 C），原判无误。	APPEAL_RESULT	t	2026-12-25 09:33:35.984698+08
62	10	申诉处理结果：Java 程序设计期中考试（已出分）	你的申诉已处理：通过。处理意见：复核后酌情给分，成绩已重新核算。	APPEAL_RESULT	t	2026-12-28 09:33:35.984698+08
63	18	申诉处理结果：Java 程序设计期中考试（已出分）	你的申诉已处理：通过。处理意见：复核后给予部分分，成绩已重新核算。	APPEAL_RESULT	f	2026-12-29 09:33:35.984698+08
64	8	申诉处理结果：操作系统期末测验（已归档）	你的申诉已处理：通过。处理意见：复核后补充得分点，成绩已更新。	APPEAL_RESULT	t	2026-11-30 09:33:35.984698+08
65	4	有 6 份提交待批改	《数据库原理阶段作业（已截止待批改）》有 6 份提交等待批改。	GRADING_TODO	f	2026-12-29 13:33:35.984698+08
66	6	有 3 份提交待批改	《机器学习基础作业一（批改中）》有 3 份提交等待批改。	GRADING_TODO	f	2026-12-29 15:33:35.984698+08
67	3	有 1 条成绩申诉待处理	《计算机网络随堂测验（已出分）》有 1 条学生申诉等待处理。	APPEAL_TODO	f	2026-12-29 21:33:35.984698+08
68	4	有 1 条成绩申诉待处理	《计算机网络单元测验（已出分）》有 1 条学生申诉等待处理。	APPEAL_TODO	f	2026-12-29 23:33:35.984698+08
69	5	有 1 条成绩申诉待处理	《Java 程序设计期中考试（已出分）》有 1 条学生申诉等待处理。	APPEAL_TODO	f	2026-12-30 03:33:35.984698+08
70	1	演示数据已初始化	系统已生成 30 个账号、10 个教学班、36 道题、14 份作业/考试与完整业务记录，可用于功能演示与验收。	SYSTEM	f	2026-12-30 09:28:35.984698+08
71	2	演示数据已初始化	教务视角：4 个专业、6 个班级、8 门课程、10 个教学班均已配置演示数据。	SYSTEM	t	2026-12-30 09:28:35.984698+08
\.


--
-- Data for Name: question; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.question (id, type, title, difficulty, knowledge_point, default_score, standard_answer, programming_language, created_by, enabled, created_at, updated_at) FROM stdin;
1	SINGLE_CHOICE	栈这种数据结构的特点是？	EASY	数据结构	5.0	B	\N	3	t	2026-12-30 09:33:35.73049+08	2026-12-30 09:33:35.73049+08
2	SINGLE_CHOICE	在长度为 n 的顺序表中，按索引访问第 i 个元素的时间复杂度是？	EASY	数据结构	5.0	A	\N	3	t	2026-12-30 09:33:35.746824+08	2026-12-30 09:33:35.746824+08
3	SINGLE_CHOICE	HTTP 协议默认使用的端口号是？	EASY	计算机网络	5.0	C	\N	3	t	2026-12-30 09:33:35.761957+08	2026-12-30 09:33:35.761957+08
4	SINGLE_CHOICE	数据库事务的 ACID 特性中，I 表示？	MEDIUM	数据库	5.0	C	\N	3	t	2026-12-30 09:33:35.777004+08	2026-12-30 09:33:35.777004+08
5	MULTIPLE_CHOICE	下列属于进程基本状态的有？	MEDIUM	操作系统	5.0	A,B,C	\N	3	t	2026-12-30 09:33:35.790818+08	2026-12-30 09:33:35.790818+08
6	MULTIPLE_CHOICE	以下属于线性数据结构的有？	MEDIUM	数据结构	5.0	A,B,C	\N	3	t	2026-12-30 09:33:35.803797+08	2026-12-30 09:33:35.803797+08
7	TRUE_FALSE	TCP 是一种面向连接的、可靠的传输层协议。	EASY	计算机网络	5.0	true	\N	3	t	2026-12-30 09:33:35.813982+08	2026-12-30 09:33:35.813982+08
8	TRUE_FALSE	数据库索引越多，写入性能一定越好。	EASY	数据库	5.0	false	\N	3	t	2026-12-30 09:33:35.81686+08	2026-12-30 09:33:35.81686+08
9	FILL_BLANK	SQL 中用于去除查询结果中重复行的关键字是 ____。	EASY	数据库	5.0	DISTINCT	\N	3	t	2026-12-30 09:33:35.820036+08	2026-12-30 09:33:35.820036+08
10	FILL_BLANK	二叉树遍历中，先访问根节点再访问左右子树的遍历方式称为 ____ 遍历。	MEDIUM	数据结构	5.0	先序|前序|先根	\N	3	t	2026-12-30 09:33:35.822842+08	2026-12-30 09:33:35.822842+08
11	SHORT_ANSWER	简述进程与线程的主要区别。	MEDIUM	操作系统	10.0	进程是资源分配的基本单位，线程是 CPU 调度的基本单位；同一进程内的线程共享地址空间与资源，进程之间相互独立；进程切换开销大于线程。	\N	3	t	2026-12-30 09:33:35.824347+08	2026-12-30 09:33:35.824347+08
12	PROGRAMMING	编写一个 Java 程序，在控制台输出 Hello World。	EASY	Java程序设计	10.0	public class Main { public static void main(String[] args) { System.out.println("Hello World"); } }	java	3	t	2026-12-30 09:33:35.826836+08	2026-12-30 09:33:35.826836+08
13	SINGLE_CHOICE	快速排序的平均时间复杂度是？	MEDIUM	算法设计与分析	5.0	A	\N	5	t	2026-12-30 09:33:35.829933+08	2026-12-30 09:33:35.829933+08
14	SINGLE_CHOICE	Java 中用于继承类的关键字是？	EASY	Java程序设计	5.0	A	\N	5	t	2026-12-30 09:33:35.840844+08	2026-12-30 09:33:35.840844+08
15	SINGLE_CHOICE	下列哪项属于监督学习任务？	EASY	人工智能导论	5.0	B	\N	6	t	2026-12-30 09:33:35.851211+08	2026-12-30 09:33:35.851211+08
16	SINGLE_CHOICE	评估分类模型时，准确率（Accuracy）指的是？	MEDIUM	机器学习基础	5.0	A	\N	6	t	2026-12-30 09:33:35.862866+08	2026-12-30 09:33:35.862866+08
17	SINGLE_CHOICE	在页式存储管理中，页表的主要作用是？	HARD	操作系统	5.0	B	\N	3	t	2026-12-30 09:33:35.87325+08	2026-12-30 09:33:35.87325+08
18	SINGLE_CHOICE	下列哪一层负责端到端的可靠传输？	MEDIUM	计算机网络	5.0	C	\N	4	t	2026-12-30 09:33:35.8879+08	2026-12-30 09:33:35.8879+08
19	MULTIPLE_CHOICE	下列属于进程间通信（IPC）方式的有？	MEDIUM	操作系统	5.0	A,B,C	\N	3	t	2026-12-30 09:33:35.899835+08	2026-12-30 09:33:35.899835+08
20	MULTIPLE_CHOICE	下列属于关系数据库事务 ACID 特性的有？	MEDIUM	数据库	5.0	A,B,C,D	\N	4	t	2026-12-30 09:33:35.911003+08	2026-12-30 09:33:35.911003+08
21	MULTIPLE_CHOICE	下列算法中采用分治思想的有？	MEDIUM	算法设计与分析	5.0	A,B,C	\N	5	t	2026-12-30 09:33:35.923127+08	2026-12-30 09:33:35.923127+08
22	MULTIPLE_CHOICE	下列关于 Java 面向对象特性的说法正确的有？	EASY	Java程序设计	5.0	A,B,C	\N	5	t	2026-12-30 09:33:35.937837+08	2026-12-30 09:33:35.937837+08
23	TRUE_FALSE	动态规划求解的问题需要具备最优子结构和重叠子问题。	MEDIUM	算法设计与分析	5.0	true	\N	5	t	2026-12-30 09:33:35.950819+08	2026-12-30 09:33:35.950819+08
24	TRUE_FALSE	Java 中的 String 是不可变类。	EASY	Java程序设计	5.0	true	\N	5	t	2026-12-30 09:33:35.952324+08	2026-12-30 09:33:35.952324+08
25	TRUE_FALSE	无监督学习需要使用带标签的训练数据。	EASY	人工智能导论	5.0	false	\N	6	t	2026-12-30 09:33:35.954813+08	2026-12-30 09:33:35.954813+08
26	TRUE_FALSE	过拟合是指模型在训练集上表现很好但在测试集上表现较差。	MEDIUM	机器学习基础	5.0	true	\N	6	t	2026-12-30 09:33:35.957939+08	2026-12-30 09:33:35.957939+08
27	FILL_BLANK	进程的三种基本状态包括就绪、运行和 ____。	EASY	操作系统	5.0	阻塞|等待	\N	3	t	2026-12-30 09:33:35.95978+08	2026-12-30 09:33:35.95978+08
28	FILL_BLANK	TCP 建立连接需要经过 ____ 次握手。	EASY	计算机网络	5.0	3|三	\N	4	t	2026-12-30 09:33:35.962785+08	2026-12-30 09:33:35.962785+08
29	FILL_BLANK	Java 中用于定义常量的关键字是 ____。	EASY	Java程序设计	5.0	final	\N	5	t	2026-12-30 09:33:35.965981+08	2026-12-30 09:33:35.965981+08
30	FILL_BLANK	在无向图中，广度优先搜索（BFS）通常借助 ____ 数据结构实现。	MEDIUM	算法设计与分析	5.0	队列|queue	\N	5	t	2026-12-30 09:33:35.96886+08	2026-12-30 09:33:35.96886+08
31	SHORT_ANSWER	简述栈和队列的区别，并各举一个典型应用场景。	MEDIUM	数据结构	10.0	栈是后进先出（LIFO）结构，队列是先进先出（FIFO）结构；栈常用于函数调用、括号匹配、表达式求值，队列常用于任务排队、缓冲与 BFS 广度优先搜索。	\N	3	t	2026-12-30 09:33:35.972045+08	2026-12-30 09:33:35.972045+08
32	SHORT_ANSWER	简述数据库索引的作用以及建立过多索引带来的代价。	MEDIUM	数据库	10.0	索引可以加快查询与检索速度，减少全表扫描；但会占用额外存储空间，并在插入、更新、删除时增加维护开销，降低写入性能。	\N	4	t	2026-12-30 09:33:35.973413+08	2026-12-30 09:33:35.973413+08
33	SHORT_ANSWER	简述监督学习与无监督学习的主要区别。	EASY	人工智能导论	10.0	监督学习使用带标签的数据训练模型，用于分类和回归；无监督学习使用无标签数据，通过聚类、降维等方式发现数据内在结构。	\N	6	t	2026-12-30 09:33:35.976029+08	2026-12-30 09:33:35.976029+08
34	PROGRAMMING	编写 Java 方法，计算 1 到 n 的整数之和并返回结果。	MEDIUM	Java程序设计	10.0	public static int sum(int n) { int s = 0; for (int i = 1; i <= n; i++) s += i; return s; }	java	5	t	2026-12-30 09:33:35.978954+08	2026-12-30 09:33:35.978954+08
35	PROGRAMMING	编写一个 Java 程序，判断给定字符串是否为回文串。	MEDIUM	Java程序设计	10.0	public static boolean isPalindrome(String s) { int i = 0, j = s.length() - 1; while (i < j) { if (s.charAt(i++) != s.charAt(j--)) return false; } return true; }	java	5	t	2026-12-30 09:33:35.980163+08	2026-12-30 09:33:35.980163+08
36	PROGRAMMING	编写 Java 程序，实现二分查找，在有序数组中查找目标值并返回下标（不存在返回 -1）。	HARD	算法设计与分析	10.0	public static int binarySearch(int[] a, int target) { int l = 0, r = a.length - 1; while (l <= r) { int m = (l + r) >>> 1; if (a[m] == target) return m; if (a[m] < target) l = m + 1; else r = m - 1; } return -1; }	java	5	t	2026-12-30 09:33:35.982139+08	2026-12-30 09:33:35.982139+08
\.


--
-- Data for Name: question_option; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.question_option (id, question_id, option_key, content, sort_order) FROM stdin;
1	1	A	先进先出	0
2	1	B	先进后出	1
3	1	C	可以随机访问任意元素	2
4	1	D	只能在中间插入元素	3
5	2	A	O(1)	0
6	2	B	O(log n)	1
7	2	C	O(n)	2
8	2	D	O(n^2)	3
9	3	A	21	0
10	3	B	22	1
11	3	C	80	2
12	3	D	443	3
13	4	A	原子性	0
14	4	B	一致性	1
15	4	C	隔离性	2
16	4	D	持久性	3
17	5	A	就绪	0
18	5	B	运行	1
19	5	C	阻塞	2
20	5	D	编译	3
21	6	A	数组	0
22	6	B	链表	1
23	6	C	栈	2
24	6	D	二叉树	3
25	13	A	O(n log n)	0
26	13	B	O(n^2)	1
27	13	C	O(log n)	2
28	13	D	O(n)	3
29	14	A	extends	0
30	14	B	implements	1
31	14	C	super	2
32	14	D	this	3
33	15	A	聚类	0
34	15	B	分类	1
35	15	C	降维	2
36	15	D	关联规则挖掘	3
37	16	A	预测正确的样本占全部样本的比例	0
38	16	B	正样本中被预测正确的比例	1
39	16	C	负样本中被预测正确的比例	2
40	16	D	预测为正的样本中真正为正的比例	3
41	17	A	记录进程状态	0
42	17	B	实现逻辑地址到物理地址的映射	1
43	17	C	保存文件目录	2
44	17	D	调度磁盘请求	3
45	18	A	网络层	0
46	18	B	数据链路层	1
47	18	C	传输层	2
48	18	D	物理层	3
49	19	A	管道	0
50	19	B	消息队列	1
51	19	C	共享内存	2
52	19	D	寄存器	3
53	20	A	原子性	0
54	20	B	一致性	1
55	20	C	隔离性	2
56	20	D	持久性	3
57	21	A	归并排序	0
58	21	B	快速排序	1
59	21	C	二分查找	2
60	21	D	冒泡排序	3
61	22	A	封装隐藏内部实现	0
62	22	B	继承可以复用代码	1
63	22	C	多态允许同一接口有不同实现	2
64	22	D	Java 支持类的多重继承	3
\.


--
-- Data for Name: semester; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.semester (id, name, start_date, end_date, active) FROM stdin;
1	2025-2026学年第一学期	2025-09-01	2026-01-20	t
2	2025-2026学年第二学期	2026-02-23	2026-07-10	f
3	2026-2027学年第一学期	2026-09-01	2027-01-20	f
\.


--
-- Data for Name: submission; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.submission (id, assessment_id, student_id, status, started_at, submitted_at, version, objective_score, judge_score, subjective_score, total_score, submit_request_id, created_at, updated_at) FROM stdin;
1	4	8	IN_PROGRESS	2026-12-30 09:13:35.984698+08	\N	2	0.0	0.0	0.0	0.0	\N	2026-12-30 09:33:36.184647+08	2026-12-30 09:33:36.194908+08
2	4	12	IN_PROGRESS	2026-12-30 09:25:35.984698+08	\N	1	0.0	0.0	0.0	0.0	\N	2026-12-30 09:33:36.197935+08	2026-12-30 09:33:36.202356+08
3	3	7	GRADED	2026-12-25 09:33:35.984698+08	2026-12-25 09:58:35.984698+08	1	5.0	0.0	0.0	5.0	seed-3-7	2026-12-30 09:33:36.203938+08	2026-12-30 09:33:36.222479+08
4	3	8	GRADED	2026-12-25 09:37:35.984698+08	2026-12-25 10:02:35.984698+08	1	10.0	0.0	0.0	10.0	seed-3-8	2026-12-30 09:33:36.224531+08	2026-12-30 09:33:36.239801+08
5	3	9	GRADED	2026-12-25 09:41:35.984698+08	2026-12-25 10:06:35.984698+08	1	10.0	0.0	0.0	10.0	seed-3-9	2026-12-30 09:33:36.242821+08	2026-12-30 09:33:36.259532+08
6	3	10	GRADED	2026-12-25 09:45:35.984698+08	2026-12-25 10:10:35.984698+08	1	5.0	0.0	0.0	5.0	seed-3-10	2026-12-30 09:33:36.261584+08	2026-12-30 09:33:36.274183+08
7	3	11	GRADED	2026-12-25 09:49:35.984698+08	2026-12-25 10:14:35.984698+08	1	0.0	0.0	0.0	0.0	seed-3-11	2026-12-30 09:33:36.27677+08	2026-12-30 09:33:36.292169+08
8	3	15	GRADED	2026-12-25 09:53:35.984698+08	2026-12-25 10:18:35.984698+08	1	10.0	0.0	0.0	10.0	seed-3-15	2026-12-30 09:33:36.294847+08	2026-12-30 09:33:36.309084+08
9	3	16	GRADED	2026-12-25 09:57:35.984698+08	2026-12-25 10:22:35.984698+08	1	5.0	0.0	0.0	5.0	seed-3-16	2026-12-30 09:33:36.312+08	2026-12-30 09:33:36.326127+08
10	8	9	SUBMITTED	2026-12-29 09:28:35.984698+08	2026-12-29 09:53:35.984698+08	1	20.0	0.0	0.0	20.0	seed-8-9	2026-12-30 09:33:36.329264+08	2026-12-30 09:33:36.358315+08
11	8	11	SUBMITTED	2026-12-29 09:34:35.984698+08	2026-12-29 09:59:35.984698+08	1	10.0	0.0	0.0	10.0	seed-8-11	2026-12-30 09:33:36.360795+08	2026-12-30 09:33:36.388313+08
12	8	14	SUBMITTED	2026-12-29 09:40:35.984698+08	2026-12-29 10:05:35.984698+08	1	10.0	0.0	0.0	10.0	seed-8-14	2026-12-30 09:33:36.390948+08	2026-12-30 09:33:36.416529+08
13	8	15	SUBMITTED	2026-12-29 09:46:35.984698+08	2026-12-29 10:11:35.984698+08	1	20.0	0.0	0.0	20.0	seed-8-15	2026-12-30 09:33:36.419157+08	2026-12-30 09:33:36.446218+08
14	8	16	SUBMITTED	2026-12-29 09:52:35.984698+08	2026-12-29 10:17:35.984698+08	1	20.0	0.0	0.0	20.0	seed-8-16	2026-12-30 09:33:36.448981+08	2026-12-30 09:33:36.479291+08
15	8	17	SUBMITTED	2026-12-29 09:58:35.984698+08	2026-12-29 10:23:35.984698+08	1	15.0	0.0	0.0	15.0	seed-8-17	2026-12-30 09:33:36.481792+08	2026-12-30 09:33:36.511156+08
16	9	24	GRADED	2026-12-28 09:38:35.984698+08	2026-12-28 10:03:35.984698+08	1	10.0	0.0	8.0	18.0	seed-9-24	2026-12-30 09:33:36.51399+08	2026-12-30 09:33:36.535905+08
17	9	25	GRADED	2026-12-28 09:42:35.984698+08	2026-12-28 10:07:35.984698+08	1	10.0	0.0	7.0	17.0	seed-9-25	2026-12-30 09:33:36.53884+08	2026-12-30 09:33:36.559076+08
18	9	28	GRADED	2026-12-28 09:46:35.984698+08	2026-12-28 10:11:35.984698+08	1	10.0	0.0	9.0	19.0	seed-9-28	2026-12-30 09:33:36.561774+08	2026-12-30 09:33:36.583287+08
19	9	29	GRADED	2026-12-28 09:50:35.984698+08	2026-12-28 10:15:35.984698+08	1	10.0	0.0	8.0	18.0	seed-9-29	2026-12-30 09:33:36.585757+08	2026-12-30 09:33:36.605968+08
20	9	26	SUBMITTED	2026-12-28 09:54:35.984698+08	2026-12-28 10:19:35.984698+08	1	5.0	0.0	0.0	5.0	seed-9-26	2026-12-30 09:33:36.609061+08	2026-12-30 09:33:36.626304+08
21	9	27	SUBMITTED	2026-12-28 09:58:35.984698+08	2026-12-28 10:23:35.984698+08	1	5.0	0.0	0.0	5.0	seed-9-27	2026-12-30 09:33:36.627591+08	2026-12-30 09:33:36.642933+08
22	9	30	SUBMITTED	2026-12-28 10:02:35.984698+08	2026-12-28 10:27:35.984698+08	1	10.0	0.0	0.0	10.0	seed-9-30	2026-12-30 09:33:36.645776+08	2026-12-30 09:33:36.662451+08
23	10	7	GRADED	2026-12-27 09:38:35.984698+08	2026-12-27 10:03:35.984698+08	1	20.0	0.0	8.0	28.0	seed-10-7	2026-12-30 09:33:36.664839+08	2026-12-30 09:33:36.697914+08
24	10	8	GRADED	2026-12-27 09:42:35.984698+08	2026-12-27 10:07:35.984698+08	1	15.0	0.0	9.0	24.0	seed-10-8	2026-12-30 09:33:36.70074+08	2026-12-30 09:33:36.731091+08
25	10	12	GRADED	2026-12-27 09:46:35.984698+08	2026-12-27 10:11:35.984698+08	1	15.0	0.0	7.0	22.0	seed-10-12	2026-12-30 09:33:36.734048+08	2026-12-30 09:33:36.761185+08
26	10	13	GRADED	2026-12-27 09:50:35.984698+08	2026-12-27 10:15:35.984698+08	1	10.0	0.0	8.0	18.0	seed-10-13	2026-12-30 09:33:36.763133+08	2026-12-30 09:33:36.793193+08
27	10	15	GRADED	2026-12-27 09:54:35.984698+08	2026-12-27 10:19:35.984698+08	1	20.0	0.0	9.0	29.0	seed-10-15	2026-12-30 09:33:36.796007+08	2026-12-30 09:33:36.826307+08
28	11	10	GRADED	2026-12-23 09:28:35.984698+08	2026-12-23 09:53:35.984698+08	1	20.0	0.0	0.0	20.0	seed-11-10	2026-12-30 09:33:36.828863+08	2026-12-30 09:33:36.857119+08
29	11	12	GRADED	2026-12-23 09:32:35.984698+08	2026-12-23 09:57:35.984698+08	1	20.0	0.0	0.0	20.0	seed-11-12	2026-12-30 09:33:36.858396+08	2026-12-30 09:33:36.882952+08
30	11	13	GRADED	2026-12-23 09:36:35.984698+08	2026-12-23 10:01:35.984698+08	1	15.0	0.0	0.0	15.0	seed-11-13	2026-12-30 09:33:36.885911+08	2026-12-30 09:33:36.91014+08
31	11	14	GRADED	2026-12-23 09:40:35.984698+08	2026-12-23 10:05:35.984698+08	1	10.0	0.0	0.0	10.0	seed-11-14	2026-12-30 09:33:36.913027+08	2026-12-30 09:33:36.938088+08
32	11	16	GRADED	2026-12-23 09:44:35.984698+08	2026-12-23 10:09:35.984698+08	1	15.0	0.0	0.0	15.0	seed-11-16	2026-12-30 09:33:36.94114+08	2026-12-30 09:33:36.968019+08
33	11	17	GRADED	2026-12-23 09:48:35.984698+08	2026-12-23 10:13:35.984698+08	1	15.0	0.0	0.0	15.0	seed-11-17	2026-12-30 09:33:36.970862+08	2026-12-30 09:33:36.996029+08
34	12	7	GRADED	2026-12-20 09:38:35.984698+08	2026-12-20 10:23:35.984698+08	1	20.0	10.0	0.0	30.0	seed-12-7	2026-12-30 09:33:36.998921+08	2026-12-30 09:33:37.037092+08
36	12	12	GRADED	2026-12-20 09:48:35.984698+08	2026-12-20 10:33:35.984698+08	1	20.0	10.0	0.0	30.0	seed-12-12	2026-12-30 09:33:37.080952+08	2026-12-30 09:33:37.11797+08
37	12	15	GRADED	2026-12-20 09:53:35.984698+08	2026-12-20 10:38:35.984698+08	1	10.0	10.0	0.0	20.0	seed-12-15	2026-12-30 09:33:37.120781+08	2026-12-30 09:33:37.164294+08
38	12	16	GRADED	2026-12-20 09:58:35.984698+08	2026-12-20 10:43:35.984698+08	1	15.0	10.0	0.0	25.0	seed-12-16	2026-12-30 09:33:37.166821+08	2026-12-30 09:33:37.204029+08
40	12	20	GRADED	2026-12-20 10:08:35.984698+08	2026-12-20 10:53:35.984698+08	1	20.0	20.0	0.0	40.0	seed-12-20	2026-12-30 09:33:37.246133+08	2026-12-30 09:33:37.281865+08
41	12	21	GRADED	2026-12-20 10:13:35.984698+08	2026-12-20 10:58:35.984698+08	1	10.0	10.0	0.0	20.0	seed-12-21	2026-12-30 09:33:37.28497+08	2026-12-30 09:33:37.323054+08
42	13	7	GRADED	2026-07-23 09:48:35.984698+08	2026-07-23 10:13:35.984698+08	1	20.0	0.0	9.0	29.0	seed-13-7	2026-12-30 09:33:37.325775+08	2026-12-30 09:33:37.355933+08
44	13	9	GRADED	2026-07-23 09:54:35.984698+08	2026-07-23 10:19:35.984698+08	1	20.0	0.0	10.0	30.0	seed-13-9	2026-12-30 09:33:37.395895+08	2026-12-30 09:33:37.428006+08
45	13	10	GRADED	2026-07-23 09:57:35.984698+08	2026-07-23 10:22:35.984698+08	1	5.0	0.0	7.0	12.0	seed-13-10	2026-12-30 09:33:37.430755+08	2026-12-30 09:33:37.463195+08
46	13	11	GRADED	2026-07-23 10:00:35.984698+08	2026-07-23 10:25:35.984698+08	1	20.0	0.0	8.0	28.0	seed-13-11	2026-12-30 09:33:37.466041+08	2026-12-30 09:33:37.496253+08
47	14	12	GRADED	2026-07-13 09:43:35.984698+08	2026-07-13 10:08:35.984698+08	1	20.0	0.0	0.0	20.0	seed-14-12	2026-12-30 09:33:37.498898+08	2026-12-30 09:33:37.526143+08
48	14	13	GRADED	2026-07-13 09:46:35.984698+08	2026-07-13 10:11:35.984698+08	1	15.0	0.0	0.0	15.0	seed-14-13	2026-12-30 09:33:37.529063+08	2026-12-30 09:33:37.553938+08
49	14	14	GRADED	2026-07-13 09:49:35.984698+08	2026-07-13 10:14:35.984698+08	1	10.0	0.0	0.0	10.0	seed-14-14	2026-12-30 09:33:37.556785+08	2026-12-30 09:33:37.581451+08
50	14	15	GRADED	2026-07-13 09:52:35.984698+08	2026-07-13 10:17:35.984698+08	1	15.0	0.0	0.0	15.0	seed-14-15	2026-12-30 09:33:37.583896+08	2026-12-30 09:33:37.611215+08
51	14	16	GRADED	2026-07-13 09:55:35.984698+08	2026-07-13 10:20:35.984698+08	1	20.0	0.0	0.0	20.0	seed-14-16	2026-12-30 09:33:37.613933+08	2026-12-30 09:33:37.640421+08
35	12	10	GRADED	2026-12-20 09:43:35.984698+08	2026-12-20 10:28:35.984698+08	1	15.0	13.0	0.0	28.0	seed-12-10	2026-12-30 09:33:37.039826+08	2026-12-30 09:33:37.66318+08
39	12	18	GRADED	2026-12-20 10:03:35.984698+08	2026-12-20 10:48:35.984698+08	1	20.0	5.0	0.0	25.0	seed-12-18	2026-12-30 09:33:37.206972+08	2026-12-30 09:33:37.672037+08
43	13	8	GRADED	2026-07-23 09:51:35.984698+08	2026-07-23 10:16:35.984698+08	1	15.0	0.0	9.0	24.0	seed-13-8	2026-12-30 09:33:37.35914+08	2026-12-30 09:33:37.68087+08
\.


--
-- Data for Name: sys_role; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sys_role (id, code, name) FROM stdin;
1	SUPER_ADMIN	超级管理员
2	EDU_ADMIN	教务管理员
3	TEACHER	教师
4	STUDENT	学生
\.


--
-- Data for Name: sys_user; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sys_user (id, username, password_hash, real_name, email, phone, enabled, student_no, major_id, class_id, created_at) FROM stdin;
1	admin	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	系统管理员	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.293538+08
2	jiaowu	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	教务管理员	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.299853+08
3	teacher1	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	张明	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.303447+08
4	teacher2	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	李华	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.306394+08
5	teacher3	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	王芳	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.309494+08
6	teacher4	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	赵强	\N	\N	t	\N	\N	\N	2026-12-30 09:33:35.312138+08
7	student1	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	王小明	\N	\N	t	2023010101	1	1	2026-12-30 09:33:35.336247+08
8	student2	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	李思思	\N	\N	t	2023010102	1	1	2026-12-30 09:33:35.342727+08
9	student3	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	张伟	\N	\N	t	2023010103	1	1	2026-12-30 09:33:35.349759+08
10	student4	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	刘洋	\N	\N	t	2023010201	1	2	2026-12-30 09:33:35.356323+08
11	student5	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	陈静	\N	\N	t	2023010202	1	2	2026-12-30 09:33:35.362426+08
12	student6	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	赵磊	\N	\N	t	2023020101	2	3	2026-12-30 09:33:35.367588+08
13	student7	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	孙悦	\N	\N	t	2023020102	2	3	2026-12-30 09:33:35.37443+08
14	student8	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	周涛	\N	\N	t	2023030101	3	5	2026-12-30 09:33:35.380288+08
15	student9	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	赵敏	\N	\N	t	2023010104	1	1	2026-12-30 09:33:35.386676+08
16	student10	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	杨帆	\N	\N	t	2023010203	1	2	2026-12-30 09:33:35.393496+08
17	student11	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	吴迪	\N	\N	t	2023010204	1	2	2026-12-30 09:33:35.399541+08
18	student12	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	郑爽	\N	\N	t	2023020103	2	3	2026-12-30 09:33:35.404236+08
19	student13	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	冯雪	\N	\N	t	2023020104	2	3	2026-12-30 09:33:35.41034+08
20	student14	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	陈晨	\N	\N	t	2023020201	2	4	2026-12-30 09:33:35.416446+08
21	student15	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	林晓	\N	\N	t	2023020202	2	4	2026-12-30 09:33:35.422198+08
22	student16	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	黄磊	\N	\N	t	2023020203	2	4	2026-12-30 09:33:35.428496+08
23	student17	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	何美	\N	\N	t	2023020204	2	4	2026-12-30 09:33:35.434101+08
24	student18	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	马超	\N	\N	t	2023030102	3	5	2026-12-30 09:33:35.440187+08
25	student19	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	朱琳	\N	\N	t	2023030103	3	5	2026-12-30 09:33:35.445473+08
26	student20	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	秦岚	\N	\N	t	2023030104	3	5	2026-12-30 09:33:35.451337+08
27	student21	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	唐宁	\N	\N	t	2023040101	4	6	2026-12-30 09:33:35.457118+08
28	student22	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	许阳	\N	\N	t	2023040102	4	6	2026-12-30 09:33:35.463544+08
29	student23	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	苏晴	\N	\N	t	2023040103	4	6	2026-12-30 09:33:35.469532+08
30	student24	$2a$10$P.vSKezRAYfzbxg/o048W.M71Orq8rkn/hTNdlizYIm8cnDqivQoG	韩磊	\N	\N	t	2023040104	4	6	2026-12-30 09:33:35.475576+08
\.


--
-- Data for Name: sys_user_role; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sys_user_role (user_id, role_id) FROM stdin;
1	1
2	2
3	3
4	3
5	3
6	3
7	4
8	4
9	4
10	4
11	4
12	4
13	4
14	4
15	4
16	4
17	4
18	4
19	4
20	4
21	4
22	4
23	4
24	4
25	4
26	4
27	4
28	4
29	4
30	4
\.


--
-- Data for Name: teaching_class; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.teaching_class (id, course_id, semester_id, teacher_id, name, created_at) FROM stdin;
1	1	1	3	数据结构 A 班	2026-12-30 09:33:35.483422+08
2	2	1	3	操作系统 A 班	2026-12-30 09:33:35.488821+08
3	3	1	4	计算机网络 A 班	2026-12-30 09:33:35.492261+08
4	4	1	4	数据库原理 A 班	2026-12-30 09:33:35.496129+08
5	5	1	5	Java程序设计 A 班	2026-12-30 09:33:35.499012+08
6	6	1	5	算法设计与分析 A 班	2026-12-30 09:33:35.5021+08
7	7	1	6	人工智能导论 A 班	2026-12-30 09:33:35.505304+08
8	8	1	6	机器学习基础 A 班	2026-12-30 09:33:35.508423+08
9	2	2	3	操作系统 B 班	2026-12-30 09:33:35.511094+08
10	3	2	4	计算机网络 B 班	2026-12-30 09:33:35.514063+08
\.


--
-- Name: answer_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.answer_id_seq', 391, true);


--
-- Name: assessment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.assessment_id_seq', 14, true);


--
-- Name: assessment_question_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.assessment_question_id_seq', 60, true);


--
-- Name: class_group_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.class_group_id_seq', 6, true);


--
-- Name: course_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.course_id_seq', 8, true);


--
-- Name: enrollment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.enrollment_id_seq', 67, true);


--
-- Name: file_asset_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.file_asset_id_seq', 5, true);


--
-- Name: grade_appeal_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.grade_appeal_id_seq', 8, true);


--
-- Name: judge_task_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.judge_task_id_seq', 16, true);


--
-- Name: major_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.major_id_seq', 4, true);


--
-- Name: notification_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.notification_id_seq', 71, true);


--
-- Name: question_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.question_id_seq', 36, true);


--
-- Name: question_option_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.question_option_id_seq', 64, true);


--
-- Name: semester_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.semester_id_seq', 3, true);


--
-- Name: submission_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.submission_id_seq', 51, true);


--
-- Name: sys_role_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sys_role_id_seq', 4, true);


--
-- Name: sys_user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sys_user_id_seq', 30, true);


--
-- Name: teaching_class_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.teaching_class_id_seq', 10, true);


--
-- Name: answer answer_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.answer
    ADD CONSTRAINT answer_pkey PRIMARY KEY (id);


--
-- Name: assessment assessment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment
    ADD CONSTRAINT assessment_pkey PRIMARY KEY (id);


--
-- Name: assessment_question assessment_question_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment_question
    ADD CONSTRAINT assessment_question_pkey PRIMARY KEY (id);


--
-- Name: class_group class_group_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.class_group
    ADD CONSTRAINT class_group_pkey PRIMARY KEY (id);


--
-- Name: course course_code_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.course
    ADD CONSTRAINT course_code_key UNIQUE (code);


--
-- Name: course course_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.course
    ADD CONSTRAINT course_pkey PRIMARY KEY (id);


--
-- Name: enrollment enrollment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrollment
    ADD CONSTRAINT enrollment_pkey PRIMARY KEY (id);


--
-- Name: file_asset file_asset_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.file_asset
    ADD CONSTRAINT file_asset_pkey PRIMARY KEY (id);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: grade_appeal grade_appeal_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.grade_appeal
    ADD CONSTRAINT grade_appeal_pkey PRIMARY KEY (id);


--
-- Name: judge_task judge_task_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.judge_task
    ADD CONSTRAINT judge_task_pkey PRIMARY KEY (id);


--
-- Name: major major_code_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.major
    ADD CONSTRAINT major_code_key UNIQUE (code);


--
-- Name: major major_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.major
    ADD CONSTRAINT major_pkey PRIMARY KEY (id);


--
-- Name: notification notification_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_pkey PRIMARY KEY (id);


--
-- Name: question_option question_option_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question_option
    ADD CONSTRAINT question_option_pkey PRIMARY KEY (id);


--
-- Name: question question_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question
    ADD CONSTRAINT question_pkey PRIMARY KEY (id);


--
-- Name: semester semester_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.semester
    ADD CONSTRAINT semester_name_key UNIQUE (name);


--
-- Name: semester semester_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.semester
    ADD CONSTRAINT semester_pkey PRIMARY KEY (id);


--
-- Name: submission submission_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.submission
    ADD CONSTRAINT submission_pkey PRIMARY KEY (id);


--
-- Name: sys_role sys_role_code_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_role
    ADD CONSTRAINT sys_role_code_key UNIQUE (code);


--
-- Name: sys_role sys_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_role
    ADD CONSTRAINT sys_role_pkey PRIMARY KEY (id);


--
-- Name: sys_user sys_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user
    ADD CONSTRAINT sys_user_pkey PRIMARY KEY (id);


--
-- Name: sys_user_role sys_user_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user_role
    ADD CONSTRAINT sys_user_role_pkey PRIMARY KEY (user_id, role_id);


--
-- Name: sys_user sys_user_student_no_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user
    ADD CONSTRAINT sys_user_student_no_key UNIQUE (student_no);


--
-- Name: sys_user sys_user_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user
    ADD CONSTRAINT sys_user_username_key UNIQUE (username);


--
-- Name: teaching_class teaching_class_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class
    ADD CONSTRAINT teaching_class_pkey PRIMARY KEY (id);


--
-- Name: answer uk_answer; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.answer
    ADD CONSTRAINT uk_answer UNIQUE (submission_id, question_id);


--
-- Name: assessment_question uk_assessment_question; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment_question
    ADD CONSTRAINT uk_assessment_question UNIQUE (assessment_id, question_id);


--
-- Name: class_group uk_class_group; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.class_group
    ADD CONSTRAINT uk_class_group UNIQUE (name, major_id);


--
-- Name: enrollment uk_enrollment; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrollment
    ADD CONSTRAINT uk_enrollment UNIQUE (teaching_class_id, student_id);


--
-- Name: judge_task uk_judge_task; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.judge_task
    ADD CONSTRAINT uk_judge_task UNIQUE (submission_id, question_id);


--
-- Name: question_option uk_question_option; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question_option
    ADD CONSTRAINT uk_question_option UNIQUE (question_id, option_key);


--
-- Name: submission uk_submission; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.submission
    ADD CONSTRAINT uk_submission UNIQUE (assessment_id, student_id);


--
-- Name: teaching_class uk_teaching_class; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class
    ADD CONSTRAINT uk_teaching_class UNIQUE (name, semester_id);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: idx_answer_submission; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_answer_submission ON public.answer USING btree (submission_id);


--
-- Name: idx_assessment_created_by; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_assessment_created_by ON public.assessment USING btree (created_by);


--
-- Name: idx_assessment_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_assessment_status ON public.assessment USING btree (status);


--
-- Name: idx_assessment_teaching_class; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_assessment_teaching_class ON public.assessment USING btree (teaching_class_id);


--
-- Name: idx_class_group_major; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_class_group_major ON public.class_group USING btree (major_id);


--
-- Name: idx_enrollment_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_enrollment_student ON public.enrollment USING btree (student_id);


--
-- Name: idx_file_asset_uploaded_by; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_file_asset_uploaded_by ON public.file_asset USING btree (uploaded_by);


--
-- Name: idx_grade_appeal_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_grade_appeal_status ON public.grade_appeal USING btree (status);


--
-- Name: idx_grade_appeal_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_grade_appeal_student ON public.grade_appeal USING btree (student_id);


--
-- Name: idx_judge_task_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_judge_task_status ON public.judge_task USING btree (status);


--
-- Name: idx_notification_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notification_user ON public.notification USING btree (user_id, read_flag);


--
-- Name: idx_question_created_by; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_question_created_by ON public.question USING btree (created_by);


--
-- Name: idx_question_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_question_type ON public.question USING btree (type);


--
-- Name: idx_submission_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_submission_status ON public.submission USING btree (status);


--
-- Name: idx_submission_student; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_submission_student ON public.submission USING btree (student_id);


--
-- Name: idx_sys_user_class; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_sys_user_class ON public.sys_user USING btree (class_id);


--
-- Name: idx_teaching_class_semester; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_teaching_class_semester ON public.teaching_class USING btree (semester_id);


--
-- Name: idx_teaching_class_teacher; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_teaching_class_teacher ON public.teaching_class USING btree (teacher_id);


--
-- Name: answer answer_question_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.answer
    ADD CONSTRAINT answer_question_id_fkey FOREIGN KEY (question_id) REFERENCES public.question(id);


--
-- Name: answer answer_submission_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.answer
    ADD CONSTRAINT answer_submission_id_fkey FOREIGN KEY (submission_id) REFERENCES public.submission(id) ON DELETE CASCADE;


--
-- Name: assessment assessment_created_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment
    ADD CONSTRAINT assessment_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.sys_user(id);


--
-- Name: assessment_question assessment_question_assessment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment_question
    ADD CONSTRAINT assessment_question_assessment_id_fkey FOREIGN KEY (assessment_id) REFERENCES public.assessment(id) ON DELETE CASCADE;


--
-- Name: assessment_question assessment_question_question_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment_question
    ADD CONSTRAINT assessment_question_question_id_fkey FOREIGN KEY (question_id) REFERENCES public.question(id);


--
-- Name: assessment assessment_teaching_class_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.assessment
    ADD CONSTRAINT assessment_teaching_class_id_fkey FOREIGN KEY (teaching_class_id) REFERENCES public.teaching_class(id);


--
-- Name: class_group class_group_major_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.class_group
    ADD CONSTRAINT class_group_major_id_fkey FOREIGN KEY (major_id) REFERENCES public.major(id);


--
-- Name: enrollment enrollment_student_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrollment
    ADD CONSTRAINT enrollment_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.sys_user(id) ON DELETE CASCADE;


--
-- Name: enrollment enrollment_teaching_class_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.enrollment
    ADD CONSTRAINT enrollment_teaching_class_id_fkey FOREIGN KEY (teaching_class_id) REFERENCES public.teaching_class(id) ON DELETE CASCADE;


--
-- Name: file_asset file_asset_uploaded_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.file_asset
    ADD CONSTRAINT file_asset_uploaded_by_fkey FOREIGN KEY (uploaded_by) REFERENCES public.sys_user(id);


--
-- Name: grade_appeal grade_appeal_handled_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.grade_appeal
    ADD CONSTRAINT grade_appeal_handled_by_fkey FOREIGN KEY (handled_by) REFERENCES public.sys_user(id);


--
-- Name: grade_appeal grade_appeal_student_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.grade_appeal
    ADD CONSTRAINT grade_appeal_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.sys_user(id);


--
-- Name: grade_appeal grade_appeal_submission_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.grade_appeal
    ADD CONSTRAINT grade_appeal_submission_id_fkey FOREIGN KEY (submission_id) REFERENCES public.submission(id) ON DELETE CASCADE;


--
-- Name: judge_task judge_task_question_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.judge_task
    ADD CONSTRAINT judge_task_question_id_fkey FOREIGN KEY (question_id) REFERENCES public.question(id);


--
-- Name: judge_task judge_task_submission_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.judge_task
    ADD CONSTRAINT judge_task_submission_id_fkey FOREIGN KEY (submission_id) REFERENCES public.submission(id) ON DELETE CASCADE;


--
-- Name: notification notification_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.sys_user(id) ON DELETE CASCADE;


--
-- Name: question question_created_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question
    ADD CONSTRAINT question_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.sys_user(id);


--
-- Name: question_option question_option_question_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.question_option
    ADD CONSTRAINT question_option_question_id_fkey FOREIGN KEY (question_id) REFERENCES public.question(id) ON DELETE CASCADE;


--
-- Name: submission submission_assessment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.submission
    ADD CONSTRAINT submission_assessment_id_fkey FOREIGN KEY (assessment_id) REFERENCES public.assessment(id) ON DELETE CASCADE;


--
-- Name: submission submission_student_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.submission
    ADD CONSTRAINT submission_student_id_fkey FOREIGN KEY (student_id) REFERENCES public.sys_user(id);


--
-- Name: sys_user sys_user_class_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user
    ADD CONSTRAINT sys_user_class_id_fkey FOREIGN KEY (class_id) REFERENCES public.class_group(id);


--
-- Name: sys_user sys_user_major_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user
    ADD CONSTRAINT sys_user_major_id_fkey FOREIGN KEY (major_id) REFERENCES public.major(id);


--
-- Name: sys_user_role sys_user_role_role_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user_role
    ADD CONSTRAINT sys_user_role_role_id_fkey FOREIGN KEY (role_id) REFERENCES public.sys_role(id) ON DELETE CASCADE;


--
-- Name: sys_user_role sys_user_role_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sys_user_role
    ADD CONSTRAINT sys_user_role_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.sys_user(id) ON DELETE CASCADE;


--
-- Name: teaching_class teaching_class_course_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class
    ADD CONSTRAINT teaching_class_course_id_fkey FOREIGN KEY (course_id) REFERENCES public.course(id);


--
-- Name: teaching_class teaching_class_semester_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class
    ADD CONSTRAINT teaching_class_semester_id_fkey FOREIGN KEY (semester_id) REFERENCES public.semester(id);


--
-- Name: teaching_class teaching_class_teacher_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.teaching_class
    ADD CONSTRAINT teaching_class_teacher_id_fkey FOREIGN KEY (teacher_id) REFERENCES public.sys_user(id);


--
-- PostgreSQL database dump complete
--

\unrestrict swRkhJqEQYwrL1THQJKPBXyaAkCz8TZogzqnb6T67GwVIqJprBE7oPR6bGB1Zsc

