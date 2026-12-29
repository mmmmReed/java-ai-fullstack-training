# S5（第 1 周里程碑）：统一返回体 `Result<T>`、全局异常处理、OpenAPI 接口文档与完整 CRUD

> **预计耗时**：90~120 分钟（20m 概念精讲 + 55m 补全 5 个文件并通过 9 个自动化测试 + 15m 浏览器实测 Swagger UI 与面试拷问）
> **今天的目标**：把 S4 的三层骨架升级成**企业生产级后端接口规范**——前端 Axios 拦截器最爱的统一 JSON 包装、一个类接管全项目异常、完整增删改查（CRUD）以及自动生成的在线 Swagger 接口文档！
>
> **✅ 教练承诺**：本节用到的**每一个注解、方法、异常类、Stream 拼接写法**，以及文末 **3 道面试拷问**，下面全部提前讲透，绝不超纲！

---

## 一、 20 分钟概念精讲（前端 / Node.js → Spring Boot 3 生产规范）

### 1. 为什么企业后端都要包一层 `Result<T>`？

你在前端写 Vue3 项目时，肯定在 Axios 响应拦截器里写过这样的代码：

```ts
// 前端最熟悉的 Axios 拦截器
axios.interceptors.response.use(res => {
  const { code, message, data } = res.data;
  if (code !== 200) {
    ElMessage.error(message); // 统一弹错误提示
    return Promise.reject(new Error(message));
  }
  return data; // 业务代码直接拿干净的 data
});
```

但在 S4 里，我们查不到数据时返回的是一个空荡荡的 HTTP 404，校验失败时返回的是 Spring 默认的一坨英文白页/错误对象——前端拦截器根本没法统一处理！

所以企业后端通用方案是：**所有接口无论成功还是失败，HTTP 状态码都返回 200，JSON 结构体永远长这样**：

```json
// 成功时（有数据）
{ "code": 200, "message": "OK", "data": { "id": 1, "name": "代码审查助手" } }

// 成功时（删除接口无数据）
{ "code": 200, "message": "OK", "data": null }

// 失败时（404 业务不存在 / 400 参数校验失败 / 500 系统异常）
{ "code": 400, "message": "name: 模板名称不能为空; maxTokens: maxTokens 最小为 100", "data": null }
```

> **💡 面试小加分（两种主流风格对比）**：
>
> - **国内企业 / 中后台最主流**：HTTP 200 + 统一 JSON `{ code, message, data }`（前端 Axios 拦截器一套通吃，今天 S5 用这个！）；
> - **海外 / 开放平台（Pure RESTful）**：直接用 HTTP 状态码（200/201/400/404/500）表达成败。知道两种风格各有用武之地，面试聊起来非常加分！

**`Result<T>` 的 3 个静态工厂方法（复习 S3 静态泛型！）**：

```java
public record Result<T>(int code, String message, T data) {
    // 1. 成功且有数据
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "OK", data);
    }
    // 2. 成功但无数据（如 DELETE 删除接口，泛型填 Void 表示“没有数据”）
    public static Result<Void> ok() {
        return new Result<>(200, "OK", null);
    }
    // 3. 失败（业务码 + 错误文案，data 为 null）
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
```

> 注意这里的 **`Void`**（大写 `V`）：Java 泛型 `<T>` 不能填基本类型或小写 `void`，想表示“没有返回数据”时，标准写法就是 **`Result<Void>`**，对应 `data` 传 `null`。

---

### 2. 自定义业务异常 `BusinessException`（为什么要继承 `RuntimeException`？）

在 S4 里，查不到模板时我们得在 `Controller` 里手动拆 `Optional` 写 `if` 返 404；如果有 50 个接口，每个接口都要写一遍判空，极其啰嗦！

**生产级优雅做法：在 Service 层发现问题，直接 `throw` 业务异常，中断当前流程！**

```java
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(int code, String message) {
        super(message);     // 把错误文案交给父类 RuntimeException 保存（之后可用 ex.getMessage() 取出）
        this.code = code;   // 保存自定义业务码（如 404、400、403）
    }

    public int getCode() {
        return this.code;
    }
}
```

> **🔥 面试高频：为什么自定义业务异常要继承 `RuntimeException`，而不是直接继承 `Exception`？**
> Java 把异常分两类：
>
> 1. **受检异常（Checked Exception，直接继承 `Exception`）**：编译器极其唠叨，逼你在每一层调用方法签名上都加上 `throws BusinessException` 或到处写 `try-catch`，会把 Controller / Service 代码污染得惨不忍睹；
> 2. **运行时异常（Unchecked Exception，继承 `RuntimeException`）**：**不需要**在方法签名写 `throws`，可以一路优雅地往上冒泡，直接掉进全局异常处理器里统一收口！（而且 S9 学数据库事务 `@Transactional` 时，默认也只对 `RuntimeException` 自动回滚！）

