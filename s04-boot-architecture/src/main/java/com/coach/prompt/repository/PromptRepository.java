package com.coach.prompt.repository;

import com.coach.prompt.model.PromptTemplate;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 持久层（Repository）：负责读写数据。
 * 本节先用线程安全的内存 Map 模拟数据库（S7 会替换成真正的 MySQL + MyBatis-Plus）。
 *
 * 注意类上的 @Repository 注解：Spring 启动时会自动创建并托管它的单例 Bean。
 */
@Repository
public class PromptRepository {

    private final Map<Long, PromptTemplate> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public PromptRepository() {
        reset();
    }

    /** 重置并写入 2 条初始演示数据（测试前也会调用它保证用例之间互不干扰） */
    public final void reset() {
        store.clear();
        idGenerator.set(0);
        save("代码审查助手", "coding", "请从可读性、性能、安全三个维度审查以下代码", 2000);
        save("周报润色助手", "writing", "请将以下零散工作记录整理为结构化周报", 1500);
    }

    /** 查询全部模板（按 id 升序） */
    public List<PromptTemplate> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(PromptTemplate::id))
                .toList();
    }

    /** 根据 id 查询单个模板，不存在时返回 Optional.empty() */
    public Optional<PromptTemplate> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /** 保存新模板并自动分配递增 id */
    public PromptTemplate save(String name, String category, String content, int maxTokens) {
        long id = idGenerator.incrementAndGet();
        PromptTemplate template = new PromptTemplate(id, name, category, content, maxTokens);
        store.put(id, template);
        return template;
    }
}
