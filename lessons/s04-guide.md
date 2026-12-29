# S4：Spring Boot 3 核心骨架（三层架构、IoC/DI、Controller 接参与 `@Valid` 参数校验）

> **预计耗时**：60 分钟（20m 概念精讲 + 30m 补全 3 个核心文件并通过 6 个接口测试 + 10m 复盘与面试拷问）
> **今天的目标**：正式迈入 Spring Boot 3 企业级开发套路——搭起 **Controller → Service → Repository** 三层骨架，搞懂 Spring 最核心的 **依赖注入（IoC/DI）**，并掌握接口接参三剑客与 **`@Valid` 自动参数校验**。
>
> **✅ 教练承诺**：本节作业里用到的**每一个注解、每一个类、每一个参数**，以及文末的 **3 道面试题**，下面全部提前用前端/Node.js 对照 + 完整示例讲透，绝不超纲！

---

## 一、 20 分钟概念精讲（Node.js / 前端 → Spring Boot 3）

### 1. 为什么 Java 后端都要分三层？

在 Node.js（Express / NestJS）里写正规项目时，也会把代码拆成路由、业务、数据库三块；Spring Boot 把这套分层变成了行业统一标准：

```text
前端 HTTP 请求
   │
   ▼
Controller（接口层）  ── 只负责：收参数、校验参数、调 Service、返回 HTTP 响应（≈ Express Route）
   │
   ▼
Service（业务层）     ── 只负责：核心业务逻辑、筛选/计算/组合规则（≈ Service）
   │
   ▼
Repository（持久层）  ── 只负责：读写数据库/内存存储（≈ Model / Prisma / DAO）
```

> **核心原则**：Controller **不写**核心业务逻辑，也**不直接**操作数据库；每一层只调自己下一层。

---

### 2. IoC（控制反转）与 DI（依赖注入）—— 彻底拆穿 Spring 的“黑盒”

不要被这四个字吓到，它解决的是一个非常朴素的问题：**“A 要用 B，到底谁来负责 `new B()`？”**

#### ① 反面教材：如果没有 Spring，自己手动 `new` 会踩什么坑？

假设没有 Spring，`PromptController` 要用 `PromptService`，`PromptService` 要用 `PromptRepository`：

```java
// ❌ 自己手动 new 的 3 大灾难：
PromptRepository repo = new PromptRepository();
PromptService service = new PromptService(repo);
PromptController controller = new PromptController(service);
```

1. **牵一发而动全身**：以后 `PromptRepository` 改成连 MySQL，构造方法多了 `host, user, password` 三个参数——所有 `new` 过它的上层代码全得跟着改！
2. **数据不共享（不是同一个单例）**：如果另一个 Controller 也自己 `new PromptRepository()`，内存里就会出现**两份独立的 `store`**，这边存完那边查不到！
3. **死耦合、换不掉实现**：比如以后做文件存储（S16），代码里写死了 `new LocalStorageService()`，上线要换成阿里云 OSS 就得挨个文件改代码；写单元测试也没法把真数据库替换成假对象（Mock）。

#### ② 什么是 IoC（控制反转）？什么是 DI（依赖注入）？

用「点外卖」一句大白话分清：

- **IoC（控制反转）是思想**：把“创建对象、管理生命周期、组装依赖”的**控制权**，从你的业务类里**反过来交给一个第三方大管家（Spring 容器）**——就像你不再自己买菜做饭，交给饭店做。
- **DI（依赖注入）是实现手段**：你不用自己 `new`，只需要在构造方法里声明“我需要什么”，Spring 容器启动时自动把造好的对象**塞（注入）**给你——就像骑手把饭递到你手上。
- **前端精准类比**：就像 Vue3 里根组件 `app.provide('api', client)`，不管嵌套多深的子组件，只要 `inject('api')` 就能拿到**同一个全局单例**，绝不会每个组件自己 `new ApiClient()`。

#### ③ Spring 启动时，幕后到底干了哪 3 件事？

Spring 容器本质上可以理解成一个**全局单例大 Map**（`Map<类型, 单例对象>`），你启动程序时它在幕后自动干这 3 件事：

1. **扫包（Component Scan）**：从 `@SpringBootApplication` 所在包往下扫，找出所有贴了“入驻标签”的类（成为 **Bean**）：

