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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PromptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PromptRepository promptRepository;

    @BeforeEach
    void setUp() {
        // 每个测试前重置内存数据，保证测试互不干扰
        promptRepository.reset();
    }

    @Test
    @DisplayName("1. GET /api/prompts 不传参数时返回全部 2 条模板")
    void testListAllPrompts() throws Exception {
        mockMvc.perform(get("/api/prompts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("代码审查助手"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @DisplayName("2. GET /api/prompts?category=coding 按分类筛选")
    void testListPromptsByCategory() throws Exception {
        mockMvc.perform(get("/api/prompts").param("category", "coding"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("代码审查助手"))
                .andExpect(jsonPath("$[0].category").value("coding"));
    }

    @Test
    @DisplayName("3. GET /api/prompts/1 路径参数查询存在的模板返回 200")
    void testGetByIdFound() throws Exception {
        mockMvc.perform(get("/api/prompts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("代码审查助手"))
                .andExpect(jsonPath("$.maxTokens").value(2000));
    }

    @Test
    @DisplayName("4. GET /api/prompts/999 查询不存在的模板返回 404")
    void testGetByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/prompts/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("5. POST /api/prompts 合法 JSON 创建成功并分配 id=3")
    void testCreatePromptSuccess() throws Exception {
        String validJson = """
                {
                  "name": "SQL优化顾问",
                  "category": "coding",
                  "content": "请分析这条慢查询并给出索引建议",
                  "maxTokens": 4096
                }
                """;

        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("SQL优化顾问"))
                .andExpect(jsonPath("$.maxTokens").value(4096));

        // 再次查询列表确认已保存进去
        mockMvc.perform(get("/api/prompts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("6. POST /api/prompts 非法参数触发 @Valid 校验返回 400")
    void testCreatePromptValidationFail() throws Exception {
        // 用例 A：name 为纯空格（违反 @NotBlank）
        String blankName = """
                {
                  "name": "   ",
                  "category": "coding",
                  "content": "hello",
                  "maxTokens": 1000
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankName))
                .andExpect(status().isBadRequest());

        // 用例 B：name 只有 1 个字（违反 @Size min=2）
        String shortName = """
                {
                  "name": "A",
                  "category": "coding",
                  "content": "hello",
                  "maxTokens": 1000
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortName))
                .andExpect(status().isBadRequest());

        // 用例 C：category 或 content 空白（违反 @NotBlank）
        String blankContent = """
                {
                  "name": "测试模板",
                  "category": "",
                  "content": "   ",
                  "maxTokens": 1000
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankContent))
                .andExpect(status().isBadRequest());

        // 用例 D：maxTokens 为 null（违反 @NotNull）
        String nullTokens = """
                {
                  "name": "测试模板",
                  "category": "coding",
                  "content": "hello"
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nullTokens))
                .andExpect(status().isBadRequest());

        // 用例 E：maxTokens 超出 [100, 32000] 范围（违反 @Min / @Max）
        String tooSmallTokens = """
                {
                  "name": "测试模板",
                  "category": "coding",
                  "content": "hello",
                  "maxTokens": 50
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooSmallTokens))
                .andExpect(status().isBadRequest());

        String tooLargeTokens = """
                {
                  "name": "测试模板",
                  "category": "coding",
                  "content": "hello",
                  "maxTokens": 99999
                }
                """;
        mockMvc.perform(post("/api/prompts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooLargeTokens))
                .andExpect(status().isBadRequest());
    }
}
