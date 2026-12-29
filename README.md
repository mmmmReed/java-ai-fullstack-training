# Vue3 + Java AI 全栈 8 周实战训练营（S1 ~ S40）

详细打卡计划与进度见：[TRAINING_PLAN.md](./TRAINING_PLAN.md)

## 目录结构

- `lessons/`：各节实战讲义（`s01-guide.md` ~ `s06-guide.md` ...）
- `infra/`：Docker Compose 基础设施（MySQL 8 + Redis 7）与建表初始化 SQL
- `s01-hello-boot/`：S1 Spring Boot 3 起步接口
- `s02-java-syntax/`：S2 Java 21 现代语法刷题（5 道 JUnit 单测）
- `s03-stream-optional/`：S3 Lambda、Stream API、Optional 与泛型（5 道 JUnit 单测）
- `s04-boot-architecture/`：S4 Spring Boot 三层架构、IoC/DI 与 `@Valid` 校验（6 道 MockMvc 测试）
- `s05-prompt-crud/`：S5 第 1 周里程碑 —— `Result<T>`、全局异常处理、OpenAPI 与完整 Prompt CRUD（9 道测试）
- `frontend-workbench/`：Vue 3 + TS + Vite 全栈联调工作台（对接 `localhost:8080`，自带实时 HTTP 监视器，持续演进至 AI 聊天/RAG 知识库）

## 家里电脑快速复原环境（3 步）

1. **拉取仓库**
   ```bash
   git clone <你的GitHub仓库地址>
   ```
2. **确认已安装 JDK 21、Maven 3.9+、Docker Desktop**（VS Code 装好 Extension Pack for Java + Spring Boot Extension Pack）。
3. **一键拉起 MySQL 8 + Redis 7 并初始化表数据**
   ```cmd
   cd infra
   docker compose up -d
   docker exec -i ai-coach-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 < sql\01_init_prompt.sql
   ```
   之后在家里就可以无缝接着当前进度继续打卡啦！
