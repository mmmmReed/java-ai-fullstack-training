-- 任务 2：为 S5 的「Prompt 模板管理」设计 MySQL 8 建表 SQL 与初始化数据
-- 对应 Java 模型字段：id, name, category, content, max_tokens, deleted, created_at, updated_at
--
-- 切到我们刚创建的数据库
USE ai_coach;

-- =========================================================
-- TODO 2-1：补全 CREATE TABLE IF NOT EXISTS prompt_template (...)
-- 要求字段与规范：
--   1. id          : BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'
--   2. name        : VARCHAR(64)  NOT NULL COMMENT '模板名称'
--   3. category    : VARCHAR(32)  NOT NULL COMMENT '模板分类'
--   4. content     : TEXT         NOT NULL COMMENT '提示词内容'
--   5. max_tokens  : INT          NOT NULL DEFAULT 2000 COMMENT '最大Token数'
--   6. deleted     : TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0正常 1已删)'
--   7. created_at  : DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
--   8. updated_at  : DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
--   9. 索引        : INDEX idx_category (category)
--  10. 表尾部      : ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Prompt 模板表';
-- =========================================================

-- 请在下面写出完整的 CREATE TABLE 语句：
CREATE TABLE IF NOT EXISTS prompt_template(
    id         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name       VARCHAR(64)  NOT NULL COMMENT '模板名称',
    category   VARCHAR(32)  NOT NULL COMMENT '模板分类',
    content    TEXT         NOT NULL COMMENT '提示词内容',
    max_tokens INT          NOT NULL DEFAULT 2000 COMMENT '最大Token数',
    deleted    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0正常 1已删)',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX  idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Prompt 模板表';



-- =========================================================
-- TODO 2-2：往 prompt_template 插入 3 条初始演示数据
-- 提示：id / deleted / created_at / updated_at 都有自增或默认值，INSERT 时只需写 (name, category, content, max_tokens)
-- 要求至少包含：
--   1. 分类为 'coding' 的模板 2 条（例如「代码审查助手」、「SQL优化顾问」）
--   2. 分类为 'writing' 的模板 1 条（例如「周报润色助手」，内容里可以试着放一个 Emoji 🚀 验证 utf8mb4！）
-- =========================================================

-- 请在下面写出 INSERT INTO 语句：
INSERT INTO prompt_template (name, category, content, max_tokens) VALUES ('前端模板', 'coding', 'VUE3 🚀', 28000),
    ('后端模板', 'writing', 'Spring 全家桶', 4500),
    ('CODE模板', 'coding', '测试编程', 8900);



-- =========================================================
-- TODO 2-3：写 2 条高频查询验证 SQL（直接写在下面即可）
--   1. 查询全部未删除（deleted = 0）且分类为 'coding' 的模板，按 id 升序排列
--   2. 按 category 分组统计每个分类各有多少条模板（提示：GROUP BY category + COUNT(*)）
-- =========================================================

-- 查询 1：
SELECT * FROM prompt_template WHERE deleted = 0 AND category = 'coding' ORDER BY id ASC;

-- 查询 2：
SELECT category,COUNT(*) FROM prompt_template WHERE deleted = 0  GROUP BY category;
