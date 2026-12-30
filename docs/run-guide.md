# 计算机在线作业与考试系统 · 运行手册

> 技术栈：Spring Boot 4.2.1（Java 21 编译，兼容更高版本 JDK）+ Spring Security 7 Session + JPA/JdbcTemplate + Flyway + PostgreSQL ｜ Vue 3 + TypeScript + Vite + Element Plus + Pinia
> 架构：模块化单体 + 前后端分离；设计模式：判分策略注册表、组卷策略（手动/随机）、状态机、乐观锁自动保存、幂等交卷、判题生产者-消费者、评测适配器、通知。

---

## 1. 一分钟启动（Windows 本地开发）

```powershell
# 在项目根目录执行；首次会自动下载便携版 PostgreSQL 并初始化数据库
powershell -ExecutionPolicy Bypass -File scripts\dev-all.ps1
```

脚本会依次完成：检查/安装本地 PostgreSQL → 启动数据库（5432）→ 构建后端 → 创建数据库 → 新开两个窗口启动后端（8080）和前端（5173）。

浏览器打开 **http://localhost:5173** 即可使用。

### 分步命令

| 操作 | 命令 |
| --- | --- |
| 初始化/检查本地 PostgreSQL 环境 | `powershell -ExecutionPolicy Bypass -File scripts\env-setup.ps1` |
| 启动 / 停止 / 查看 / 重置数据库 | `powershell -ExecutionPolicy Bypass -File scripts\dev-db.ps1 start\|stop\|status\|reset` |
| 启动后端 | `powershell -ExecutionPolicy Bypass -File scripts\dev-backend.ps1` |
| 启动前端 | `powershell -ExecutionPolicy Bypass -File scripts\dev-frontend.ps1` |
| 构建后端 jar + 前端静态资源 | `powershell -ExecutionPolicy Bypass -File scripts\build.ps1` |
| 全链路接口冒烟（需后端已启动） | `powershell -ExecutionPolicy Bypass -File scripts\smoke-api.ps1` |

> 重置为空白数据库：先停止后端，执行 `scripts\dev-db.ps1 reset`，再执行 `java -cp <postgresql-*.jar> scripts\InitDb.java reset`（`dev-all.ps1` 会自动创建库）。后端启动时由 Flyway 建表（V1~V4），并在空库上自动写入演示数据。

### 本地环境说明

- 为了不依赖 Docker / 管理员权限，本地使用 zonky 便携版 PostgreSQL，数据目录为 `%USERPROFILE%\.local\share\campuswork\pgdata`。
- 数据库：`postgresql://localhost:5432/campuswork`，用户/密码：`campuswork` / `campuswork`（trust 认证）。可用环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖。
- 后端默认端口 8080，前端 Vite 端口 5173，代理 `/api` → `http://localhost:8080`。
- 上传文件默认保存在后端启动目录下的 `uploads/`，可用环境变量 `APP_UPLOAD_DIR` 指定绝对路径；单个文件上限 20MB。

---

## 2. 演示账号与演示数据

统一密码：`123456`

| 账号 | 角色 | 说明 |
| --- | --- | --- |
| `admin` | 超级管理员 | 全系统可见；专业/班级/课程/教学班的维护权限 |
| `jiaowu` | 教务管理员 | 专业/班级/课程/教学班维护权限 |
| `teacher1`（张明） | 教师 | 数据结构 A 班、操作系统 A 班、操作系统 B 班（上学期） |
| `teacher2`（李华） | 教师 | 计算机网络 A 班、数据库原理 A 班、计算机网络 B 班（上学期） |
| `teacher3`（王芳） | 教师 | Java程序设计 A 班、算法设计与分析 A 班 |
| `teacher4`（赵强） | 教师 | 人工智能导论 A 班、机器学习基础 A 班 |
| `student1` ~ `student24` | 学生 | 6 个行政班每班 4 人，覆盖 4 个专业 |

### 首次启动自动写入的演示数据

数据总览（空库首次启动时自动生成，重置数据卷后自动重建）：

- 30 个账号（1 超管、1 教务、4 教师、24 学生）、4 专业、6 班级、8 课程、10 教学班（含 2 个上学期教学班）、67 条选课。
- 36 道题（单选 10、多选 6、判断 6、填空 6、简答 4、编程 4），创建人分布在 4 位教师。
- 14 份作业/考试：草稿 2、已发布待开考 2、进行中 2、已截止待批改 2、批改中 1、已批改待发布 1、已出分 3、已归档 2。
- 51 份提交（作答中 2、待批改 9、已判分 40）、209 条作答明细、16 条判题任务（覆盖 5 种评测结果）。
- 8 条申诉（待处理 3、已通过 3、已驳回 2）、71 条站内通知（已读/未读混合）、5 个可下载演示文件。

