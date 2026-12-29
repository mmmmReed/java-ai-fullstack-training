package com.coach.stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.coach.stream.StreamExercises.ApiResult;
import com.coach.stream.StreamExercises.TokenUsage;
import com.coach.stream.StreamExercises.User;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StreamExercisesTest {

    private final List<User> sampleUsers = List.of(
            new User("alice", "FE", true, "  Alice@Demo.COM "),
            new User("bob", "BE", false, null),
            new User("charlie", "FE", true, "   "),
            new User("diana", "AI", true, "diana@demo.com")
    );

    @Test
    void test1_extractActiveNames() {
        assertEquals(
                List.of("ALICE", "CHARLIE", "DIANA"),
                StreamExercises.extractActiveNames(sampleUsers)
        );
    }

    @Test
    void test2_sumPromptTokensByModel() {
        var usages = List.of(
                new TokenUsage("deepseek-chat", 100, 50),
                new TokenUsage("qwen-max", 300, 120),
                new TokenUsage("deepseek-chat", 250, 80)
        );
        assertEquals(350, StreamExercises.sumPromptTokensByModel(usages, "deepseek-chat"));
        assertEquals(0, StreamExercises.sumPromptTokensByModel(usages, "gpt-4o"));
    }

    @Test
    void test3_countByRole() {
        assertEquals(
                Map.of("FE", 2L, "BE", 1L, "AI", 1L),
                StreamExercises.countByRole(sampleUsers)
        );
    }

    @Test
    void test4_findUserEmail() {
        assertEquals("alice@demo.com", StreamExercises.findUserEmail(sampleUsers, "alice"));
        assertEquals("unknown@local", StreamExercises.findUserEmail(sampleUsers, "bob"));     // email 为 null
        assertEquals("unknown@local", StreamExercises.findUserEmail(sampleUsers, "charlie")); // email 为空白
        assertEquals("unknown@local", StreamExercises.findUserEmail(sampleUsers, "ghost"));   // 用户不存在
    }

    @Test
    void test5_apiResult() {
        ApiResult<String> ok = ApiResult.ok("hello");
        assertEquals(200, ok.code());
        assertEquals("OK", ok.message());
        assertEquals("hello", ok.data());

        ApiResult<Void> fail = ApiResult.fail(400, "参数错误");
        assertEquals(400, fail.code());
        assertEquals("参数错误", fail.message());
        assertNull(fail.data());
    }
}
