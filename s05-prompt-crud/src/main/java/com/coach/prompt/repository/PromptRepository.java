package com.coach.prompt.repository;

import com.coach.prompt.model.PromptTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 持久层（Repository）：提供完整的内存版增删改查（CRUD）能力。
 */
@Repository
public class PromptRepository {

    private final Map<Long, PromptTemplate> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public PromptRepository() {
        reset();
    }

    /** 重置并初始化 2 条演示数据 */
    public final void reset() {
        store.clear();
        idGenerator.set(0);
        save("代码审查助手", "coding", "请从可读性、性能、安全三个维度审查以下代码", 2000);
        save("周报润色助手", "writing", "请将以下零散工作记录整理为结构化周报", 1500);
    }

    /** 查全部（按 id 升序） */
    public List<PromptTemplate> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(PromptTemplate::id))
                .toList();
    }

    /** 按 id 查单个 */
    public Optional<PromptTemplate> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /** 新增并自动生成 id */
    public PromptTemplate save(String name, String category, String content, int maxTokens) {
        long id = idGenerator.incrementAndGet();
        PromptTemplate template = new PromptTemplate(id, name, category, content, maxTokens, LocalDateTime.now());
        store.put(id, template);
        return template;
    }

    /** 修改指定 id 的模板；如果 id 不存在则返回 Optional.empty() */
    public Optional<PromptTemplate> update(Long id, String name, String category, String content, int maxTokens) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        PromptTemplate updated = new PromptTemplate(id, name, category, content, maxTokens, LocalDateTime.now());
        store.put(id, updated);
        return Optional.of(updated);
    }

    /** 删除指定 id 的模板；删除成功返回 true，不存在返回 false */
    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