**在 Service 里配合 `Optional.orElseThrow` 使用（1 行搞定查不到就报错！）**：

```java
// 查到就拆盒返回 PromptTemplate；查不到直接抛 BusinessException(404, ...)
public PromptTemplate getById(Long id) {
    return promptRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "模板不存在: " + id));
}
```

> 看！调用方（Controller）再也不用处理 `Optional`，直接写 `return Result.ok(promptService.getById(id));` 一行搞定！

---

### 3. `@RestControllerAdvice` + `@ExceptionHandler` 全局异常处理（本节核心！）

**对照 Node.js / Express**：
你在 Express 里一定写过放在路由最底下的 **4 参数全局错误处理中间件**：

```js
// Express 全局错误处理中间件
app.use((err, req, res, next) => {
  if (err instanceof BusinessError) {
    return res.json({ code: err.code, message: err.message, data: null });
  }
  console.error(err);
  return res.json({ code: 500, message: '服务器内部错误', data: null });
});
```

**Spring Boot 3 里完全对应的就是 `@RestControllerAdvice`**：
把它想象成一个**挂在所有 Controller 外面的“兜底大网”**——不管哪个接口、不管在 Controller 还是 Service 抛了异常，都会被这张网接住，按异常类型分发给对应的 `@ExceptionHandler` 方法，转成统一的 `Result.fail(...)` JSON 返回给前端！

#### 完整示例（拆解 3 个处理方法，一个字都不藏着）：

```java
@RestControllerAdvice // 1. 声明为全局异常拦截器，且返回值自动转 JSON
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 2. 专门拦截我们自己抛的 BusinessException
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        return Result.fail(ex.getCode(), ex.getMessage());
    }

    // 3. 专门拦截 @Valid 参数校验失败时 Spring 自动抛出的 MethodArgumentNotValidException
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return Result.fail(400, message);
    }

    // 4. 兜底拦截所有其他未知异常（比如 NullPointerException、数据库连接断开等）
    @ExceptionHandler(Exception.class)
    public Result<Void> handleUnknownException(Exception ex) {
        log.error("系统异常", ex); // 详细堆栈只打进服务端日志，给自己排查用
        return Result.fail(500, "服务器内部错误"); // 绝不把 ex.getMessage() 原样返给前端！
    }
}
```

#### 逐行拆透上面 3 个关键细节（全是面试考点！）：

1. **怎么把 `@Valid` 校验错误拼成友好提示？**
   - `ex.getBindingResult().getFieldErrors()`：拿到所有没通过校验的字段列表（`List<FieldError>`）；
   - `err.getField()`：出错的字段名（如 `"name"`）；
   - `err.getDefaultMessage()`：你在 DTO 注解里写的 `message`（如 `"模板名称不能为空"`）；
   - `.collect(Collectors.joining("; "))`：类似 JS 的 **`arr.join('; ')`**，把多条错误用分号拼成一句完整字符串！
2. **匹配优先级（最精确匹配原则）**：
   - `BusinessException` 也是 `Exception` 的子类，当抛出 `BusinessException` 时，Spring 会优先匹配**最精确的子类处理器** `@ExceptionHandler(BusinessException.class)`，**不会**掉进兜底的 `Exception.class`。
3. **为什么兜底方法不直接把 `ex.getMessage()` 返回给前端？**
   - **安全红线！** 未知系统异常的 `message` 里常常包含 **数据库表名、SQL 语句、服务器文件路径、内部类名**，直接吐给前端等于把内部架构暴露给黑客，而且普通用户也看不懂。正确做法：**服务端 `log.error` 记完整堆栈，前端只给一句友好文案 `"服务器内部错误"`**！

---

### 4. 补齐 RESTful CRUD 的另外两个动词：`PUT` 和 `DELETE`

| 操作           | HTTP 动词            | URL 约定                        | Spring Boot 注解                                                                                                          |
| :------------- | :------------------- | :------------------------------ | :------------------------------------------------------------------------------------------------------------------------ |
| 查列表         | `GET`              | `/api/prompts`                | `@GetMapping`                                                                                                           |
| 查单个         | `GET`              | `/api/prompts/{id}`           | `@GetMapping("/{id}")`                                                                                                  |
| 新增           | `POST`             | `/api/prompts`                | `@PostMapping`                                                                                                          |
| **修改** | **`PUT`**    | **`/api/prompts/{id}`** | **`@PutMapping("/{id}")`**（同时收 `@PathVariable Long id` 和 `@Valid @RequestBody UpdatePromptRequest req`） |
| **删除** | **`DELETE`** | **`/api/prompts/{id}`** | **`@DeleteMapping("/{id}")`**（收 `@PathVariable Long id`，返回 `Result<Void>`）                              |

---

### 5. 自动生成可视化接口文档（OpenAPI 3 / Swagger UI）