| 注解                | 贴在哪一层    | 作用                                                   |
| :------------------ | :------------ | :----------------------------------------------------- |
| `@RestController` | Controller 类 | 注册为 Bean，并声明它处理 HTTP 请求、返回值自动转 JSON |
| `@Service`        | Service 类    | 注册为 Bean，标记这是业务逻辑层                        |
| `@Repository`     | Repository 类 | 注册为 Bean，标记这是数据持久层                        |

2. **按依赖顺序自动 `new` 单例并组装**：
   - 先看到 `PromptRepository` 不依赖别人 → 自动 `new PromptRepository()` 放进容器；
   - 再看到 `PromptService` 的构造方法需要 `PromptRepository` → 从容器拿出刚造好的那个，自动执行 `new PromptService(repo)` 放进容器；
   - 最后看到 `PromptController` 的构造方法需要 `PromptService` → 从容器拿出刚造好的那个，自动执行 `new PromptController(service)` 放进容器。
3. **请求到来时全局复用单例**：后面来 1000 个 HTTP 请求，Tomcat 都直接调用容器里这**同一套单例对象**。

> **⚠️ 两个高频启动报错预告**：
>
> - **`NoSuchBeanDefinitionException`**：容器里找不到你想要的 Bean —— 99% 是那个类**忘了贴 `@Service` 或 `@Repository`**！
> - **`NoUniqueBeanDefinitionException`**：同一个接口有两个实现类都贴了 `@Service`，Spring 不知道该塞哪一个（用 `@Primary` 或 `@Qualifier` 指定）。

#### ④ 标准代码怎么写？（构造器注入）

看一个「文章模块」的完整示例：

```java
@Service
public class ArticleService {

    // 1. 声明依赖字段，习惯用 private final（不可变）
    private final ArticleRepository articleRepository;

    // 2. 写一个接收该依赖的构造方法
    // Spring 看到这个构造方法，会自动从容器里找到 ArticleRepository 单例传进来！
    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    public List<Article> listAll() {
        return articleRepository.findAll();
    }
}
```

> **💡 两个重要知识点（面试高频）**：
>
> 1. **为什么不用写 `@Autowired`？** 从 Spring 4.3 开始，只要一个类里**只有一个构造方法**，Spring 会自动完成构造器注入，连 `@Autowired` 注解都可以省略不写，代码更干净。
> 2. **为什么官方强烈推荐「构造方法注入」，而不推荐在字段上直接写 `@Autowired`（`@Autowired private ArticleRepository repo;`）？**
>    - **能加 `final` 防空指针**：依赖在对象创建时就必须传齐，运行期间不可被篡改，彻底避免依赖为 `null`；
>    - **单元测试极方便**：脱离 Spring 容器也能直接 `new ArticleService(mockRepo)` 测业务；
>    - **提前暴露循环依赖**：如果 A 依赖 B、B 又依赖 A，构造器注入在启动时就会直接报错提醒你重构，而不是埋雷。

---

### 3. Controller 路由与「接参三剑客」

先把 Express 和 Spring Boot 的接参方式摆在一起看，一眼就能对应上：

| 场景                   | HTTP 请求示例                  | Express (Node.js)                    | Spring Boot 3                                                    |
| :--------------------- | :----------------------------- | :----------------------------------- | :--------------------------------------------------------------- |
| **类级路由前缀** | `/api/articles/...`          | `app.use('/api/articles', router)` | 类上写 `@RequestMapping("/api/articles")`                      |
| **URL 查询参数** | `GET /api/articles?tag=java` | `req.query.tag`                    | `@GetMapping` + `@RequestParam(required = false) String tag` |
| **URL 路径参数** | `GET /api/articles/42`       | `req.params.id`                    | `@GetMapping("/{id}")` + `@PathVariable Long id`             |
| **JSON 请求体**  | `POST /api/articles` + JSON  | `req.body`                         | `@PostMapping` + `@RequestBody CreateArticleRequest req`     |

**每个注解的细节注意**：

1. **`@RequestParam(required = false)`**：
   - 默认 **`required = true`**！如果不写 `required = false`，前端不传 `?tag=...` 时 Spring 会直接报 `400 Bad Request`；
   - 加上 `required = false` 后，前端不传时 Java 里收到的就是 `null`。
