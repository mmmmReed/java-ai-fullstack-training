package com.coach.prompt.model;

import java.time.LocalDateTime;

/**
 * 领域模型：Prompt 模板（相比 S4 新增了 updatedAt 更新时间）。
 */
public record PromptTemplate(
        Long id,
        String name,
        String category,
        String content,
        int maxTokens,
        LocalDateTime updatedAt
) {}
