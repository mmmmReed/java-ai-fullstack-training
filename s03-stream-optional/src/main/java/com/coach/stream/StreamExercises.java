package com.coach.stream;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * S3 实战练习：用现代 Java 21（Stream + Optional + 泛型）完成下面 5 个任务！
 * 要求：练习 1 ~ 4 全部使用 Stream / Optional 写法，不要用传统 for 循环。
 */
public class StreamExercises {

    public record User(String name, String role, boolean active, String email) {
    }

    public record TokenUsage(String model, int promptTokens, int completionTokens) {
    }

    /**
     * 练习 1：用 Stream 重写 S2 的提取启用用户名并转大写
     * 提示：users.stream().filter(...).map(...).toList()
     */
    public static List<String> extractActiveNames(List<User> users) {
        List<String> newUser = users.stream().filter(User::active).map(u -> u.name().toUpperCase()).toList();

        return newUser;
    }

    /**
     * 练习 2：统计指定 model 消耗的 promptTokens 总和
     * 规则：
     * - 过滤出 model 匹配的记录（注意用 Objects.equals 或 model.equals(u.model()) 防空指针）
     * - 使用 .mapToInt(TokenUsage::promptTokens).sum() 求和
     */
    public static int sumPromptTokensByModel(List<TokenUsage> usages, String model) {
        int total = usages.stream().filter(u -> Objects.equals(model, u.model())).mapToInt(TokenUsage::promptTokens)
                .sum();

        // TODO: 用 Stream 实现
        return total;
    }

    /**
     * 练习 3：按 role 分组统计用户人数（返回 Map<String, Long>）
     * 提示：Collectors.groupingBy(User::role, Collectors.counting())
     */
    public static Map<String, Long> countByRole(List<User> users) {
        return users.stream().collect(Collectors.groupingBy(User::role, Collectors.counting()));
    }

    /**
     * 练习 4：用 Stream + Optional 安全查找用户邮箱（对标 JS 的 ?. 和 ??）
     * 规则：
     * - 在 users 中找 name 等于 targetName 的第一个用户（.findFirst()）
     * - 取出该用户的 email（可能为 null），去掉首尾空格并转小写
     * - 如果找不到用户，或者 email 为 null / 纯空白（.filter(e -> !e.isBlank())），返回
     * "unknown@local"
     */
    public static String findUserEmail(List<User> users, String targetName) {
        // TODO: 用 stream().filter(...).findFirst().map(...)...orElse("unknown@local")
        // 实现

        return users.stream().filter(user -> Objects.equals(targetName, user.name())).findFirst().map(User::email)
                .filter(e -> !e.isBlank())
                .map(e -> e.trim().toLowerCase()).orElse("unknown@local");
    }

    /**
     * 练习 5：泛型统一返回体（S5 写 Spring Boot 接口会直接复用这个结构！）
     * 要求：
     * - ok(T data)：返回 code=200, message="OK", data=data
     * - fail(int code, String message)：返回 code=code, message=message, data=null
     */
    public record ApiResult<T>(int code, String message, T data) {

        public static <T> ApiResult<T> ok(T data) {
            // TODO: 返回成功的 ApiResult
            return new ApiResult<>(200, "OK", data);
        }

        public static <T> ApiResult<T> fail(int code, String message) {
            // TODO: 返回失败的 ApiResult（data 为 null）
            return new ApiResult<>(code, message, null);
        }
    }
}
