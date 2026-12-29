package com.coach.prompt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * 创建 Prompt 模板请求 DTO（沿用 S4，并加上了 OpenAPI @Schema 示例说明）。
 */
public record CreatePromptRequest(
        @Schema(description = "模板名称", example = "SQL优化顾问")
        @NotBlank(message = "模板名称不能为空")
        @Size(min = 2, max = 30, message = "模板名称长度需在 2~30 之间")
        String name,

        @Schema(description = "模板分类", example = "coding")
        @NotBlank(message = "分类不能为空")
        String category,

        @Schema(description = "提示词内容", example = "请分析以下 SQL 的执行计划并给出索引优化建议")
        @NotBlank(message = "提示词内容不能为空")
        String content,

        @Schema(description = "最大 Token 数", example = "4096")
        @NotNull(message = "maxTokens 不能为空")
        @Min(value = 100, message = "maxTokens 最小为 100")
        @Max(value = 32000, message = "maxTokens 最大为 32000")
        Integer maxTokens
) {}
