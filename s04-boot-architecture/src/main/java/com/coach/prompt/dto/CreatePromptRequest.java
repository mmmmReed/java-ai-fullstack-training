package com.coach.prompt.dto;

import jakarta.validation.constraints.*;

/**
 * 任务 1：为「创建 Prompt 模板」的请求 DTO 补全参数校验注解。
 *
 * 业务校验规则（每个字段前贴上对应注解即可，import 已提前引入）：
 * 1. name：不能为 null / 空串 / 纯空格（@NotBlank），且长度必须在 2 ~ 30 之间（@Size）
 * 2. category：不能为 null / 空串 / 纯空格（@NotBlank）
 * 3. content：不能为 null / 空串 / 纯空格（@NotBlank）
 * 4. maxTokens：不能为 null（@NotNull），最小值 100（@Min），最大值 32000（@Max）
 */
public record CreatePromptRequest(
                @NotBlank(message = "名称不能为空") @Size(min = 2, max = 30, message = "名称长度需在 2~30 之间")
                // TODO 1-1: 给 name 加上 @NotBlank 和 @Size(min = 2, max = 30, message = "...")
                String name,

                @NotBlank(message = "类别不能为空")
                // TODO 1-2: 给 category 加上 @NotBlank
                String category,

                @NotBlank(message = "内容不能为空")
                // TODO 1-3: 给 content 加上 @NotBlank
                String content,

                @NotNull(message = "maxTokens限制不能为空") @Min(value = 100, message = "最小 100") @Max(value = 32000, message = "最大 32000")
                // TODO 1-4: 给 maxTokens 加上 @NotNull、@Min(100) 和 @Max(32000)
                Integer maxTokens) {
}
