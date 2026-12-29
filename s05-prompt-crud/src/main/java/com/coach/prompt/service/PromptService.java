package com.coach.prompt.service;

import com.coach.prompt.dto.CreatePromptRequest;
import com.coach.prompt.dto.UpdatePromptRequest;
import com.coach.prompt.exception.BusinessException;
import com.coach.prompt.model.PromptTemplate;
import com.coach.prompt.repository.PromptRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 任务 3：升级 Service 层（完整 CRUD + 找不到数据时直接抛 BusinessException）
 *
 * S4 已经写过的 list 和 create 我已帮你保留好，本节专注补全下面 3 个新升级的方法：
 * 1. getById(Long id)
 * 2. update(Long id, UpdatePromptRequest request)
 * 3. delete(Long id)
 */
@Service
public class PromptService {

    private final PromptRepository promptRepository;

    public PromptService(PromptRepository promptRepository) {
        this.promptRepository = promptRepository;
    }

    /** 查询列表（沿用 S4） */
    public List<PromptTemplate> list(String category) {
        if (category == null || category.isBlank()) {
            return promptRepository.findAll();
        }
        return promptRepository.findAll().stream()
                .filter(t -> Objects.equals(category, t.category()))
                .toList();
    }

    /** 创建模板（沿用 S4） */
    public PromptTemplate create(CreatePromptRequest request) {
        return promptRepository.save(
                request.name(),
                request.category(),
                request.content(),
                request.maxTokens());
    }

    /**
     * 按 id 查询单个模板：
     * 查到直接返回 PromptTemplate；
     * 查不到用 .orElseThrow(() -> new BusinessException(404, "模板不存在: " + id)) 抛异常！
     */
    public PromptTemplate getById(Long id) {
        // TODO 3-1: 调用 promptRepository.findById(id) 并用 .orElseThrow(...) 处理不存在的情况
        return promptRepository.findById(id).orElseThrow(() -> new BusinessException(404, "模板不存在：" + id));
    }

    /**
     * 修改指定 id 的模板：
     * 调用 promptRepository.update(id, request.name(), request.category(),
     * request.content(), request.maxTokens())，
     * 查不到同样用 .orElseThrow(() -> new BusinessException(404, "模板不存在: " + id)) 抛异常！
     */
    public PromptTemplate update(Long id, UpdatePromptRequest request) {
        // TODO 3-2: 调用 promptRepository.update(...) 并用 .orElseThrow(...) 处理不存在的情况
        return promptRepository.update(id, request.name(),
                request.category(),
                request.content(),
                request.maxTokens()).orElseThrow(() -> new BusinessException(404, "模板不存在: " + id));
    }

    /**
     * 删除指定 id 的模板：
     * 调用 boolean deleted = promptRepository.deleteById(id);
     * 如果 !deleted，主动 throw new BusinessException(404, "模板不存在: " + id);
     */
    public void delete(Long id) {
        // TODO 3-3: 补全删除逻辑与不存在时的抛异常判断
        boolean deleted = promptRepository.deleteById(id);
        if (!deleted) {
            throw new BusinessException(404, "模板不存在: " + id);
        }
    }
}