分角色演示路径与完整清单见 [demo-data.md](demo-data.md)。

---

## 3. 业务全流程（验收路径）

1. **教师**：题库管理（六种题型、筛选、增删改、Excel 导入导出）→ 作业与考试新建（手动勾选题目或随机组卷）→ 发布（到开始时间自动进入进行中）→ 结束收卷 → 提交/批改 → 发布成绩 → 归档。
2. **学生**：作业与考试 → 进入作答（倒计时、题号导航、自动保存带乐观锁）→ 交卷（`requestId` 幂等，重复提交返回同一结果；超时自动交卷）→ 客观题自动判分，编程题进入异步 `judge_task` 队列，待教师批改主观题。
3. **成绩闭环**：教师批改主观题并重新计算总分 → 收卷后发布成绩 → 学生查看成绩与答卷 → 学生申请复核 → 教师受理/驳回并调整主观题分数 → 结果通过站内通知送达。
4. **状态机**：`DRAFT → PUBLISHED → RUNNING → CLOSED → GRADING → GRADED → ARCHIVED`（后台定时任务同步到点开考/过期收卷）。

### 3.1 管理员维护（专业 / 班级 / 课程 / 教学班）

- 仅 `SUPER_ADMIN`、`EDU_ADMIN` 可见「新建 / 编辑 / 删除」按钮并调用对应写接口；教师、学生仅可只读查看。
- 专业：代码唯一（自动转大写）；专业下有班级或用户时禁止删除。
- 班级：同一专业下名称唯一；班级下有学生时禁止删除。
- 课程：代码唯一；被教学班引用时禁止删除。
- 教学班：同一学期下名称唯一；任课教师必须为教师角色；已有作业/考试时禁止删除。

### 3.2 文件中心

- 菜单「文件中心」：所有登录用户可上传文件（单个 ≤ 20MB），支持图片、PDF、Office 文档、压缩包、文本、常见代码文件等；不允许可执行文件等危险扩展名。
- 普通用户只能查看/下载/删除自己上传的文件；管理员可管理全部文件。下载走 `/api/files/{id}/download`。

### 3.3 题库 Excel 导入导出

- 题库管理页右上角：「下载模板」「导入 Excel」「导出 Excel」「新建题目」。
- 导出：按当前筛选条件（题型/难度/关键字）导出全部匹配题目为 `.xlsx`。
- 导入：上传 `.xlsx`，逐行校验并导入；失败的题目不会影响其他行，弹窗展示成功/失败数量及每行失败原因。
- 模板列：题型、题干、难度、知识点、默认分值、选项A~选项F、标准答案、编程语言；模板内附「填写说明」工作表。
- 支持中文题型/难度（单选题、多选题、判断题、填空题、简答题、编程题；简单、中等、困难）或英文枚举；选择题答案填选项字母（多选英文逗号分隔），判断题填正确/错误。

### 3.4 随机组卷实测方法

#### 界面操作

1. 使用 `teacher1 / 123456` 登录 → 左侧「作业与考试」→ 右上「新建作业/考试」。
2. 标题填「随机组卷实测」；类型选「考试」；教学班选「数据结构 A 班」；时间窗口选择从当前时间之后到未来某时刻（或开始早于现在、结束晚于现在）。
3. 「组卷方式」切换为「随机组卷」：题型选「单选题」、难度选「简单」、知识点留空、抽题数量 3、试卷总分 100。
4. 点击「保存」→ 提示保存成功，列表出现草稿「随机组卷实测」。
5. 点击该行「查看」进入试卷详情：应显示 3 道题、总分 100，每题分值 33.3 / 33.3 / 33.4（无法整除的差额计入最后一题）；若把抽题数量改为 2、总分 20，则每题 10 分。
6. 再次新建一条：组卷方式「随机组卷」，知识点填「不存在的知识点XYZ」→ 保存时提示「没有符合随机组卷规则的题目」，验证无匹配题目时的保护。
7. 草稿试卷可在列表点「编辑」重新随机抽题后再保存，或点「删除」清理。

> 说明：随机组卷仅在草稿状态可编辑/删除；发布后学生可见，后续收卷、批改流程与手动组卷一致。

