-- ============================================================
-- 计算机学科在线作业系统 · 数据库备份
-- 数据库: PostgreSQL 16, 库名 campuswork, 用户 campuswork
-- 导出方式: pg_dump --no-owner --no-privileges --clean --if-exists
-- 导出时间: 2026-12-30
-- 内容: 表结构(含 Flyway 迁移记录) + 演示数据
-- 恢复方式(在项目根目录执行):
--   docker exec -i campuswork-postgres-1 psql -U campuswork -d campuswork < database/campuswork.sql
-- 说明: 系统首次启动会自动执行 Flyway V1~V4 建表并写入演示种子数据,
--       本文件为当前运行库的完整快照, 可直接还原。
-- ============================================================
--
-- PostgreSQL database dump
--

\restrict d1hTHDCTxDagCFGfuic3BD86FHCnszzXfbfHgDWItTV7JLfoWMnGlhm5ZUiUTVC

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
1	1	3	C	5.0	t	回答正确	t	2026-12-30 08:53:30.810294+08
2	1	4	A	0.0	f	回答错误	t	2026-12-30 08:53:30.814209+08
3	2	3	C	5.0	t	回答正确	t	2026-12-30 08:53:30.823213+08
4	2	4	C	5.0	t	回答正确	t	2026-12-30 08:53:30.82614+08
\.


--
-- Data for Name: assessment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.assessment (id, title, type, teaching_class_id, created_by, status, start_time, end_time, duration_minutes, total_score, description, published_at, created_at, updated_at) FROM stdin;
2	第一章课后作业（草稿）	HOMEWORK	1	3	DRAFT	2026-12-31 08:53:30.764174+08	2027-01-07 08:53:30.764174+08	60	10.0	演示草稿状态，可编辑后发布。	\N	2026-12-30 08:53:30.786965+08	2026-12-30 08:53:30.786965+08
3	计算机网络随堂测验（已出分）	EXAM	1	3	GRADED	2026-12-25 08:53:30.764174+08	2026-12-25 09:53:30.764174+08	30	10.0	演示已发布成绩的试卷，可查看答卷、申请复核。	2026-12-25 08:53:30.764174+08	2026-12-30 08:53:30.796291+08	2026-12-30 08:53:30.796291+08
1	计算机基础综合测验（演示）	EXAM	1	3	RUNNING	2026-12-30 08:23:30.764174+08	2027-01-06 08:53:30.764174+08	90	40.0	涵盖数据结构、操作系统、计算机网络、数据库与编程题，用于演示作答、判分、批改与复核全流程。	2026-12-30 08:53:30.764174+08	2026-12-30 08:53:30.765135+08	2026-12-30 08:53:38.199856+08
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
1	CS101	数据结构	4.0	线性表、树、图、查找与排序	2026-12-30 08:53:28.322765+08
2	CS102	操作系统	4.0	进程、线程、内存管理与文件系统	2026-12-30 08:53:28.322765+08
3	CS103	计算机网络	3.0	TCP/IP 协议栈与网络编程基础	2026-12-30 08:53:28.322765+08
4	CS104	数据库原理	3.0	关系模型、SQL、事务与索引	2026-12-30 08:53:28.322765+08
5	CS105	Java程序设计	3.0	面向对象与 Java 核心 API	2026-12-30 08:53:28.322765+08
6	CS106	算法设计与分析	3.0	分治、动态规划、贪心与图算法	2026-12-30 08:53:28.322765+08
7	CS107	人工智能导论	2.0	搜索、知识表示与机器学习概览	2026-12-30 08:53:28.322765+08
8	CS108	机器学习基础	3.0	监督学习、模型评估与调优	2026-12-30 08:53:28.322765+08
\.


--
-- Data for Name: enrollment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.enrollment (id, teaching_class_id, student_id, enrolled_at) FROM stdin;
1	1	5	2026-12-30 08:53:30.606302+08
2	1	6	2026-12-30 08:53:30.609884+08
3	1	7	2026-12-30 08:53:30.6128+08
4	1	8	2026-12-30 08:53:30.616031+08
5	1	9	2026-12-30 08:53:30.618929+08
6	2	5	2026-12-30 08:53:30.621871+08
7	2	6	2026-12-30 08:53:30.624789+08
8	2	10	2026-12-30 08:53:30.628247+08
9	3	8	2026-12-30 08:53:30.631257+08
10	3	10	2026-12-30 08:53:30.634275+08
11	3	11	2026-12-30 08:53:30.637162+08
12	3	12	2026-12-30 08:53:30.639939+08
13	4	7	2026-12-30 08:53:30.642765+08
14	4	9	2026-12-30 08:53:30.645188+08
15	4	12	2026-12-30 08:53:30.647927+08
\.


