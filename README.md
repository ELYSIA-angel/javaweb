# 计算机学科在线作业系统

面向高校教学场景的在线作业与考试平台：支持多角色权限、题库维护、手动/随机组卷、在线作答、自动判分与人工批改、成绩发布、申诉复核、站内通知与文件上传。

- 后端：Spring Boot 4.2.1 + Spring Security（Session）+ JdbcTemplate/JPA + Flyway + PostgreSQL
- 前端：Vue 3 + TypeScript + Vite + Element Plus + Pinia + Vue Router + Axios
- 部署：Docker Compose（PostgreSQL + 后端 + Nginx 前端）

---

## 一、目录结构

```text
JavaWeb/
├── backend/                 # Spring Boot 后端源码（模块化单体）
│   ├── src/main/java/com/campuswork/
│   │   ├── common/          # 统一响应、异常处理、权限工具
│   │   ├── config/          # 安全配置、定时任务
│   │   ├── identity/        # 登录认证、用户角色
│   │   ├── organization/    # 专业、班级、学期、教师（管理员维护）
│   │   ├── curriculum/      # 课程、教学班（管理员维护）
│   │   ├── question/        # 题库（六种题型 CRUD + Excel 导入导出）
│   │   ├── assessment/      # 作业/考试、状态机、组卷策略（手动/随机）
│   │   ├── attempt/         # 取卷、自动保存（乐观锁）、幂等交卷、超时交卷
│   │   ├── grading/         # 判分策略、人工批改、发布成绩、申诉复核
│   │   ├── judging/         # 判题队列与评测适配器（Mock 实现）
│   │   ├── notification/    # 站内通知
│   │   ├── file/            # 文件中心（上传/下载/权限）
│   │   ├── dashboard/       # 首页统计
│   │   └── bootstrap/       # 首次启动演示数据初始化
│   ├── src/main/resources/db/migration/   # Flyway V1~V4 建表与种子数据
│   ├── docker-settings.xml  # 容器构建用 Maven 阿里云镜像
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                # Vue 3 前端源码
│   ├── src/api/             # 接口封装（axios）
│   ├── src/views/           # 页面：题库、作业考试、作答、成绩、申诉、通知、文件、组织、课程
│   ├── src/layout/          # 主布局与菜单
│   ├── nginx.conf           # 前端容器 Nginx 配置（/api 反向代理、上传大小限制）
│   ├── Dockerfile
│   └── package.json
├── database/
│   └── campuswork.sql       # PostgreSQL 数据库完整备份（结构 + 演示数据）
├── scripts/                 # 本地开发/构建/冒烟/容器启停脚本
│   ├── dev-all.ps1          # 本地开发一键启动（便携 PostgreSQL + 后端 + 前端）
│   ├── dev-db.ps1 / env-setup.ps1 / InitDb.java  # 本地数据库辅助
│   ├── dev-backend.ps1 / dev-frontend.ps1 / build.ps1
│   ├── smoke-api.ps1        # 全链路接口冒烟脚本
│   └── docker-start.ps1 / docker-stop.ps1        # Docker 一键构建启动 / 停止
├── docs/
│   ├── run-guide.md         # 运行手册（本地开发、演示账号、Docker 部署、验收路径）
│   ├── demo-data.md         # 演示数据清单与分角色演示路径
│   ├── stage0-framework.md  # 框架设计思考记录
│   └── report/              # 设计报告、AI 使用说明与对话记录（Markdown / Word / PDF）
├── docker-compose.yml       # postgres + backend + frontend 编排
├── .env.example             # 部署参数示例（POSTGRES_PASSWORD / POSTGRES_PORT / HTTP_PORT）
├── .gitignore
└── README.md
```

---

## 二、快速开始

### 方式一：Docker Compose（推荐，演示/验收用）

前置：已安装并启动 Docker Desktop。

```powershell
cd F:\traeWork\JavaWeb
docker compose up -d --build        # 首次构建约 2 分钟（视网络而定）
docker compose ps                   # 3 个容器：postgres/backend healthy，frontend running
```