#### 接口实测（PowerShell，需后端已启动）

```powershell
$base = 'http://127.0.0.1:8080'
$s = $null
Invoke-WebRequest -UseBasicParsing -Uri "$base/api/auth/login" -Method Post `
  -ContentType 'application/json' -Body '{"username":"teacher1","password":"123456"}' -SessionVariable s | Out-Null

$body = @{
  title = '随机组卷-接口实测'; type = 'EXAM'; teachingClassId = 1
  startTime = (Get-Date).ToUniversalTime().AddHours(1).ToString('yyyy-MM-ddTHH:mm:ssZ')
  endTime   = (Get-Date).ToUniversalTime().AddHours(3).ToString('yyyy-MM-ddTHH:mm:ssZ')
  durationMinutes = 60; totalScore = 100; assembly = 'RANDOM'
  randomRule = @{ count = 3 }   # 可加 type / difficulty / knowledgePoint
} | ConvertTo-Json

$resp = Invoke-WebRequest -UseBasicParsing -Uri "$base/api/assessments" -Method Post `
  -ContentType 'application/json' -Body ([Text.Encoding]::UTF8.GetBytes($body)) -WebSession $s
$data = ([Text.Encoding]::UTF8.GetString($resp.RawContentStream.ToArray()) | ConvertFrom-Json).data
$data.assessment | Select-Object id, title, status, totalScore, questionCount
$data.questions | Format-Table questionId, type, typeLabel, score
# 清理：Invoke-WebRequest -UseBasicParsing -Uri "$base/api/assessments/$($data.assessment.id)" -Method Delete -WebSession $s
```

预期：`status = DRAFT`、`questionCount = 3`、`totalScore = 100`，各题分值合计 100（33.3/33.3/33.4）。

### 3.5 编程题 Mock 评测

当前使用 `MockJudgeAdapter`（非真实沙箱），提交后数秒内异步出结果：

| 代码内容 | 结果 |
| --- | --- |
| 空代码或包含 `SYNTAX_ERROR` | COMPILE_ERROR（0 分） |
| 包含 `TIMEOUT` | 时间超限（0 分） |
| 包含 `RUNTIME_ERROR` | 运行错误（0 分） |
| 包含 `WRONG` | 答案错误（得 1/3 分） |
| 其他 | ACCEPTED（满分） |

后续只需实现 `JudgeAdapter` 并替换 Bean，即可接入 Docker 沙箱或 Judge0，业务层无需改动。

---

## 4. Docker 实际部署指南（Windows 11）

### 4.1 安装包与下载路径

- 已下载到本机的安装包：`C:\Users\11435\.local\share\campuswork\downloads\Docker Desktop Installer.exe`（版本 4.103.0 / build 249122，591 MB，SHA256 已校验与官方一致）
- 官方下载地址：https://desktop.docker.com/win/main/amd64/249122/Docker%20Desktop%20Installer.exe
- 国内镜像下载地址（本机网络直连官方地址会重置连接，实测该 GitHub 镜像仓库可用，文件与官方同版本、SHA256 完全一致）：
  https://github.com/tech-shrimp/docker_installer/releases/download/latest/docker_desktop_installer_windows_x86_64.exe
- 最新版入口：https://www.docker.com/products/docker-desktop/
- 或使用 winget（管理员终端）：`winget install -e --id Docker.DockerDesktop`
- 安装包 SHA256：`f4466956220afa71a3faaba6ee37b695dba9ec5e26f8e59081556f107dd9f81a`（可用 `Get-FileHash "$env:USERPROFILE\.local\share\campuswork\downloads\Docker Desktop Installer.exe" -Algorithm SHA256` 复核）

前置条件：Windows 11 专业版（本机 Build 22631）、管理员权限、WSL2 或 Hyper-V、C 盘足够空间（建议 ≥ 20 GB）。

本机现状：未安装 Docker，WSL 尚未启用。请先用管理员 PowerShell 执行：

```powershell
wsl --install --no-distribution
```

按提示重启电脑。若 WSL 安装不便，安装 Docker Desktop 时可取消勾选 “Use WSL 2 instead of Hyper-V”，改用 Hyper-V 后端（本机虚拟化已开启）。

### 4.2 安装步骤（需要管理员权限）