2. **`@GetMapping("/{id}")` + `@PathVariable Long id`**：
   - 路径里的花括号名字 `{id}` 和方法参数名 `id` 一致时，Spring 会自动把路径里的 `"42"` 转成 `Long` 类型的 `42L`。
3. **`@PostMapping` + `@RequestBody`**：
   - 告诉 Spring：“去读 HTTP 请求体里的 JSON，并用内置 Jackson 自动反序列化成这个 Java `record` 对象！”
   - （如果漏写 `@RequestBody`，Spring 会试图从 URL 查询参数里读，导致拿不到 JSON 体里的字段，全变成 `null`！）

---

### 4. 用 `ResponseEntity<T>` 精确控制 HTTP 状态码

S1 里我们直接 `return 对象`，Spring 默认返回 `200 OK`。
但如果前端查 `GET /api/articles/999`，数据库里没有这条记录，按 RESTful 规范应该返回 **`404 Not Found`**，这时用 **`ResponseEntity<T>`**（对照 Express 的 `res.status(404).end()`）：

- 返回 **200 + JSON 数据**：`ResponseEntity.ok(article)`
- 返回 **404 空响应**：`ResponseEntity.notFound().build()`

结合 S3 学的 `Optional`，在 Controller 里查单个资源有 **2 种等价写法**（你挑顺手的写都行）：

```java
// 写法 A：Optional 链式写法（现代 Java 最常见，1 行搞定）
@GetMapping("/{id}")
public ResponseEntity<Article> getById(@PathVariable Long id) {
    return articleService.getById(id)
            .map(ResponseEntity::ok)                        // 有值 → 包装成 200 OK + JSON
            .orElseGet(() -> ResponseEntity.notFound().build()); // 没值 → 404 Not Found
}

// 写法 B：if 展开写法（逻辑完全等价，更好读）
@GetMapping("/{id}")
public ResponseEntity<Article> getById(@PathVariable Long id) {
    Optional<Article> result = articleService.getById(id);
    if (result.isEmpty()) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(result.get());
}
```

---

### 5. DTO 与 `@Valid` 参数校验（对标前端表单校验 / Zod）

#### 为什么创建接口要单独建一个 `CreateXxxRequest`（DTO）？

- **DTO（Data Transfer Object，数据传输对象）**：专门用来接前端入参的对象；
- 如果直接拿数据库模型 `Article(id, title, ...)` 接参，前端可以恶意多传一个 `id` 或 `role: "ADMIN"` 字段；拆出独立的 `CreateArticleRequest` 只暴露允许前端提交的字段，更安全、校验规则也更清晰。

#### 开启参数校验必须满足 **3 个条件**（漏一个都不生效！）：

1. **`pom.xml` 引入依赖**：`spring-boot-starter-validation`（本节 `pom.xml` 我已帮你加好，但务必记住：**Spring Boot 3 默认不带它，必须手动加！**）
2. **在 DTO 字段前贴校验注解**（来自 `jakarta.validation.constraints.*`）：

| 注解                          | 适用类型                                            | 含义与示例                                                                                                              |
| :---------------------------- | :-------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------- |
| **`@NotBlank`**       | **仅 `String`**                             | 不能是 `null`，不能是 `""`，也**不能全是空格 `"   "`**（最常用！）                                          |
| **`@NotEmpty`**       | `String` / 集合 / 数组                            | 不能是 `null` 或长度 0（⚠️ 但 `"   "` 纯空格会被放过！）                                                          |
| **`@NotNull`**        | **任意对象类型**（如 `Integer` / `Long`） | 只检查不能为 `null`（数字类型不能用 `@NotBlank`，必须用 `@NotNull`！）                                            |
| **`@Size`**           | `String` / 集合                                   | 限制长度范围：`@Size(min = 2, max = 30, message = "长度需在 2~30 之间")`                                              |
| **`@Min` / `@Max`** | 整数（`Integer` / `Long`）                      | 限制数值下限/上限：`@Min(value = 100, message = "不能小于 100")`、`@Max(value = 32000, message = "不能大于 32000")` |

> **小提示**：`message = "..."` 参数用来定义校验失败时的提示文案；如果省略，Spring 会使用英文默认提示。写上中文 `message` 是生产好习惯！

**完整 DTO 示例（文章创建入参）**：