前后端联调最痛的就是手写过时接口文档。引入 `springdoc-openapi-starter-webmvc-ui` 依赖后，Spring Boot 启动时会自动扫描你的 Controller 和 DTO，生成交互式接口文档页面（国内常用的 **Knife4j** 就是在它上面套了一层中文 UI 皮肤，注解 100% 通用！）：

- `@Tag(name = "分组名", description = "描述")`：贴在 **Controller 类** 上，给接口分组；
- `@Operation(summary = "接口标题")`：贴在 **Controller 方法** 上，说明接口干啥用；
- `@Schema(description = "字段含义", example = "示例值")`：贴在 **DTO 字段** 上，自动填好调试示例（本节 DTO 里我已帮你贴好）。

启动 `PromptCrudApplication` 后，浏览器打开：
👉 **`http://localhost:8080/swagger-ui.html`**
就能直接在网页上像 Postman 一样点 **Try it out → Execute** 调你写的 5 个接口！

---

## 二、 55 分钟实战任务：完成生产级「Prompt 模板管理」CRUD

项目路径：`s05-prompt-crud`（依赖已预热、编译通过、所有 `import` 均已配好）。
我已提前准备好 [PromptRepository.java](../s05-prompt-crud/src/main/java/com/coach/prompt/repository/PromptRepository.java)、[CreatePromptRequest.java](../s05-prompt-crud/src/main/java/com/coach/prompt/dto/CreatePromptRequest.java)、[UpdatePromptRequest.java](../s05-prompt-crud/src/main/java/com/coach/prompt/dto/UpdatePromptRequest.java) 和 [OpenApiConfig.java](../s05-prompt-crud/src/main/java/com/coach/prompt/config/OpenApiConfig.java)。

### 按顺序补全下面 5 个文件中的 `TODO`：

1. **任务 1-A（统一返回体）**：[Result.java](../s05-prompt-crud/src/main/java/com/coach/prompt/common/Result.java) — 补全 `ok(T data)`、`ok()`、`fail(int code, String message)`
2. **任务 1-B（自定义业务异常）**：[BusinessException.java](../s05-prompt-crud/src/main/java/com/coach/prompt/exception/BusinessException.java) — 补全构造方法（`super(message)` + `this.code = code`）和 `getCode()`
3. **任务 2（全局异常处理器）**：[GlobalExceptionHandler.java](../s05-prompt-crud/src/main/java/com/coach/prompt/exception/GlobalExceptionHandler.java) — 加上 `@RestControllerAdvice` 和 3 个 `@ExceptionHandler` 方法
4. **任务 3（Service 升级）**：[PromptService.java](../s05-prompt-crud/src/main/java/com/coach/prompt/service/PromptService.java) — 补全 `getById`、`update`、`delete`（查不到时抛 `BusinessException(404, "模板不存在: " + id)`）
5. **任务 4（Controller 完整 CRUD）**：[PromptController.java](../s05-prompt-crud/src/main/java/com/coach/prompt/controller/PromptController.java) — 用 `Result.ok(...)` 统一包装 5 个接口，补全 `PUT` 和 `DELETE` 的路由与接参注解

### 验证方式（双验收：自动化测试 + 亲手逛 Swagger！）

1. **跑 9 个 MockMvc 自动测试（目标：9/9 全绿 ✅）**：
   - VS Code 打开 [PromptCrudControllerTest.java](../s05-prompt-crud/src/test/java/com/coach/prompt/controller/PromptCrudControllerTest.java) 点绿色三角 `▶`；
   - 或 CMD 执行：
     ```cmd
     cd s05-prompt-crud
     mvn test
     ```
2. **启动服务在浏览器玩 Swagger UI（强烈推荐体验 2 分钟！）**：
   - 运行 [PromptCrudApplication.java](../s05-prompt-crud/src/main/java/com/coach/prompt/PromptCrudApplication.java)（或终端执行 `mvn spring-boot:run`）
   - 浏览器打开 `http://localhost:8080/swagger-ui.html`，亲手点一下增删改查和传非法参数，亲眼看你写的全局异常处理器怎么把 400 / 404 变成漂漂亮亮的统一 JSON！

---

## 三、 10 分钟复盘 & S5 面试拷问（验收标准，全部出自讲义！）

9 个测试全绿后，回复我 **“S5 写完了帮我 Review”**，并回答这 3 个问题：

1. **为什么自定义业务异常 `BusinessException` 通常继承 `RuntimeException`，而不是直接继承 `Exception`？**
2. **当 `GlobalExceptionHandler` 里同时写了 `@ExceptionHandler(BusinessException.class)` 和 `@ExceptionHandler(Exception.class)`，程序抛出 `BusinessException` 时会进入哪一个？为什么？**
3. **为什么兜底的 `@ExceptionHandler(Exception.class)` 返回给前端的文案只写 `"服务器内部错误"`，而不把 `ex.getMessage()` 原样吐给前端？**
