package com.coach.prompt.service;

import com.coach.prompt.dto.CreatePromptRequest;
import com.coach.prompt.model.PromptTemplate;
import com.coach.prompt.repository.PromptRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 任务 2：业务逻辑层（Service）
 *
 * 请按 TODO 顺序补全：
 * 1. 给类加上 @Service 注解，交给 Spring 容器管理
 * 2. 用构造方法注入 PromptRepository（private final 字段 + 构造方法）
 * 3. 实现 list / getById / create 三个业务方法
 */
// TODO 2-1: 在这里加上 @Service 注解
@Service
public class PromptService {

    // TODO 2-2: 声明 private final PromptRepository promptRepository; 并写构造方法注入它
    private final PromptRepository promptRepository;

    public PromptService(PromptRepository promptRepository) {
        this.promptRepository = promptRepository;
    }

    /**
     * 查询 Prompt 模板列表。
     * 规则：
     * - 如果 category 为 null 或空白（category.isBlank()），直接返回 promptRepository.findAll()
     * - 否则用 Stream 过滤出 category 与入参相等的模板并返回列表
     */
    public List<PromptTemplate> list(String category) {
        if (Objects.isNull(category) || category.isBlank()) {
            return promptRepository.findAll();
        }
        // TODO 2-3: 补全按分类过滤逻辑
        return promptRepository.findAll().stream().filter(u -> Objects.equals(category, u.category())).toList();
    }

    /**
     * 按 id 查询单个模板，直接委托给 promptRepository.findById(id)。
     */
    public Optional<PromptTemplate> getById(Long id) {
        // TODO 2-4: 补全按 id 查询逻辑

        return promptRepository.findById(id);

    }

    /**
     * 创建新模板：从 request 取出 4 个字段，调用 promptRepository.save(...) 并返回结果。
     */
    public PromptTemplate create(CreatePromptRequest request) {
        // TODO 2-5: 补全创建逻辑
        return promptRepository.save(
                request.name(),
                request.category(),
                request.content(),
                request.maxTokens());

    }
}
