# AI 使用说明与对话记录

**项目：计算机学科在线作业系统（CampusWork）**

> 说明：本文档为课程大作业提交材料之一，用于如实说明本项目在设计、开发、测试与部署过程中使用了哪些 AI 工具、分别用于什么功能、如何人工核验，并附上可访问的对话记录。

---

## 一、使用的 AI 工具概览

| 序号 | AI 工具 | 使用形式 | 在本项目中的主要用途 |
| --- | --- | --- | --- |
| 1 | **Trae CN 内置 AI 编程助手**（会话环境显示模型：DeepSeek-V4.1-Flash） | IDE/桌面端智能体，读取工作区文件、执行命令、编辑代码 | 需求梳理与方案规划、架构与设计模式设计、数据库建模、后端与前端代码实现、调试排错、测试脚本与文档编写 |
| 2 | **DeepSeek 网页对话**（分享对话 1） | 网页问答（分享链接） | Windows 下 Node 版本管理工具 fnm 与 PowerShell PATH 环境配置排错 |
| 3 | **DeepSeek 网页对话**（分享对话 2） | 网页问答（分享链接） | Docker 演示部署方案咨询（Docker Desktop 安装、WSL 更新、Compose 多容器编排、国内镜像加速） |
| 4 | **dsh agent 历史对话**（本人前期整理提供） | 文本记录 | 提供“策略模式/适配器/生产者-消费者/状态机”等设计思路参考，已整理为 `docs/stage0-framework.md`（八步思考过程与模式裁剪） |

> 特别说明：本系统**运行时不调用任何大模型**，不是“AI 判分”系统；系统内的编程题评测为基于规则的 Mock 适配器（`MockJudgeAdapter`），用于演示异步判题链路，未接入 LLM。

---

## 二、AI 在各开发环节的具体用途

| 阶段 | AI 参与内容 | 人工决策与核验 |
| --- | --- | --- |
| 需求与范围 | 阅读需求材料与前期 dsh 对话，提炼角色、业务主线、范围边界与分期计划；对照大作业要求（Spring Boot 4 + Vue 3、测试数据、Docker、GitHub）查漏 | 本人确认技术栈（PostgreSQL）、确定编程题先做 Mock 跳过真实沙箱、明确“先配通环境再完成系统” |
| 架构与设计模式 | 提出模块化单体 + 轻量 DDD 分包；按痛点选择判分策略、组卷策略、状态机、乐观锁、幂等交卷、生产者-消费者、适配器等模式；输出框架设计文档 | 审查模式是否过度设计；确定判分策略、组卷策略、状态机、判题队列的服务边界与表结构 |
| 数据库设计 | 生成 4 个 Flyway 迁移脚本（19 张业务表、索引、唯一约束、外键）与演示初始化逻辑 | 在真实 PostgreSQL 上执行迁移验证；排查并修复 Spring Boot 4 下 Flyway 未自动配置问题 |
| 后端实现 | 生成各模块 Controller/Service/DTO/策略/Worker 代码与参数校验、权限控制、异常处理 | 编译打包、逐项接口冒烟验证；修复 SQL `coalesce` 二义性、非法状态迁移、判分汇总等问题 |
| 前端实现 | 生成 17 个 Vue 页面、路由守卫、API 封装、类型定义、Element Plus 表单与交互逻辑（倒计时、自动保存队列、批改/申诉页面等） | `npm run build`（vue-tsc）类型检查通过；浏览器实际操作验证关键页面与自动保存提示 |
| 测试 | 编写 `smoke-api.ps1` 全链路接口冒烟脚本与 38 项扩展检查（CRUD、随机组卷、文件、Excel） | 在真实运行的后端 + PostgreSQL 上执行，全部通过；修正脚本中文编码（UTF-8 BOM）与断言顺序问题 |
| 部署与运维 | 编写 Dockerfile、docker-compose.yml、Nginx 配置、`.env`、启停脚本；排查镜像拉取与端口冲突、脚本双 BOM 等问题 | 本机安装 Docker Desktop 并实际构建运行三容器；验收健康检查、登录、文件下载与数据重建 |
| 演示数据 | 设计并实现覆盖多角色/多专业/多班级/多课程/全状态的初始化器（36 题、14 份试卷、51 份提交、8 条申诉、71 条通知、5 个文件） | 校验 SQL 分布与接口返回；验证数据库备份可恢复；确认数据与判分规则一致 |
| 文档与报告 | 起草 README、运行手册、演示数据清单、数据库备份说明、本设计报告与 AI 使用说明 | 本人审阅、修正与定稿 |

