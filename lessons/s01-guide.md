# S1：环境初始化 + 第一个 Spring Boot 3 接口（TS/Node 开发者视角）

> **预计耗时**：60 分钟（15m 概念对照 + 35m 手敲跑通 + 10m 复盘与面试拷问）
> **今天的目标**：配好 JDK 21 + VS Code Java 开发环境，不用任何魔法模板，亲手跑通你的第一个 Spring Boot 3 REST 服务，并看懂项目结构里每个文件到底在干嘛。

---

## 一、 15 分钟概念对照（Node.js / TS → Java / Spring Boot）

你已经有 6 年前端和 Node.js 基础，学 Java 千万不要从零背概念，直接做**心智映射**：

| 前端 / Node.js 世界                             | Java / Spring Boot 世界                          | 一句话理解                                                                                                           |
| :---------------------------------------------- | :----------------------------------------------- | :------------------------------------------------------------------------------------------------------------------- |
| **Node.js Runtime**（只运行 JS）          | **JRE**（Java Runtime Environment）        | 只负责运行编译好的 `.class` / `.jar`，**不能编译源码**                                                     |
| **Node.js + `tsc`（TS 编译器）**        | **JDK**（Java Development Kit）            | 开发必备：`JDK = JRE + javac 编译器 + 调试工具`（我们统一用 **JDK 21 LTS**）                                 |
| **V8 引擎**                               | **JVM**（Java 虚拟机）                     | 执行字节码、管理内存和垃圾回收（GC）                                                                                 |
| **`package.json` + `npm/pnpm`**       | **`pom.xml` + Maven**                    | 管依赖、管构建脚本；Spring Boot 自带 `mvnw`（Maven Wrapper），像 `corepack` 一样无需全局安装 Maven 也能构建      |
| **`node_modules/`**                     | **`~/.m2/repository/`**                  | 区别很大！Java 依赖**全局缓存**在用户目录的 `.m2` 里，不会每个项目复制一份几百 MB 的 `node_modules`        |
| **NestJS / Express + TS**                 | **Spring Boot 3**                          | 开箱即用的企业级后端框架：内置 HTTP 服务器（Tomcat）、自带依赖注入（DI）、注解驱动（类似 TS 装饰器 `@Controller`） |
| **`type User = { ... }`（编译后消失）** | **`record User(...)`（运行时真实存在）** | Java 17/21 的神器！一行代码自动生成构造器、getter、`equals`、`toString`，天然适合做 API 返回值（DTO）            |

### 关键踩坑预防（前端转 Java 第一天最容易懵的 3 件事）

1. **文件名必须和 `public class` / `public record` 名字严格一致**（区分大小写），例如 `HealthController.java` 里只能声明 `public class HealthController`。
2. **目录结构必须和文件顶部的 `package` 声明严格一致**：`package com.coach.hello.controller;` 必须放在 `src/main/java/com/coach/hello/controller/` 目录下。
3. **启动类放最外层包**：带 `@SpringBootApplication` 的主类必须放在根包（如 `com.coach.hello`），它会自动扫描同级及子包下的所有 `@RestController`、`@Service` 等组件；放错目录会导致接口 404！

---

## 二、 环境检查与准备（约 10 分钟）

需要满足以下 2 项（安装完后需重开终端或刷新环境变量）：

1. **安装 JDK 21（Eclipse Temurin LTS）**

   ```powershell
   winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-package-agreements --accept-source-agreements
   ```

   验证（重开终端执行）：

   ```powershell
   java -version
   javac -version
   ```

   看到 `openjdk version "21.x.x"` 即成功。
2. **安装 VS Code Java & Spring Boot 核心插件**

   ```powershell
   code --install-extension vscjava.vscode-java-pack
   code --install-extension vmware.vscode-boot-dev-pack
   ```

---

## 三、 35 分钟手敲实战任务

环境就绪后，我们会在当前工作区创建第一个练习项目 `s01-hello-boot`（Maven + Spring Boot 3.4 + Java 21），你要完成以下 3 个任务：

### 任务 1：看懂最小项目骨架

```text
s01-hello-boot/
├── pom.xml                                        # ≈ package.json（依赖与构建配置）
└── src/
    └── main/
        ├── java/com/coach/hello/
        │   ├── HelloApplication.java              # 入口文件（≈ main.ts）
        │   └── controller/
        │       └── HealthController.java          # 你来写的接口控制器
        └── resources/
            └── application.yml                    # 配置文件（端口、应用名等）
```

### 任务 2：编写 2 个真实接口（不是单纯返回字符串）

在 `HealthController` 中实现：

1. **`GET /api/health`**
   - 返回一个用 Java `record` 定义的 JSON 结构：
     ```json
     {
       "status": "UP",
       "service": "s01-hello-boot",
       "javaVersion": "21.x.x",
       "timestamp": "2026-12-22T11:30:00+08:00"
     }
     ```
   - 提示：`System.getProperty("java.version")` 获取当前 JDK 版本，`OffsetDateTime.now().toString()` 获取 ISO 时间戳。
2. **`GET /api/greet?name=前端教练`**
   - 使用 `@RequestParam(defaultValue = "World") String name` 接收查询参数；
   - 返回 JSON：
     ```json
     {
       "message": "Hello, 前端教练! Welcome to Spring Boot 3.",
       "length": 4
     }
     ```

### 任务 3：启动并验证

1. 启动服务（VS Code 点击 `HelloApplication.java` 上方的 `Run`，或终端运行 `./mvnw spring-boot:run`）。
2. 在终端用 `curl` 或浏览器访问两个接口，确认返回 JSON 字段名与状态码为 `200`。
3. 观察控制台启动日志，找出：**监听端口**、**内置服务器名称**、**启动耗时**。

---

## 四、 10 分钟复盘 & 教练面试拷问（S1 验收标准）

跑通后，在对话里把你的运行结果发给我，并用你自己的大白话回答这 3 个问题（答完即通过 S1）：

1. **为什么运行 Java 服务有时不需要装 JDK，但开发必须装 JDK？**
2. **你只是在 Controller 里 `return new HealthResponse(...)`（一个 Java 对象），为什么浏览器/curl 收到的是 JSON 而不是对象内存地址？Spring Boot 底层偷偷帮你做了什么？**
3. **对比 Node.js（单进程事件循环），Spring Boot 启动日志里出现的 `Tomcat` 扮演了什么角色？如果端口 `8080` 被占用，应该在哪个文件里修改端口？**
