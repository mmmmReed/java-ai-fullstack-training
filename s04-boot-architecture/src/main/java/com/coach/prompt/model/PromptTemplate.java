package com.coach.prompt.model;

/**
 * 领域模型：Prompt 模板（由服务端生成 id）。
 */
public record PromptTemplate(
        Long id,
        String name,
        String category,
        String content,
        int maxTokens
) {}