---

## 三、DeepSeek 网页对话记录

### 对话 1：Windows 下 fnm 与 PowerShell 环境配置排错

- **分享链接**：https://chat.deepseek.com/share/utrzrug4m5ioeepvrr
- **对话背景**：在 Windows 11 上为本项目准备前端 Node 环境时，PowerShell 无法识别 `fnm` 命令、无法识别 `powershell` 命令，`winget` 也不可用。
- **用户提问要点**：
  1. 执行 `fnm env --use-on-cd | Out-String | Invoke-Expression` 报错 `ObjectNotFound: (fnm:String)`；
  2. 执行 `powershell -ExecutionPolicy Bypass -File scripts\dev-all.ps1` 时报找不到 `powershell` 命令；
  3. PATH 中 `C:\Users\11435\.local\share\fnm` 目录实际不存在；
  4. 尝试 `winget install Schniz.fnm` 时 `winget` 同样无法识别。
- **DeepSeek 回答要点**：
  1. 诊断 PATH 中配置的是不存在的空路径，建议用 `Get-Command fnm` / `where.exe fnm` 确认真实位置；
  2. **方案一（推荐）**：直接从 GitHub 下载 `fnm-windows.zip`，解压到 `C:\Tools\fnm`，手动加入 PATH，并在 PowerShell `$PROFILE` 中追加 `fnm env --use-on-cd --shell powershell | Out-String | Invoke-Expression`；
  3. **方案二**：通过 Microsoft Store 修复“应用安装程序”或离线安装 winget-cli，再安装 fnm；
  4. 补充介绍了 PowerShell 7.6 的新特性（基于 .NET 10、命令补全增强等）。
- **代表性摘录**：

  > 用户报错：“fnm : 无法将‘fnm’项识别为 cmdlet、函数、脚本文件或可运行程序的名称……”

  > AI 诊断：“你之前 PATH 里配置的 C:\Users\11435\.local\share\fnm 是一个并不存在的‘空路径’，所以 PowerShell 当然找不到 fnm 命令。”

  > AI 方案：“方案一：直接下载 fnm 手动安装（推荐）……在 C:\Tools\fnm 创建一个目录，并下载、解压最新版的 fnm。”

  > 用户结果反馈：“C:\Tools\fnm\fnm.exe --version …… fnm 1.39.0”（安装成功）

- **对本项目的作用**：按建议手动安装 fnm 1.39.0 并配置 PowerShell 文件后，Node 环境正常，前端依赖安装与 Vite 构建得以进行。该对话属于**开发环境准备阶段**的排错参考。

### 对话 2：Docker 部署演示方案咨询

- **分享链接**：https://chat.deepseek.com/share/zlqjv3orrrwghh3kri
- **对话背景**：大作业要求“项目部署在 Docker 中演示”，向 DeepSeek 咨询从安装 Docker 到部署项目的完整路径。
- **用户提问要点**：
  1. “怎么部署在 docker 中演示”；
  2. “我需要先从下载 docker 开始”；
  3. 遇到 “WSL needs updating” 报错；
  4. 要求“一步一步进行，步骤你自己存起来，在我完成一个步骤再把下一个步骤输出”；
  5. 询问 WSL 更新安装包位置并提供 `wsl --version`、`docker version` 输出。
- **DeepSeek 回答要点**：
  1. Docker 部署核心思路是“**打包环境，一键启动**”，把应用及依赖打包为镜像，解决“在我电脑上能跑”的问题；
  2. 单容器部署：编写 Dockerfile（推荐多阶段构建减小体积），`docker build` + `docker run -p`；
  3. 多容器部署：用 `docker-compose.yml` 编排应用与数据库，`docker compose up -d` 一键启动；
  4. Docker Desktop 安装：Windows 推荐 WSL 2 后端，给出安装与验证步骤；
  5. 国内网络：推荐配置 `registry-mirrors`（如 `docker.1ms.run`、`docker.m.daocloud.io`）；
  6. WSL 更新：自动更新不可用时，从 WSL GitHub Releases 下载最新 `wsl.2.x.x.x64.msi` 手动安装。
