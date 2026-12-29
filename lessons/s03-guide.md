# S3：面向对象、泛型、Lambda、Stream API 与 Optional

> **预计耗时**：60 分钟（15m 概念对照 + 35m 5 道 JUnit 单测题 + 10m 复盘与面试拷问）
> **今天的目标**：摆脱啰嗦的 `for` 循环，用 Java 21 的 **Stream + Optional + 泛型** 写出像 TypeScript 一样简洁优雅的现代 Java 代码，顺便为 S4/S5 的 Spring 依赖注入和统一返回体 `Result<T>` 打好地基。

---

## 一、 15 分钟概念对照（TypeScript → Java 21）

### 1. Lambda 与方法引用（几乎就是 JS 箭头函数）

| JS / TS                  | Java 21                 | 说明                                                                              |
| :----------------------- | :---------------------- | :-------------------------------------------------------------------------------- |
| `u => u.active`        | `u -> u.active()`     | Java 用单箭头 `->`，不是 `=>`                                                 |
| `u => u.name`          | `User::name`          | **方法引用**：当 Lambda 只是调用一个现成方法时，可以简写成 `类名::方法名` |
| `s => s.toUpperCase()` | `String::toUpperCase` | 同上，极度清爽                                                                    |

---

### 2. Stream API（Java 版的 `.filter().map().reduce()`）

还记得昨天 S2 写的 `for` 循环吗？用 Stream 只需要一条链子：

```ts
// TypeScript
const names = users
  .filter(u => u.active)
  .map(u => u.name.toUpperCase());
```

```java
// Java 21（核心区别：必须先 .stream()，最后必须 .toList() 收尾！）
List<String> names = users.stream()
        .filter(User::active)
        .map(u -> u.name().toUpperCase())
        .toList();
```

**高频操作速查表（80% 业务全靠这几个）**：

- **开启流**：`list.stream()`
- **过滤**：`.filter(条件)`
- **映射**：`.map(转换函数)`
- **去重 / 排序**：`.distinct()` / `.sorted()`
- **数值求和**：`.mapToInt(TokenUsage::promptTokens).sum()`
- **收集成列表**：`.toList()`（Java 16+ 专属，注意返回的是**不可变列表**）
- **分组统计（替代昨天 6 行 HashMap 循环！）**：
  ```java
  Map<String, Long> map = users.stream()
          .collect(Collectors.groupingBy(User::role, Collectors.counting()));
  ```

> **⚠️ 面试必考特性：Stream 是惰性求值（Lazy）的**
> 如果只写了 `.filter().map()` 而**没有**写终端操作（如 `.toList()` / `.sum()` / `.collect()`），前面的过滤和映射**一行都不会执行**！而且一个 Stream 只能消费一次。

---

### 3. `Optional<T>`（Java 版的 `?.` 和 `??`）

Java 里没有 TS 的 `user?.email?.toLowerCase() ?? "unknown"` 语法，官方用 `Optional<T>` 容器来防空指针（NPE）：

```java
// 把可能为 null 的值装进 Optional 盒子
String email = Optional.ofNullable(user)
        .map(User::email)            // 如果 user 为 null 或 email 为 null，自动跳过后续步骤
        .map(String::toLowerCase)    // 有值才转小写
        .orElse("unknown@local");    // 兜底默认值（≈ JS 的 ??）
```

- 如果查不到数据想直接抛异常（后端查库最常用）：
  ```java
  User u = findUser(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
  ```
- 和 Stream 结合找第一条匹配记录：
  ```java
  users.stream()
       .filter(u -> "alice".equals(u.name()))
       .findFirst() // 返回 Optional<User>！
  ```

---

### 4. 接口（`interface`）与泛型（`<T>`）

- **接口**：Java 后端大量使用 `interface` 定义能力契约（如 `interface StorageService { String upload(...); }`），不同实现类用 `implements StorageService` 实现它（如本地存储 vs 阿里云 OSS）。下一节 S4 讲 Spring 依赖注入时你会看到它真正的威力。
- **泛型（类比 TS 的 `interface ApiResult<T>`）**：

  ```java
  public record ApiResult<T>(int code, String message, T data) {
      public static <T> ApiResult<T> ok(T data) {
          return new ApiResult<>(200, "OK", data);
      }
  }
  ```

  > 注意静态泛型方法的语法：方法返回值前面的 `<T>` 是声明“这个方法引入了一个泛型类型参数 `T`”。
  >

---

## 二、 35 分钟实战任务：通过 5 道单元测试

打开练习文件：[StreamExercises.java](../s03-stream-optional/src/main/java/com/coach/stream/StreamExercises.java)

补全里面的 5 个任务：

1. `extractActiveNames` —— 用 **1 条 Stream 链** 重写昨天 S2 的过滤 + 转大写
2. `sumPromptTokensByModel` —— 用 `filter` + `mapToInt` + `sum` 统计指定模型的 prompt token 总和
3. `countByRole` —— 用 `Collectors.groupingBy(User::role, Collectors.counting())` 一行分组计数
4. `findUserEmail` —— 用 `stream().filter().findFirst()` + `Optional.map()` + `orElse()` 实现安全链式取值
5. `ApiResult.ok(T data)` & `ApiResult.fail(int code, String message)` —— 手写泛型统一返回体的两个静态工厂方法（S5 直接复用！）

### 运行测试验证

- VS Code 打开 [StreamExercisesTest.java](../s03-stream-optional/src/test/java/com/coach/stream/StreamExercisesTest.java) 点绿色三角 `▶`；
- 或 CMD 终端执行：
  ```cmd
  cd s03-stream-optional
  mvn test
  ```

---

## 三、 10 分钟复盘 & S3 面试拷问（验收标准）

5 个测试全绿后，回复我 **“S3 写完了帮我 Review”**，并回答这 3 个问题：

1. **Stream 的“惰性求值”是什么意思？如果只写 `list.stream().filter(...)` 不加 `.toList()` 会执行过滤吗？**
2. **`Optional.orElse(defaultVal)` 和 `Optional.orElseGet(() -> createDefault())` 有什么区别？（提示：如果默认值需要查库或耗时计算，用哪个？）**
3. **为什么 Java 的 `ApiResult.ok(T data)` 在 `static` 后面必须多写一个 `<T>`？**