也可以使用一键脚本（自动生成 `.env`、构建并启动）：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\docker-start.ps1
```

启动后访问：

- 前端：http://localhost （`HTTP_PORT` 可改，默认 80）
- 健康检查：http://localhost/actuator/health 应返回 `{"status":"UP"}`

常用运维命令：

```powershell
docker compose logs -f backend      # 查看后端日志
docker compose stop                 # 停止容器（保留数据）
docker compose start                # 重新启动
docker compose down                 # 移除容器（保留 pgdata、uploads 数据卷）
docker compose down -v              # 移除容器并清空数据（慎用）
powershell -ExecutionPolicy Bypass -File scripts\docker-stop.ps1   # 一键停止
```

端口说明：前端 80、PostgreSQL 宿主机 5433（容器内 5432）；后端 8080 仅在 compose 内部网络暴露。

### 方式二：本地开发启动（Windows）

需要 JDK 21+、Node.js 18+；数据库使用脚本自动下载的便携版 PostgreSQL（不依赖 Docker）。

```powershell
powershell -ExecutionPolicy Bypass -File scripts\dev-all.ps1
```

后端 http://localhost:8080 ，前端 http://localhost:5173 （Vite 代理 `/api` 到 8080）。
分步命令（`scripts\env-setup.ps1`、`scripts\dev-db.ps1`、`scripts\dev-backend.ps1`、`scripts\dev-frontend.ps1`、`scripts\build.ps1`）见 [docs/run-guide.md](docs/run-guide.md)。

---

## 三、演示账号

统一密码：`123456`

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| `admin` | 超级管理员 | 全部功能；专业/班级/课程/教学班维护 |
| `jiaowu` | 教务管理员 | 专业/班级/课程/教学班维护 |
| `teacher1`（张明） | 教师 | 数据结构 A 班、操作系统 A 班、操作系统 B 班（上学期） |
| `teacher2`（李华） | 教师 | 计算机网络 A 班、数据库原理 A 班、计算机网络 B 班（上学期） |
| `teacher3`（王芳） | 教师 | Java程序设计 A 班、算法设计与分析 A 班 |
| `teacher4`（赵强） | 教师 | 人工智能导论 A 班、机器学习基础 A 班 |
| `student1` ~ `student24` | 学生 | 6 个行政班每班 4 人，覆盖 4 个专业 |

首次空库启动时由 Flyway 建表（V1~V4），并自动写入完整演示数据：

- **人员与组织**：30 个账号（1 超管、1 教务、4 教师、24 学生）、4 个专业、6 个班级、8 门课程、10 个教学班（含 2 个上学期教学班）、67 条选课记录。
- **题库**：36 道题（单选 10、多选 6、判断 6、填空 6、简答 4、编程 4），覆盖 8 门课程知识点与三级难度，创建人分布在 4 位教师。
- **作业/考试**：14 份，覆盖 10 个教学班与全部状态：草稿 2、已发布待开考 2、进行中 2、已截止待批改 2、批改中 1、已批改待发布 1、已出分 3、已归档 2（含上学期历史数据）。
- **作答与判分**：51 份提交（作答中 2、待批改 9、已判分 40）、209 条作答明细；16 条编程题判题任务覆盖 5 种评测结果（通过、答案错误、编译错误、超时、运行错误）。
- **成绩闭环**：8 条申诉（待处理 3、已通过 3、已驳回 2）、71 条站内通知（已读 21 / 未读 50）、5 个真实可下载的演示文件（归属管理员/教师/学生）。

更详细的清单与分角色演示路径见 [docs/demo-data.md](docs/demo-data.md)。

---

## 四、数据库说明

- 数据库：PostgreSQL 16，库名 `campuswork`，账号/密码 `campuswork / campuswork`（容器内网地址 `postgres:5432`；宿主机映射 `localhost:5433`）。
- 表结构版本管理：Flyway 迁移脚本位于 `backend/src/main/resources/db/migration/`（V1 基础组织与用户、V2 种子数据、V3 作业考试业务表、V4 文件表）。
- 完整备份文件：`database/campuswork.sql`（2026-12-30 导出，约 125 KB，包含当前运行库的结构、Flyway 记录与全量演示数据：30 账号、36 题、14 份作业考试、51 份提交等，20 张表；已实际验证可完整恢复）。
- 还原方式（Docker 部署环境，项目根目录执行）：

```powershell
Get-Content database\campuswork.sql -Raw -Encoding UTF8 | docker exec -i campuswork-postgres-1 psql -U campuswork -d campuswork
```

  > 若数据库为空且不需要导入备份，直接 `docker compose up -d` 即可，系统会自动建表并生成演示数据。
- 本地重新导出备份（Docker 运行中）：

```powershell
docker exec campuswork-postgres-1 sh -c "pg_dump -U campuswork -d campuswork --no-owner --no-privileges --clean --if-exists -f /tmp/campuswork.sql"
docker cp campuswork-postgres-1:/tmp/campuswork.sql database/campuswork.sql
```

---

## 五、功能与设计要点

**核心业务流程**：题库 → 组卷（手动勾选 / 随机抽题）→ 发布（开始时间到自动进入进行中）→ 学生作答（倒计时、题号导航、自动保存、超时自动交卷）→ 交卷（幂等）→ 客观题自动判分 / 编程题异步判题 / 主观题人工批改 → 发布成绩 → 学生查看与申请复核 → 教师处理并调整分数 → 通知 → 归档。

**设计模式与关键技术**：

| 关注点 | 实现 |
| --- | --- |
| 判分策略 | `GradingStrategy` 接口 + 单选/多选/判断/填空策略 + `GradingStrategyRegistry` 注册表 |
| 组卷策略 | `PaperAssemblyStrategy`：`MANUAL` 手动 / `RANDOM` 随机（按题型、难度、知识点、数量抽题） |
| 状态机 | `AssessmentStatus` 枚举与迁移表：DRAFT → PUBLISHED → RUNNING → CLOSED → GRADING → GRADED → ARCHIVED |
| 自动保存并发控制 | `submission.version` 乐观锁，版本冲突返回提示，前端串行保存 |
| 幂等交卷 | `SubmitRequest.requestId` 去重，重复提交返回同一结果（`alreadySubmitted`） |
| 异步判题 | `judge_task` 表 + 定时 `JudgeWorker` 生产者-消费者；`JudgeAdapter` 适配器（当前 `MockJudgeAdapter`） |
| 定时状态同步 | 到点自动开考、过期自动收卷（后台定时任务） |
| 认证与权限 | Spring Security Session（Cookie `CW_SESSION`），`AuthUtils` 统一角色校验；管理员专属维护接口 |
| Excel 导入导出 | Apache POI：题库模板下载、导入逐行校验、按筛选条件导出 |
| 文件上传 | 元数据表 `file_asset` + 本地磁盘存储（容器卷 `uploads`），扩展名白名单、大小限制 20MB、属主/管理员权限 |

**编程题 Mock 判题规则**（`MockJudgeAdapter`，用于演示异步判题链路）：

| 代码内容 | 结果 |
| --- | --- |
| 空代码或含 `SYNTAX_ERROR` | 编译错误（0 分） |
| 含 `TIMEOUT` | 时间超限（0 分） |
| 含 `RUNTIME_ERROR` | 运行错误（0 分） |
| 含 `WRONG` | 答案错误（得 1/3 分） |
| 其他 | 通过（满分） |

---

## 六、验证方式

```powershell
# 接口全链路冒烟（后端启动后执行，默认针对 http://localhost:8080；容器部署同样适用）
powershell -ExecutionPolicy Bypass -File scripts\smoke-api.ps1

# 前端类型检查与构建
cd frontend
npm run build
```

冒烟脚本覆盖：登录/登出/401、角色菜单、RBAC 越权、题库 CRUD、手动组卷、发布、学生取卷、自动保存与乐观锁冲突、幂等交卷、收卷、异步判题、人工批改、发布成绩、申诉与复核改分、通知、归档。

更详细的运行与验收说明见 [docs/run-guide.md](docs/run-guide.md)。

---

## 七、说明与边界

- 编程题评测目前为 Mock 实现，未接入真实代码沙箱；替换 `JudgeAdapter` 实现即可接入。
- 组织管理中专业、班级、课程、教学班支持管理员维护；选课关系、用户账号管理目前由初始化数据提供，未提供维护界面。
- 前端已完成桌面端适配；窄屏响应式仅主布局做了基础折叠处理，后续可继续完善。
- 请勿将真实密码、密钥提交到公开仓库；`.env` 已加入 `.gitignore`。