--
-- Data for Name: file_asset; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.file_asset (id, original_name, stored_name, content_type, size_bytes, uploaded_by, created_at) FROM stdin;
\.


--
-- Data for Name: flyway_schema_history; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) FROM stdin;
1	1	init schema	SQL	V1__init_schema.sql	-485013388	campuswork	2026-12-30 08:53:28.134679	154	t
2	2	seed base data	SQL	V2__seed_base_data.sql	187595634	campuswork	2026-12-30 08:53:28.318237	5	t
3	3	assessment schema	SQL	V3__assessment_schema.sql	-369727947	campuswork	2026-12-30 08:53:28.335047	182	t
4	4	file asset	SQL	V4__file_asset.sql	-1804306138	campuswork	2026-12-30 08:53:28.531346	17	t
\.


--
-- Data for Name: grade_appeal; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.grade_appeal (id, submission_id, student_id, reason, status, handle_comment, handled_by, created_at, handled_at) FROM stdin;
\.


--
-- Data for Name: judge_task; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.judge_task (id, submission_id, question_id, code, language, status, verdict, passed_cases, total_cases, message, attempts, created_at, finished_at) FROM stdin;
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
1	5	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 5 / 10。	GRADE_PUBLISHED	f	2026-12-30 08:53:30.81702+08
2	6	成绩已发布：计算机网络随堂测验（已出分）	你的《计算机网络随堂测验（已出分）》成绩为 10 / 10。	GRADE_PUBLISHED	f	2026-12-30 08:53:30.829114+08
\.


--
-- Data for Name: question; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.question (id, type, title, difficulty, knowledge_point, default_score, standard_answer, programming_language, created_by, enabled, created_at, updated_at) FROM stdin;
1	SINGLE_CHOICE	栈这种数据结构的特点是？	EASY	数据结构	5.0	B	\N	3	t	2026-12-30 08:53:30.65438+08	2026-12-30 08:53:30.65438+08
2	SINGLE_CHOICE	在长度为 n 的顺序表中，按索引访问第 i 个元素的时间复杂度是？	EASY	数据结构	5.0	A	\N	3	t	2026-12-30 08:53:30.670251+08	2026-12-30 08:53:30.670251+08
3	SINGLE_CHOICE	HTTP 协议默认使用的端口号是？	EASY	计算机网络	5.0	C	\N	3	t	2026-12-30 08:53:30.685207+08	2026-12-30 08:53:30.685207+08
4	SINGLE_CHOICE	数据库事务的 ACID 特性中，I 表示？	MEDIUM	数据库	5.0	C	\N	3	t	2026-12-30 08:53:30.699247+08	2026-12-30 08:53:30.699247+08
5	MULTIPLE_CHOICE	下列属于进程基本状态的有？	MEDIUM	操作系统	5.0	A,B,C	\N	3	t	2026-12-30 08:53:30.713815+08	2026-12-30 08:53:30.713815+08
6	MULTIPLE_CHOICE	以下属于线性数据结构的有？	MEDIUM	数据结构	5.0	A,B,C	\N	3	t	2026-12-30 08:53:30.731214+08	2026-12-30 08:53:30.731214+08
7	TRUE_FALSE	TCP 是一种面向连接的、可靠的传输层协议。	EASY	计算机网络	5.0	true	\N	3	t	2026-12-30 08:53:30.746475+08	2026-12-30 08:53:30.746475+08
8	TRUE_FALSE	数据库索引越多，写入性能一定越好。	EASY	数据库	5.0	false	\N	3	t	2026-12-30 08:53:30.749985+08	2026-12-30 08:53:30.749985+08
9	FILL_BLANK	SQL 中用于去除查询结果中重复行的关键字是 ____。	EASY	数据库	5.0	DISTINCT	\N	3	t	2026-12-30 08:53:30.752084+08	2026-12-30 08:53:30.752084+08
10	FILL_BLANK	二叉树遍历中，先访问根节点再访问左右子树的遍历方式称为 ____ 遍历。	MEDIUM	数据结构	5.0	先序|前序|先根	\N	3	t	2026-12-30 08:53:30.755478+08	2026-12-30 08:53:30.755478+08
11	SHORT_ANSWER	简述进程与线程的主要区别。	MEDIUM	操作系统	10.0	进程是资源分配的基本单位，线程是 CPU 调度的基本单位；同一进程内的线程共享地址空间与资源，进程之间相互独立；进程切换开销大于线程。	\N	3	t	2026-12-30 08:53:30.758679+08	2026-12-30 08:53:30.758679+08
12	PROGRAMMING	编写一个 Java 程序，在控制台输出 Hello World。	EASY	Java程序设计	10.0	public class Main { public static void main(String[] args) { System.out.println("Hello World"); } }	java	3	t	2026-12-30 08:53:30.761577+08	2026-12-30 08:53:30.761577+08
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
1	3	5	GRADED	2026-12-25 09:08:30.764174+08	2026-12-25 09:18:30.764174+08	1	5.0	0.0	0.0	5.0	demo-sub-1	2026-12-30 08:53:30.806069+08	2026-12-30 08:53:30.806069+08
2	3	6	GRADED	2026-12-25 09:13:30.764174+08	2026-12-25 09:23:30.764174+08	1	10.0	0.0	0.0	10.0	demo-sub-2	2026-12-30 08:53:30.820469+08	2026-12-30 08:53:30.820469+08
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
1	admin	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	系统管理员	\N	\N	t	\N	\N	\N	2026-12-30 08:53:30.508211+08
2	jiaowu	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	教务管理员	\N	\N	t	\N	\N	\N	2026-12-30 08:53:30.514297+08
3	teacher1	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	张明	\N	\N	t	\N	\N	\N	2026-12-30 08:53:30.517064+08
4	teacher2	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	李华	\N	\N	t	\N	\N	\N	2026-12-30 08:53:30.520305+08
5	student1	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	王小明	\N	\N	t	2023010101	1	1	2026-12-30 08:53:30.537131+08
6	student2	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	李思思	\N	\N	t	2023010102	1	1	2026-12-30 08:53:30.543195+08
7	student3	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	张伟	\N	\N	t	2023010103	1	1	2026-12-30 08:53:30.549909+08
8	student4	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	刘洋	\N	\N	t	2023010201	1	2	2026-12-30 08:53:30.556967+08
9	student5	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	陈静	\N	\N	t	2023010202	1	2	2026-12-30 08:53:30.564435+08
10	student6	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	赵磊	\N	\N	t	2023020101	2	3	2026-12-30 08:53:30.570754+08
11	student7	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	孙悦	\N	\N	t	2023020102	2	3	2026-12-30 08:53:30.579185+08
12	student8	$2a$10$eXr8j1Smq/y224qu/4me9.DJZBn4MPG9ffwa5RlzEImNcbShtrcF2	周涛	\N	\N	t	2023030101	3	5	2026-12-30 08:53:30.585316+08
\.


