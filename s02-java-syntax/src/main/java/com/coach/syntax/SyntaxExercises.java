package com.coach.syntax;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * S2 实战练习：补全下面 5 个方法，然后运行 SyntaxExercisesTest，让 5 个测试全部变绿！
 */
public class SyntaxExercises {

    public record TokenUsage(String model, int promptTokens, int completionTokens) {
        public int total() {
            return promptTokens + completionTokens;
        }
    }

    public record User(String name, String role, boolean active) {
    }

    /**
     * 练习 1：判断是否为有效 VIP 用户
     * 规则：
     * - level 不为 null 且 >= 3
     * - status 严格等于 "ACTIVE"（注意防范 status 为 null 导致空指针！）
     */
    public static boolean isVipUser(Integer level, String status) {
        if (level == null || level < 3) {
            return false;
        }
        if (!"ACTIVE".equals(status)) {
            return false;
        }
        // TODO: 实现判断逻辑
        return true;
    }

    /**
     * 练习 2：统计所有请求消耗的总 Token 数
     * 规则：
     * - 如果 usages 为 null 或空列表，返回 0
     * - 累加每个 TokenUsage 的 promptTokens + completionTokens（可以直接调用 usage.total()）
     */
    public static int totalTokens(List<TokenUsage> usages) {
        if (usages == null || usages.isEmpty()) {
            return 0;
        }

        int total = 0;
        for (TokenUsage usage : usages) {
            total += usage.total();
        }
        return total;

    }

    /**
     * 练习 3：提取所有启用状态（active == true）用户的姓名，并转为全大写
     * 示例：[User("alice", "fe", true), User("bob", "be", false)] -> ["ALICE"]
     * 提示：用 new ArrayList<String>() 收集结果，字符串转大写用 .toUpperCase()
     */
    public static List<String> extractActiveNames(List<User> users) {
        List<String> result = new ArrayList<>();
        for (User user : users) {
            if (user.active()) {
                result.add(user.name().toUpperCase());
            }
        }

        return result;
    }

    /**
     * 练习 4：按角色（role）统计用户人数
     * 示例：[User("a", "FE", true), User("b", "BE", true), User("c", "FE", false)]
     * -> {"FE": 2, "BE": 1}
     * 提示：使用 HashMap + counts.getOrDefault(user.role(), 0) + 1
     */
    public static Map<String, Integer> countByRole(List<User> users) {
        Map<String, Integer> map = new HashMap();
        for (User user : users) {
            String role = user.role();
            int count = map.getOrDefault(user.role(), 0);
            map.put(role, count + 1);
        }

        return map;
    }

    /**
     * 练习 5：清洗并去重标签（保持原始先后顺序！）
     * 规则：
     * - 忽略 null 和纯空白字符串（提示：tag == null || tag.isBlank())
     * - 去掉首尾空格（.trim()）并转成小写（.toLowerCase())
     * - 去重且保持首次出现的顺序（提示：用 LinkedHashSet，最后 new ArrayList<>(set) 返回）
     * 示例：[" Vue3 ", "java", "", "vue3", null, " AI"] -> ["vue3", "java", "ai"]
     */
    public static List<String> uniqueTags(List<String> rawTags) {
        Set<String> set = new LinkedHashSet<>();
        for (String rawTag : rawTags) {
            if (rawTag == null || rawTag.isBlank()) {
                continue;
            }
            String cleaned = rawTag.trim().toLowerCase();

            set.add(cleaned);
        }
        // TODO: 实现清洗与保序去重逻辑
        return new ArrayList<>(set);
    }
}
