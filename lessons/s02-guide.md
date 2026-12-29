# S2：TS → Java 21 核心语法速通（避坑版）

> **预计耗时**：60 分钟（15m 概念对照 + 35m 完成 5 道单测题 + 10m 复盘与面试拷问）
> **今天的目标**：吃透前端转 Java 最容易踩的 5 个语法坑，通过 5 道带自动单元测试（JUnit 5）的数据转换题，建立强类型集合与 `record` 的肌肉记忆。

---

## 一、 15 分钟概念对照（TypeScript → Java 21）

### 1. 基本类型 vs 包装类（Java 独有，面试必考！）

| 类别                            | 示例                                           | 能否为 `null`                     | 常见使用场景                                                   |
| :------------------------------ | :--------------------------------------------- | :---------------------------------- | :------------------------------------------------------------- |
| **基本类型（Primitive）** | `int`, `long`, `double`, `boolean`     | ❌ 不能（默认值 `0` / `false`） | 局部变量、循环计数、数值计算（省内存、快）                     |
| **包装类（Wrapper）**     | `Integer`, `Long`, `Double`, `Boolean` | ✅ 可以为 `null`                  | 泛型集合（`List<Integer>`）、数据库实体/DTO 字段（可能为空） |

> **⚠️ 坑 1：包装类与字符串比较，永远用 `.equals()`，不要用 `==`！**
>
> - Java 里 `==` 比较基本类型时比**值**，比较对象（`String`、`Integer`）时比**内存地址**！
> - **防空指针（NPE）黄金写法**：把确定不为空的常量放左边：
>   ```java
>   // ❌ 危险：status 为 null 时直接抛 NullPointerException
>   status.equals("ACTIVE")
>
>   // ✅ 安全：哪怕 status 是 null 也只返回 false
>   "ACTIVE".equals(status)
>   // 或者用 Objects.equals(a, b)
>   ```
> - **面试高频彩蛋**：`Integer a = 100; Integer b = 100; a == b` 是 `true`，但 `128 == 128` 却是 `false`！因为 JVM 对 `-128 ~ 127` 做了常量缓存池，超出范围会 `new` 新对象。所以**包装类一律用 `.equals()` 或 `Objects.equals()`**。

---

### 2. `record`：Java 21 给前端最友好的礼物

对比 TS：

```ts
// TypeScript（编译后类型就擦除了）
export interface TokenUsage {
  readonly model: string;
  readonly promptTokens: number;
  readonly completionTokens: number;
}
```

```java
// Java 21（运行时真实存在的不可变数据类）
public record TokenUsage(String model, int promptTokens, int completionTokens) {
    // 可以顺手写计算方法！
    public int total() {
        return promptTokens + completionTokens;
    }
}
```

- **怎么取值？** 注意不是 `usage.model`，而是方法调用 **`usage.model()`**（没有 `get` 前缀）。
- **自带能力**：构造器、访问器、`equals()`、`hashCode()`、`toString()` 全部自动生成。

---

### 3. 三大核心集合：`List` / `Map` / `Set`

| JS / TS 写法                               | Java 21 对应写法                                | 关键注意点                                                                                                     |
| :----------------------------------------- | :---------------------------------------------- | :------------------------------------------------------------------------------------------------------------- |
| `const arr: string[] = []`               | `List<String> list = new ArrayList<>();`      | 增 `list.add(x)`、取 `list.get(i)`、长度 `list.size()`                                                   |
| `const arr = ["a", "b"]`（只读）         | `List<String> list = List.of("a", "b");`      | ⚠️ `List.of(...)` 是**不可变列表**，调用 `.add()` 会抛异常！                                       |
| `const map: Record<string, number> = {}` | `Map<String, Integer> map = new HashMap<>();` | 存 `map.put(k, v)`、取 `map.get(k)`、安全默认 `map.getOrDefault(k, 0)`                                   |
| `new Set(arr)`（去重且保序）             | `Set<String> set = new LinkedHashSet<>();`    | ⚠️ `HashSet` **不保证顺序**，`LinkedHashSet` 才像 JS 的 `Set` 一样**去重且保留插入顺序**！ |

---

### 4. `var` 局部类型推断（千万别和 JS 的 `var` 搞混！）

- Java 的 `var` **只用于方法内部的局部变量**，且**编译期就锁死强类型**（更像 TS 里省略类型标注的 `const`）：
  ```java
  var counts = new HashMap<String, Integer>(); // 编译期类型依然是 HashMap<String, Integer>
  var name = "Vue3";                           // String，不能再赋值为 123
  ```
- 不能用于方法参数、返回值或类字段。

---

## 二、 35 分钟实战任务：通过 5 道单元测试

打开练习文件：[SyntaxExercises.java](../s02-java-syntax/src/main/java/com/coach/syntax/SyntaxExercises.java)

你要依次补全里面的 5 个方法（每个方法都有清晰注释和示例）：

1. `isVipUser(Integer level, String status)` —— 基本类型/包装类判空 + 字符串安全判等
2. `totalTokens(List<TokenUsage> usages)` —— `record` 读取 + 循环累加（兼容 `null` 和空列表）
3. `extractActiveNames(List<User> users)` —— `List` 过滤、字符串转大写（`toUpperCase()`）
4. `countByRole(List<User> users)` —— `HashMap` 分组计数（推荐用 `map.getOrDefault(role, 0) + 1`）
5. `uniqueTags(List<String> rawTags)` —— 去空白（`isBlank()` + `trim()`）、转小写、`LinkedHashSet` 保序去重

### 如何运行自动测试（像刷 LeetCode 一样拿 5 个绿勾！）

- **方式 1（VS Code 图形化，最直观）**：打开测试文件 [SyntaxExercisesTest.java](../s02-java-syntax/src/test/java/com/coach/syntax/SyntaxExercisesTest.java)，点击类或每个 `@Test` 方法左侧的 **绿色播放三角 ▶**，逐题变绿！
- **方式 2（CMD 终端一键跑全套）**：
  ```cmd
  cd s02-java-syntax
  mvn test
  ```

---

## 三、 10 分钟复盘 & S2 面试拷问（验收标准）

5 个测试全部变绿后，回复我“S2 写完了”，并用大白话回答这 3 个问题：

1. **为什么 `Integer a = 1000; Integer b = 1000;` 用 `a == b` 会得到 `false`，而 `100 == 100` 却是 `true`？实战中怎么避免这个坑？**
2. **在 Java 里写 `List.of("a", "b")` 后马上调用 `.add("c")` 会发生什么？如果确实需要可修改的列表怎么写？**
3. **如果你要把前端传来的标签数组去重并“保持原来顺序”，为什么应该选 `LinkedHashSet` 而不是 `HashSet`？**