--
-- Data for Name: sys_user_role; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sys_user_role (user_id, role_id) FROM stdin;
1	1
2	2
3	3
4	3
5	4
6	4
7	4
8	4
9	4
10	4
11	4
12	4
\.


--
-- Data for Name: teaching_class; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.teaching_class (id, course_id, semester_id, teacher_id, name, created_at) FROM stdin;
1	1	1	3	数据结构 A 班	2026-12-30 08:53:30.592018+08
2	2	1	3	操作系统 A 班	2026-12-30 08:53:30.596401+08
3	3	1	4	计算机网络 A 班	2026-12-30 08:53:30.59942+08
4	4	1	4	数据库原理 A 班	2026-12-30 08:53:30.602507+08
\.


--
-- Name: answer_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.answer_id_seq', 4, true);


--
-- Name: assessment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.assessment_id_seq', 3, true);


--
-- Name: assessment_question_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.assessment_question_id_seq', 10, true);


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

SELECT pg_catalog.setval('public.enrollment_id_seq', 15, true);


--
-- Name: file_asset_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.file_asset_id_seq', 1, false);


--
-- Name: grade_appeal_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.grade_appeal_id_seq', 1, false);


--
-- Name: judge_task_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.judge_task_id_seq', 1, false);


--
-- Name: major_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.major_id_seq', 4, true);


--
-- Name: notification_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.notification_id_seq', 2, true);


--
-- Name: question_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.question_id_seq', 12, true);


--
-- Name: question_option_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.question_option_id_seq', 24, true);


--
-- Name: semester_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.semester_id_seq', 3, true);


--
-- Name: submission_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.submission_id_seq', 2, true);


--
-- Name: sys_role_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sys_role_id_seq', 4, true);


--
-- Name: sys_user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.sys_user_id_seq', 12, true);


--
-- Name: teaching_class_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.teaching_class_id_seq', 4, true);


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

\unrestrict d1hTHDCTxDagCFGfuic3BD86FHCnszzXfbfHgDWItTV7JLfoWMnGlhm5ZUiUTVC