1. 双击安装包，或在管理员 PowerShell 执行：
   ```powershell
   Start-Process -FilePath "$env:USERPROFILE\.local\share\campuswork\downloads\Docker Desktop Installer.exe" -Verb RunAs
   ```
   勾选 “Use WSL 2 instead of Hyper-V”（未装 WSL2 时先完成上一节），安装完成后按提示重启 / 重新登录。
2. 启动 Docker Desktop，等待引擎状态变为 “Engine running”。
3. 在普通 PowerShell 验证：
   ```powershell
   docker version
   docker compose version
   ```

### 4.3 一键部署本项目

```powershell
# 在项目根目录执行
powershell -ExecutionPolicy Bypass -File scripts\docker-start.ps1
```

脚本流程：检查 docker 命令与引擎状态 → 不存在 `.env` 时从 `.env.example` 生成 → `docker compose up -d --build` → 输出 `docker compose ps` 与访问地址。

等价手工命令：

```powershell
Copy-Item .env.example .env
docker compose up -d --build
docker compose ps
docker compose logs -f backend
```

验收：

- 前端：http://localhost （端口由 `.env` 的 `HTTP_PORT` 控制，默认 80）
- 健康检查：http://localhost/actuator/health 返回 `UP`
- 账号：`admin` / `teacher1` / `student1`，密码 `123456`
- 数据卷：`pgdata`（数据库）、`uploads`（上传文件）；`docker compose down` 保留数据，`docker compose down -v` 才会清空。

停止 / 重启：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\docker-stop.ps1   # 停止并移除容器（保留数据）
docker compose start                                               # 重新启动已有容器
docker compose up -d --build                                       # 代码更新后重新构建并启动
```

端口说明（与本地开发服务不冲突）：前端映射宿主机 80（`HTTP_PORT`）；PostgreSQL 映射宿主机 5433（`POSTGRES_PORT`）；后端 8080 仅在 compose 内部网络，不占宿主机 8080。因此本地开发占用的 5432/8080/5173 无需停止。

### 4.4 构建与网络说明

- 后端镜像构建使用 `backend/docker-settings.xml`（阿里云 Maven 镜像）；前端镜像默认使用 `https://registry.npmmirror.com`，可 `--build-arg NPM_REGISTRY=...` 覆盖。
- 基础镜像（maven、eclipse-temurin、node、nginx、postgres）来自 Docker Hub；若拉取超时，在 Docker Desktop → Settings → Docker Engine 中配置 `registry-mirrors` 后 Apply & restart。
- 项目路径含中文，若构建上下文报路径错误，可把项目复制到纯英文路径（如 `C:\campuswork`）后重试 `docker compose up -d --build`。
- 本机未安装 Docker，因此上述镜像构建未在本机实跑；首次构建如报错，请把 `docker compose build` 的控制台输出发我排查。

---

## 5. 目录结构

```
backend/                 Spring Boot 后端（模块化单体）
  src/main/java/com/campuswork/
    common/ config/ identity/ organization/ curriculum/
    question/ assessment/ attempt/ grading/ judging/ notification/ dashboard/ file/ bootstrap/
  src/main/resources/db/migration/   Flyway V1~V4
frontend/                Vue 3 前端
  src/api/ types/ router/ stores/ layout/ views/{question,assessment,grading,file,org,curriculum}/
scripts/                 本地环境、启动、构建、冒烟脚本
docs/                    stage0-framework.md（框架设计）、run-guide.md（本文件）
docker-compose.yml       容器化部署
```

---

## 6. 已验证项与边界

- 后端：`scripts\smoke-api.ps1` 34 项接口检查（登录、RBAC、题库 CRUD、手动组卷、发布、取卷、自动保存、乐观锁冲突、幂等交卷、收卷、异步判题、人工批改、发布成绩、申诉与改分、通知、归档）全部通过。
- 新增能力接口已逐项验证：管理员对专业/班级/课程/教学班增删改与引用保护、非管理员越权拒绝；随机组卷 3 组用例（不限条件 / 限定单选+简单 / 无匹配题目）；文件上传下载、扩展名白名单、越权访问拦截；题库模板下载、导入、按条件导出、导出文件回导、非 xlsx 拒绝、RBAC。
- 前端：`npm run build`（vue-tsc 类型检查 + Vite 构建）通过；浏览器验证了管理员专业新建/删除、教师题库导入导出按钮、文件中心页、非管理员不显示管理按钮。
- 当前边界：编程题未接入真实沙箱；Docker 配置待有 Docker 环境实跑；未实现撤回/重置密码/防切屏等扩展。
