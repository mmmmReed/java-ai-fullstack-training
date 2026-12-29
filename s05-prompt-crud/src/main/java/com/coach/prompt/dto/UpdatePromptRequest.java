package com.coach.prompt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/**
 * 修改 Prompt 模板请求 DTO（PUT /api/prompts/{id} 使用）。
 */
public record UpdatePromptRequest(
        @Schema(description = "新模板名称", example = "高级代码审查助手")
        @NotBlank(message = "模板名称不能为空")
        @Size(min = 2, max = 30, message = "模板名称长度需在 2~30 之间")
        String name,

        @Schema(description = "新分类", example = "coding")
        @NotBlank(message = "分类不能为空")
        String category,

        @Schema(description = "新提示词内容", example = "请从架构、性能、安全三个维度审查代码并给出重构示例")
        @NotBlank(message = "提示词内容不能为空")
        String content,

        @Schema(description = "新的最大 Token 数", example = "8192")
        @NotNull(message = "maxTokens 不能为空")
        @Min(value = 100, message = "maxTokens 最小为 100")
        @Max(value = 32000, message = "maxTokens 最大为 32000")
        Integer maxTokens
) {}