```java
import jakarta.validation.constraints.*;

public record CreateArticleRequest(
        @NotBlank(message = "标题不能为空")
        @Size(min = 2, max = 50, message = "标题长度需在 2~50 之间")
        String title,

        @NotNull(message = "字数限制不能为空")
        @Min(value = 100, message = "最少 100 字")
        @Max(value = 10000, message = "最多 10000 字")
        Integer wordLimit
) {}
```

3. **在 Controller 参数上必须加 `@Valid`**：

```java
@PostMapping
public Article create(@Valid @RequestBody CreateArticleRequest request) {
    return articleService.create(request);
}
```

> **⚠️ 经典踩坑**：如果只在 DTO 上写了 `@NotBlank` / `@Min`，但 Controller 里忘了写 **`@Valid`**，校验**压根不会执行**！加上 `@Valid` 后，只要前端传了非法数据，Spring 会在进入方法体之前自动拦截并返回 **`400 Bad Request`**。（下一节 S5 我们会用 `@RestControllerAdvice` 把 400 错误包装成前端喜欢的统一 JSON 格式。）

---

## 二、 30 分钟实战任务：搭建「Prompt 模板管理」三层骨架

项目路径：`s04-boot-architecture`（依赖已提前拉好并编译通过）。
我已经帮你写好了模型 [PromptTemplate.java](../s04-boot-architecture/src/main/java/com/coach/prompt/model/PromptTemplate.java) 和内存持久层 [PromptRepository.java](../s04-boot-architecture/src/main/java/com/coach/prompt/repository/PromptRepository.java)（先花 1 分钟读一遍，看看它提供了哪些方法：`findAll()`、`findById(id)`、`save(name, category, content, maxTokens)`）。

### 请按顺序补全下面 3 个文件中的 `TODO`：

1. **任务 1：DTO 参数校验** → 打开 [CreatePromptRequest.java](../s04-boot-architecture/src/main/java/com/coach/prompt/dto/CreatePromptRequest.java)
   - 给 4 个字段加上对应的校验注解（`name`：`@NotBlank` + `@Size(2~30)`；`category` / `content`：`@NotBlank`；`maxTokens`：`@NotNull` + `@Min(100)` + `@Max(32000)`）。
2. **任务 2：Service 业务层 + 依赖注入** → 打开 [PromptService.java](../s04-boot-architecture/src/main/java/com/coach/prompt/service/PromptService.java)
   - 类上加 `@Service`；
   - 构造方法注入 `PromptRepository`；
   - 实现 `list(String category)`、`getById(Long id)`、`create(CreatePromptRequest request)`。
3. **任务 3：Controller 接口层 + 接参三剑客** → 打开 [PromptController.java](../s04-boot-architecture/src/main/java/com/coach/prompt/controller/PromptController.java)
   - 类上加 `@RestController` 和 `@RequestMapping("/api/prompts")`；
   - 构造方法注入 `PromptService`；
   - 补全 3 个接口：`GET /api/prompts`（可选 `?category=`）、`GET /api/prompts/{id}`（查不到返回 404）、`POST /api/prompts`（`@Valid @RequestBody`）。

### 运行自动接口测试验证（目标：6/6 全绿 ✅）

本次我用 Spring Boot 的 `MockMvc` 给你写了 6 个完整 HTTP 接口自动化测试（不用手动启服务也能模拟真实的 GET/POST 请求）：

- **VS Code 图形化**：打开 [PromptControllerTest.java](../s04-boot-architecture/src/test/java/com/coach/prompt/controller/PromptControllerTest.java)，点击类名或每个 `@Test` 左侧的绿色三角 `▶`；
- **CMD 终端一键全跑**：
  ```cmd
  cd s04-boot-architecture
  mvn test
  ```

---

## 三、 10 分钟复盘 & S4 面试拷问（验收标准）

6 个测试全部变绿后，回复我 **“S4 写完了帮我 Review”**，并用大白话回答这 3 个问题（全部在上面讲过！）：

1. **在 Spring Boot 里，为什么官方推荐使用「构造方法注入」（`private final` + 构造器），而不推荐在字段上直接写 `@Autowired`？**
2. **参数校验注解 `@NotNull` 和 `@NotBlank` 有什么区别？分别适合用在什么类型的字段上？**
3. **如果在 DTO 里写好了 `@NotBlank`、`@Min`，但调用接口传非法数据时却没有拦截返回 `400`，最可能漏了哪两个地方？**
