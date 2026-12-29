# Vue3 + Java AI 全栈 8 周实战打卡计划（S1 ~ S40）

> **学员画像与定位**
> - **背景**：2020 届（6 年+ 开发经验，仅 2 家公司，现司深耕近 5 年——高稳定性 + 长期业务沉淀优势）
> - **当前长板**：Vue3 + TypeScript（前端深度 & 交互体验）
> - **双栈策略**：白天通过公司 **Node.js 后端模块** 夯实语言无关的后端通用基本功；业余用 8 周掌握 **Java 21 + Spring Boot 3 + Spring AI**
> - **目标岗位**：偏前端 **AI 全栈工程师（中高级）**
> - **目标窗口**：2026.12.22 → 2027.02.15（春节 2027.02.06，节后开工投递）
> - **训练节奏**：每周 5 次（工作日 4 × 1h + 周末 1 × 2h），采用 **编号推进制**，加班忙可顺延，周末补齐。

---

## 一、 80/20 止损清单

| 维度 | 必须达标（面试必考 / 简历加分） | 明确止损（本阶段不碰） |
| :--- | :--- | :--- |
| **前端 & AI 交互（主优势）** | Vue3 + TS；SSE 流式渲染、中止/重试、Markdown/代码块防抖、Tool Call 状态卡片、Citation 引用溯源 | 重复刷低效页面样式 |
| **后端通用底座（Node & Java 共用）** | RESTful 规范、参数校验、统一异常；MySQL 建模、索引与 `EXPLAIN`、事务 ACID；Redis 缓存与限流；JWT + RBAC；Docker Compose 部署排错 | 分库分表、Seata 分布式事务、K8s 底层运维 |
| **Java 精准实战（破门砖）** | Java 21 现代语法（`record`/Stream/Optional/集合）；Spring Boot 3 三层架构、IoC/DI、AOP/拦截器；MyBatis-Plus；Spring AI 核心 API | JSP/Servlet、XML 配置、JVM 底层 GC 调优参数、Netty 源码、Spring Cloud 微服务全家桶 |
| **AI 工程化（高薪溢价）** | 流式对话、对话记忆、Structured Output；RAG 全链路（切片 → 向量化 → pgvector 检索 → 溯源）；Tool Calling / Agent；Token 成本与限流 | 算法推导、模型训练/微调 |

---

## 二、 40 次打卡清单（完成一项勾选 `[x]`）

### 阶段一：从 TypeScript 快速平移到现代 Java & Spring Boot（第 1~2 周）

**第 1 周（12.22 ~ 12.28）：Java 语法速通 + Spring Boot 起手**
- [x] **S1（1h）**：环境初始化（JDK 21 + VS Code Java/Spring 插件 + Maven Wrapper），跑通第一个 Spring Boot 3 REST 接口（[讲义](./lessons/s01-guide.md)）
- [x] **S2（1h）**：TS → Java 语法速通（基本类型 vs 包装类、`record`、`List/Map/Set`、`var`），5 个数据转换练习（[讲义](./lessons/s02-guide.md)）
- [x] **S3（1h）**：OOP 与函数式（类/接口/泛型、Lambda、Stream API 对比 JS 数组方法、`Optional` 对比 `?.`/`??`）（[讲义](./lessons/s03-guide.md)）
- [x] **S4（1h）**：Spring Boot 骨架（IoC/DI 依赖注入、Controller 接参、DTO + `@Valid` 参数校验）（[讲义](./lessons/s04-guide.md)）
- [x] **S5（周末 2h 里程碑）**：封装统一返回 `Result<T>` + `@RestControllerAdvice` 全局异常 + OpenAPI/Knife4j 文档，完成内存版「Prompt 模板管理」CRUD（[讲义](./lessons/s05-guide.md)）