- **代表性摘录**：

  > “将项目部署到 Docker 中进行演示，核心思路是‘打包环境，一键启动’。Docker 能将你的应用及其所有依赖打包成一个独立的镜像，在任何安装了 Docker 的机器上都能以相同的方式运行。”

  > Docker Compose 示例（服务编排 + `depends_on` + `volumes`）：

  > ```yaml
  > services:
  >   app:
  >     build: .
  >     ports:
  >       - "8080:8080"
  >     depends_on:
  >       db:
  >         condition: service_healthy
  >   db:
  >     image: mysql:8.0
  >     volumes:
  >       - db_data:/var/lib/mysql
  > ```

  > “既然自动更新走不通，我们直接手动安装最新版 WSL……在浏览器中打开 WSL GitHub Releases 页面，找到最新 `wsl.2.x.x.x64.msi` 下载并安装。”

- **对本项目的作用**：确立了本项目的 Docker 方案——三容器编排（PostgreSQL + 后端 + Nginx 前端）、多阶段构建、健康检查依赖、镜像加速配置；实际部署文件（`docker-compose.yml`、前后端 `Dockerfile`、`nginx.conf`、`scripts/docker-start.ps1`）据此结合实际环境编写，并补充了端口避让（PostgreSQL 宿主机 5433、前端 80）等细节。

---

## 四、Trae CN 智能体会话记录摘要

本项目的主要编码、调试与验证由 Trae CN 内置 AI 助手完成。完整会话保存在本机 Trae CN 客户端中（可导出），以下按阶段摘录关键节点，说明“AI 提出 → 本人决策/执行 → 验证结果”的协作过程。

| 阶段 | 需求/问题 | AI 的处理 | 本人口径与验证结果 |
| --- | --- | --- | --- |
| 框架设计 | 阅读前期 dsh 对话与作业要求，先设计模糊框架 | 提炼 8 个可复用观点，输出 `docs/stage0-framework.md`：模块化单体、模式按痛点使用、并发底线、P0~P5 路线 | 本人确认“先配通环境，再完成整个系统”；选择 PostgreSQL |
| 环境配置 | 本机无 Docker、PostgreSQL 未安装、脚本在 PowerShell 5 报中文/编码问题 | 编写便携 PostgreSQL 初始化/启停脚本、数据库创建辅助类、UTF-8 BOM 处理、`dev-all.ps1` 一键启动 | 环境实际跑通：本地 5432 数据库 + 8080 后端 + 5173 前端 |
| 启动排错 | 后端启动报 `relation "sys_user" does not exist` | 定位 Spring Boot 4 需 `spring-boot-starter-flyway` 而非仅 `flyway-core`，修正 pom 并重新打包 | V1~V4 迁移成功；数据库真实连接 |
| 后端实现 | 题库、组卷、状态机、作答、判分、申诉、通知、文件、Excel | 按模块生成 Controller/Service/策略/Worker；前后修正随机组卷 Map 泛型、交卷 SQL `coalesce` 二义性等问题 | 接口冒烟 34 项 + 扩展 38 项全部 PASS |
| 前端实现 | Vue 3 页面与路由 | 生成 17 个业务页面、路由与菜单、类型与 API 封装；修正图标/组件引入与类型错误 | `npm run build` 类型检查与构建通过；浏览器抽查自动保存提示、成绩页等 |
| 扩展功能 | 管理员组织课程维护、随机组卷、文件上传、Excel 导入导出 | 新增组织/课程 CRUD 与引用保护、文件中心、`QuestionExcelService`、`FileController`、`FileCenterView` 等 | 扩展检查通过；Docker 中下载文件返回 200 |
| Docker 容器化 | 本机 Docker 安装与打包部署 | 准备 Dockerfile、compose、Nginx、镜像加速、启动脚本；指导下载 Docker Desktop 安装包并校验 SHA256 | 本人完成安装与执行，三容器 healthy，`http://localhost` 验收通过 |
| 演示数据 | 要求覆盖多角色、多专业、多班级、多课程的全量业务记录 | 设计并实现三个初始化器，生成 30 账号、36 题、14 份全状态试卷、51 份提交、8 条申诉、71 条通知、5 个文件 | 重置数据卷重建；SQL 统计与接口核对通过；更新 SQL 备份并验证可恢复 |
| 文档与提交 | README、运行手册、SQL 备份、GitHub 上传 | 整理目录、导出 `campuswork.sql`、编写 README 与演示数据清单、协助配置 Git 并推送 | 仓库已推送：https://github.com/ELYSIA-angel/javaweb |

