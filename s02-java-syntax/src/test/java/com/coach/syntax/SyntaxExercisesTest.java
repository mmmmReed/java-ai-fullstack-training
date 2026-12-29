package com.coach.syntax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.coach.syntax.SyntaxExercises.TokenUsage;
import com.coach.syntax.SyntaxExercises.User;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SyntaxExercisesTest {

    @Test
    void test1_isVipUser() {
        assertTrue(SyntaxExercises.isVipUser(3, "ACTIVE"));
        assertTrue(SyntaxExercises.isVipUser(5, new String("ACTIVE"))); // 故意 new String，测你有没有用 .equals()
        assertFalse(SyntaxExercises.isVipUser(2, "ACTIVE"));
        assertFalse(SyntaxExercises.isVipUser(null, "ACTIVE"));
        assertFalse(SyntaxExercises.isVipUser(5, null));
        assertFalse(SyntaxExercises.isVipUser(5, "DISABLED"));
    }

    @Test
    void test2_totalTokens() {
        var usages = List.of(
                new TokenUsage("deepseek-chat", 120, 80),
                new TokenUsage("qwen-max", 300, 150)
        );
        assertEquals(650, SyntaxExercises.totalTokens(usages));
        assertEquals(0, SyntaxExercises.totalTokens(List.of()));
        assertEquals(0, SyntaxExercises.totalTokens(null));
    }

    @Test
    void test3_extractActiveNames() {
        var users = List.of(
                new User("alice", "FE", true),
                new User("bob", "BE", false),
                new User("charlie", "AI", true)
        );
        assertEquals(List.of("ALICE", "CHARLIE"), SyntaxExercises.extractActiveNames(users));
    }

    @Test
    void test4_countByRole() {
        var users = List.of(
                new User("a", "FE", true),
                new User("b", "BE", true),
                new User("c", "FE", false),
                new User("d", "AI", true),
                new User("e", "FE", true)
        );
        assertEquals(Map.of("FE", 3, "BE", 1, "AI", 1), SyntaxExercises.countByRole(users));
    }

    @Test
    void test5_uniqueTags() {
        // 注意：List.of 不允许包含 null 元素，所以这里用 Arrays.asList 构造带 null 的测试数据
        var raw = Arrays.asList(" Vue3 ", "java", "  ", "vue3", null, "  AI", "JAVA");
        assertEquals(List.of("vue3", "java", "ai"), SyntaxExercises.uniqueTags(raw));
    }
}