**第 2 周（12.29 ~ 01.04）：数据库持久化与 MySQL 必修**
- [x] **S6（1h）**：`docker-compose` 一键拉起 MySQL 8 + Redis，用 DBeaver 连库建表（[讲义](./lessons/s06-guide.md)）
- [ ] **S7（1h）**：MyBatis-Plus 上手（类比 Prisma/TypeORM），配置 Entity/Mapper，将 S5 接口落盘 MySQL
- [ ] **S8（1h）**：`LambdaQueryWrapper` 条件构造、物理分页、逻辑删除、自动填充时间字段
- [ ] **S9（1h）**：数据库核心（一对多建模：用户 → 会话 → 消息、`@Transactional` 事务与失效场景、`EXPLAIN` 看索引命中）
- [ ] **S10（周末 2h 里程碑）**：完成「AI 助手」表设计与持久层 CRUD，全链路接口自测

---

### 阶段二：生产级后端通用底座（第 3~4 周，与公司 Node.js 模块联动）

**第 3 周（01.05 ~ 01.11）：拦截器、鉴权与 Redis 实战**
- [ ] **S11（1h）**：`HandlerInterceptor` + AOP 切面（类比 Express/Koa 中间件），实现请求耗时日志 + `TraceId`
- [ ] **S12（1h）**：JWT 认证全流程（登录签发、拦截器验签、`ThreadLocal` 透传当前用户上下文）
- [ ] **S13（1h）**：Spring Data Redis 实战（热点数据缓存、验证码 / Token 黑名单）
- [ ] **S14（1h）**：AI 接口必考保护：基于 Redis 的用户级接口限流（防刷 Token）+ 防重提交，理清缓存三大问题
- [ ] **S15（周末 2h 里程碑）**：接入注册/登录 + RBAC + AI 限流注解，输出《Node.js vs Spring Boot 中间件与鉴权对照笔记》

**第 4 周（01.12 ~ 01.18）：文件、异步并发、SSE 与部署排错**
- [ ] **S16（1h）**：文件上传（`MultipartFile` 校验、本地与 OSS 存储抽象接口）
- [ ] **S17（1h）**：Java 异步编程速通（`@Async` + 自定义线程池、`CompletableFuture` 类比 `Promise.all`）
- [ ] **S18（1h）**：SSE 流式输出打通（Spring `SseEmitter` / `Flux`），Vue3 用 `fetch + ReadableStream` 消费并支持主动中止
- [ ] **S19（1h）**：工程素养（Logback 日志分级、多环境 `dev/prod` 配置、JUnit5 核心 Service 单元测试）
- [ ] **S20（周末 2h 里程碑）**：编写 `Dockerfile`，`docker-compose` 一键启动「Vue3 + Java + MySQL + Redis」，模拟 2 个线上报错并用日志定位修复

---

### 阶段三：简历王牌项目——Vue3 + Spring AI 企业知识库助手（第 5~6 周）

**第 5 周（01.19 ~ 01.25）：Spring AI 核心 + 流式交互拉满**
- [ ] **S21（1h）**：接入 Spring AI（DeepSeek / 通义千问 / OpenAI 兼容接口），理解 `ChatModel` vs `ChatClient`
- [ ] **S22（1h）**：真·大模型流式对话（`.stream()` → SSE），记录首字延迟（TTFT）与 Token 消耗入库
- [ ] **S23（1h）**：对话记忆（`ChatMemory` + `Advisor`）与滑动窗口裁剪策略
- [ ] **S24（1h）**：结构化输出（Structured Output → Java `record`），自动提取任务单/摘要标签
- [ ] **S25（周末 2.5h 里程碑）**：**Vue3 主场发力**——联调高质感 AI 聊天页（多会话切换、流式 Markdown/代码高亮、停止生成、重试、Token 用量条）

