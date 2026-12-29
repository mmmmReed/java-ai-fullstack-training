package com.coach.prompt.controller;

import com.coach.prompt.repository.PromptRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PromptCrudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PromptRepository promptRepository;

    @BeforeEach
    void setUp() {
        promptRepository.reset();
    }

    @Test
    @DisplayName("1. GET /api/prompts 返回统一 Result 包装的 2 条模板")
    void test1_listAllPrompts() throws Exception {
        mockMvc.perform(get("/api/prompts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name").value("代码审查助手"));
    }

    @Test
    @DisplayName("2. GET /api/prompts?category=coding 按分类筛选")
    void test2_listByCategory() throws Exception {
        mockMvc.perform(get("/api/prompts").param("category", "coding"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].category").value("coding"));
    }

    @Test
    @DisplayName("3. GET /api/prompts/1 查询成功返回 Result.ok")
    void test3_getByIdSuccess() throws Exception {
        mockMvc.perform(get("/api/prompts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("代码审查助手"));
    }

    @Test
    @DisplayName("4. GET /api/prompts/999 触发 BusinessException 被全局异常处理器拦截为 code=404")
    void test4_getByIdNotFoundHandledGlobally() throws Exception {
        mockMvc.perform(get("/api/prompts/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message", containsString("999")))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("5. POST /api/prompts 创建成功返回 Result.ok(id=3)")
    void test5_createPromptSuccess() throws Exception {
        String json = """
                {
                  "name": "SQL优化顾问",
                  "category": "coding",
                  "content": "请分析慢查询并给出索引建议",
                  "maxTokens": 4096
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(3))
                .andExpect(jsonPath("$.data.name").value("SQL优化顾问"));
    }

    @Test
    @DisplayName("6. POST /api/prompts 非法参数触发 @Valid 被全局异常处理器拦截为 code=400 + 友好提示")
    void test6_createPromptValidationHandledGlobally() throws Exception {
        String invalidJson = """
                {
                  "name": " ",
                  "category": "coding",
                  "content": "hello",
                  "maxTokens": 50
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message", allOf(containsString("name"), containsString("maxTokens"))))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("7. PUT /api/prompts/{id} 修改成功与不存在返回 code=404")
    void test7_updatePrompt() throws Exception {
        String updateJson = """
                {
                  "name": "高级代码审查助手",
                  "category": "coding",
                  "content": "从架构、性能、安全三维度审查",
                  "maxTokens": 8192
                }
                """;

        // 修改存在的 id=1
        mockMvc.perform(put("/api/prompts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("高级代码审查助手"))
                .andExpect(jsonPath("$.data.maxTokens").value(8192));

        // 修改不存在的 id=999
        mockMvc.perform(put("/api/prompts/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    @DisplayName("8. DELETE /api/prompts/{id} 删除成功与不存在返回 code=404")
    void test8_deletePrompt() throws Exception {
        // 删除存在的 id=1
        mockMvc.perform(delete("/api/prompts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(nullValue()));

        // 验证列表只剩 1 条
        mockMvc.perform(get("/api/prompts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // 再次删除 id=1，应返回业务码 404
        mockMvc.perform(delete("/api/prompts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("9. GET /v3/api-docs OpenAPI 接口文档可正常访问且包含 /api/prompts")
    void test9_openApiDocsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("AI Prompt 模板管理 API"))
                .andExpect(jsonPath("$.paths['/api/prompts']").exists());
    }
}