**协作中 AI 出现并已修正的问题举例**（说明人工审核与真实验证的必要性）：

1. Spring Boot 4 下仅引入 `flyway-core` 不会自动执行迁移 —— 通过启动日志发现，改用 `spring-boot-starter-flyway`。
2. 交卷汇总 SQL 中 `coalesce(excluded.answer, answer)` 产生列引用二义性导致 500 —— 冒烟脚本发现后改为 `answer.answer`。
3. 随机组卷策略曾用 `new EnumMap<>(String.class)` 构造 —— 编译/审查发现，改为 `HashMap`。
4. PowerShell 脚本被写入双 BOM 导致首行注释报“无法识别” —— 部署日志发现，去除重复 BOM。
5. 早期冒烟脚本在试卷仍为进行中时直接发布成绩导致状态迁移失败 —— 修正为“收卷 → 批改 → 发布成绩”的合法流程。

---

## 五、前期 dsh agent 对话的整理与使用

用户在项目开始阶段提供了与 dsh agent 的历史对话记录（主题包括：运行时动态切换多种支付方式的设计模式、多人同时在线作业/考试系统的模式组合、Spring Boot 4 + Vue 3 技术选型等）。AI 将其中可复用的观点整理为 `docs/stage0-framework.md` 的“三段会话要点、八步思考过程、8 个有帮助的观点、范围边界、模式映射”，作为本项目的设计输入，并在实现中落实为：

- 判分策略 + 注册表；
- 组卷策略（手动 / 随机）；
- 状态机（枚举 + 迁移表）；
- 自动保存乐观锁与幂等交卷；
- 编程题异步判题（表队列 + Worker + 适配器）；
- 成绩申诉改分与通知闭环。

---

## 六、AI 使用边界与人工核验声明

1. **决策由人做出**：技术栈选择（PostgreSQL）、范围取舍（编程题先 Mock、暂不做选课/账号管理界面、响应式保持基础适配）、演示数据规模、端口规划、GitHub 仓库与部署方式均由本人确认或调整。
2. **结果以真实运行验证为准**：AI 生成的代码均经后端 Maven 编译打包、前端 `npm run build` 类型检查、真实 PostgreSQL 运行、接口冒烟脚本、SQL 数据统计与 Docker 实际部署验证；未经验证的结论不写入交付文档。
3. **对话记录可查**：DeepSeek 两段对话可通过上述公开分享链接查看；Trae CN 会话保存在本机客户端；dsh 原始记录与整理结果分别存档。
4. **风险提示**：AI 可能生成与当前框架版本不匹配的写法（如 Flyway 自动配置、依赖版本差异），本项目通过启动日志、编译错误、测试脚本逐项发现并修正；报告中所述功能与数据均为当前仓库代码与运行环境的真实状态。

---

## 七、对话记录归档清单

| 记录 | 来源 | 获取方式 |
| --- | --- | --- |
| DeepSeek 对话 1（fnm/PowerShell 环境排错） | DeepSeek 分享 | https://chat.deepseek.com/share/utrzrug4m5ioeepvrr |
| DeepSeek 对话 2（Docker 部署与 WSL） | DeepSeek 分享 | https://chat.deepseek.com/share/zlqjv3orrrwghh3kri |
| Trae CN 全流程协作记录（设计、编码、测试、部署、文档） | Trae CN 客户端会话 | 本地会话记录（本文件第四部分为关键节点摘要） |
| dsh agent 历史对话（设计模式参考） | 本人提供文本 | 已整理为 `docs/stage0-framework.md` |