**第 6 周（01.26 ~ 02.01）：RAG 知识库 + Tool Calling (Agent)**
- [ ] **S26（1h）**：Docker 启动 PostgreSQL + `pgvector`，完成 PDF/Markdown 上传 → 文本提取 → 切片（Chunk Size + Overlap）
- [ ] **S27（1h）**：接入 `EmbeddingModel` 向量化入库，异步线程池解析文档，Vue3 展示解析状态流转
- [ ] **S28（1h）**：RAG 检索增强问答 + 返回原文 Citation 片段，前端高亮溯源
- [ ] **S29（1h）**：Tool Calling（`@Tool`）接入 2 个 Java 业务工具（查记录、创建工单），前端展示工具执行态卡片
- [ ] **S30（周末 2.5h 里程碑）**：知识库隔离过滤、Prompt 注入基础防护、超时降级、架构图与演示录屏/GIF

---

### 阶段四：复盘收口 + 简历重构 + 面试冲刺（第 7~8 周，跨春节节奏）

**第 7 周（02.02 ~ 02.08，节前收尾 + 轻量复盘）**
- [ ] **S31（1h）**：边界测试与压测（大文件、大模型超时、并发限流、越权访问）
- [ ] **S32（1h）**：Java 后端高频原理串联（结合项目代码讲 IoC/AOP、事务、MySQL 索引、Redis、JVM 堆栈基础）
- [ ] **S33（1h）**：AI 应用高频面试专题（SSE vs WS、RAG 优化与 Rerank、幻觉治理、Tool Calling、延迟与成本）
- [ ] **S34（1h）**：叙事整合——串联「5 年前端深耕 + 公司 Node.js 后端 + 自研 Java Spring AI 项目」
- [ ] **S35（假期弹性 1.5h）**：深度重构简历（中高级偏前端 AI 全栈定位，指标量化）

**第 8 周（02.09 ~ 02.15，节后投递冲刺）**
- [ ] **S36（1h）**：打磨 3 分钟自我介绍 + 核心项目 STAR 讲稿
- [ ] **S37（1h）**：模拟技术一面（前端架构 + Vue3 深度 + AI 交互工程）
- [ ] **S38（1h）**：模拟技术二面（Spring Boot + 数据库 + Redis + RAG/Agent 架构追问）
- [ ] **S39（1h）**：目标 JD 分层筛选 + 定制投递话术
- [ ] **S40（1h）**：最终查漏补缺，正式开启节后投递

---

## 三、 打卡日志

| 编号 | 日期 | 状态 | 核心收获 / 踩坑记录 |
| :--- | :--- | :--- | :--- |
| S1 | 2026-12-22 | ✅ 已通过 | 免管理员配齐 JDK 21 + Maven + VS Code 插件，跑通 `/api/health` 与 `/api/greet`，理解 Jackson 序列化机制 |
| S2 | 2026-12-22 | ✅ 已通过 | 无自动补全纯手敲通过 5/5 JUnit 单测，掌握包装类 `.equals()`、`record` 方法访问器、`HashMap.getOrDefault` 与 `LinkedHashSet` 保序去重 |
| S3 | 2026-12-23 | ✅ 已通过 | 5/5 JUnit 单测通过，掌握 Lambda/方法引用、Stream 链式与 `Collectors.groupingBy`、`Optional` 管道及泛型 `ApiResult<T>` |
| S4 | 2026-12-25 | ✅ 已通过 | 6/6 MockMvc 接口测试通过，打通 Controller → Service → Repository 三层骨架、IoC/DI 构造器注入、接参三剑客与 DTO `@Valid` 校验 |
| S5 | 2026-12-28 | ✅ 已通过 | **第 1 周里程碑达成！** 9/9 接口测试全绿，完成 `Result<T>` 统一返回、`BusinessException`、`@RestControllerAdvice` 全局异常、OpenAPI 文档与完整 Prompt CRUD |
| S6 | 2026-12-29 | ✅ 已通过 | 用 `docker-compose` 一键拉起 MySQL 8 + Redis 7（健康运行 + 命名卷持久化），手写 `prompt_template` 建表与查询 SQL（含 `utf8mb4` Emoji 🚀、索引、北京时间），完成 Redis `SET/TTL` 实操 |
