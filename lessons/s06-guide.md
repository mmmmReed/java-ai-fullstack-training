# S6：Docker Compose 一键拉起 MySQL 8 + Redis 7，连库建表与核心操作

> **预计耗时**：60 分钟（15m 概念精讲 + 15m 补全 `docker-compose.yml` 并拉起容器 + 20m 手写建表/查询 SQL 并落库 + 10m Redis 体验与面试拷问）
> **今天的目标**：正式告别 S5 的内存 `Map`，用企业级标准方式（Docker Compose）在本地搭起 **MySQL 8 + Redis 7** 基础设施（接下来 **S7 ~ S20 全程复用这套环境！**），并亲手设计落库第一张业务表 `prompt_template`。
>
> **✅ 教练承诺**：本节用到的**每一个 YAML 配置项、每一条建表 SQL 语法、每一个 Redis 命令**，以及文末 **3 道面试拷问**，下面全部提前讲透，绝不超纲！

---

## 一、 15 分钟概念精讲

### 1. Docker Compose 到底解决什么痛点？（前端类比）

以前装 MySQL / Redis，要在 Windows 上下载安装包、配环境变量、改系统服务，换台电脑或者重装系统全得重来，卸载还清不干净。
**Docker Compose** 就像后端的 **`package.json`**：把项目依赖的数据库、缓存写成一份声明式清单 `docker-compose.yml`，以后不管在谁的电脑还是线上服务器：

- **一键启动**：`docker compose up -d`（`-d` 表示后台运行，不占终端窗口）
- **查看状态**：`docker compose ps`（看到 `Up (healthy)` 就大功告成）
- **查看日志**：`docker compose logs -f mysql`（排错神器！）
- **一键停止**：`docker compose down`（只停容器，不会删掉持久化数据卷！）

#### `docker-compose.yml` 核心字段逐项拆解（作业任务 1 全靠这 5 个）：

```yaml
services:
  demo-db:
    image: mysql:8.0                   # 镜像名（类似 npm 包名 + 版本号）
    container_name: my-mysql           # 给容器起个好记的名字，方便 docker exec 进入
    restart: unless-stopped            # 电脑/Docker 重启时自动拉起，除非你手动停止
    ports:
      - "3306:3306"                    # ⚠️ 端口映射："宿主机端口:容器内部端口"（左外右内，别写反！）
    environment:                       # 传给容器的环境变量（首次启动生效）
      MYSQL_ROOT_PASSWORD: "123456"    # root 账号密码
      MYSQL_DATABASE: "my_db"          # 启动时自动帮你建好这个数据库
      TZ: "Asia/Shanghai"              # 时区设为北京时间（否则默认差 8 小时！）
    volumes:
      - mysql_data:/var/lib/mysql      # ⚠️ 数据卷挂载："宿主机命名卷:容器内数据目录"
    command: ...                       # 覆盖容器默认启动命令（比如给 Redis 加密码和持久化）
```

> **🔥 必懂概念：为什么必须配 `volumes` 数据卷挂载？**
> Docker 容器本身是**临时沙盒**，容器删掉重建时，容器内部的文件会**全部清空**！
> 配了 `volumes: - mysql_data:/var/lib/mysql` 后，MySQL 写入 `/var/lib/mysql` 的真实数据会持久化保存在宿主机的命名卷 `mysql_data` 里——哪怕执行 `docker compose down` 删了容器再重新 `up -d`，你的表和数据依然**完好无损**！

---

### 2. MySQL 8 建表核心规范（对应 Java 类型 + 面试必考）

#### ① Java 类型 ↔ MySQL 字段类型速查表

| Java 类型（S5 `PromptTemplate`） | MySQL 推荐类型                                 | 为什么这么选？                                                                                            |
| :--------------------------------- | :--------------------------------------------- | :-------------------------------------------------------------------------------------------------------- |
| `Long id`                        | `BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY` | 64 位整数（上限极大，防 `INT` 超过 21 亿溢出），自增主键                                                |
| `String name`（短文本）          | `VARCHAR(64)`                                | 变长字符串，按实际长度省空间，适合标题、名称、分类                                                        |
| `String content`（长文本）       | `TEXT`                                       | 提示词/文章正文可能几千字，`TEXT` 最多可存 64KB                                                         |
| `int maxTokens`                  | `INT`                                        | 常规 32 位整数                                                                                            |
| 逻辑删除标志                       | `TINYINT NOT NULL DEFAULT 0`                 | 只占 1 字节：`0` 表示正常，`1` 表示已删除（**生产很少真 `DELETE` 删数据，怕误删不可恢复！**） |
| `LocalDateTime`                  | `DATETIME`                                   | 精确到秒的日期时间                                                                                        |

#### ② 两个极其高频的建表细节：

1. **字符集必须用 `utf8mb4`，绝不用 `utf8`！**
   - MySQL 里历史遗留的 `utf8` 其实是“阉割版”（最多只支持 3 字节字符），一旦前端用户输入一个 **Emoji 表情（如 🚀、😀，占 4 字节）**，插库就会直接报错！
   - **`utf8mb4`** 才是真正完整的 UTF-8（支持 4 字节），所以生产建表尾部永远写死：`ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci`。
2. **常用查询列加普通索引 `INDEX idx_xxx (列名)`**：
   - 就像书的目录——我们经常按 `category` 查模板（`WHERE category = 'coding'`），建上 `INDEX idx_category (category)` 后，以后数据涨到几十万条也能毫秒级命中，不用逐行全表扫描。

#### ③ 完整建表 + 增查示例（以「用户表 `sys_user`」为例，语法 100% 对应今天作业）：

```sql
USE ai_coach;

CREATE TABLE IF NOT EXISTS sys_user (
    id         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username   VARCHAR(64)  NOT NULL COMMENT '用户名',
    role       VARCHAR(32)  NOT NULL COMMENT '角色',
    bio        TEXT         NOT NULL COMMENT '个人简介',
    age        INT          NOT NULL DEFAULT 18 COMMENT '年龄',
    deleted    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0正常 1已删)',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入多条数据（有自增或默认值的字段可以省略）
INSERT INTO sys_user (username, role, bio, age) VALUES
    ('alice', 'admin', '全栈工程师 🚀', 28),
    ('bob',   'dev',   '前端开发',     26);

-- 条件查询 + 排序
SELECT * FROM sys_user WHERE deleted = 0 AND role = 'admin' ORDER BY id ASC;

-- 分组统计（对应 S3 学过的 Collectors.groupingBy + counting！）
SELECT role, COUNT(*) AS total FROM sys_user WHERE deleted = 0 GROUP BY role;
```

---

### 3. Redis 7 快速入门（4 个最常用命令）

先把 Redis 理解成一台**跑在内存里的超级 `Map`**（读写速度比 MySQL 快几十倍，支持给每个 key 设倒计时自动销毁，专治热点缓存、短信验证码、AI 接口限流、Token 黑名单）。

容器启动后，用下面 4 个命令就能上手体验：

- **`SET key value`**：存一个值（比如 `SET coach:hello "world"`）
- **`GET key`**：取值（比如 `GET coach:hello`）
- **`EXPIRE key 秒数`**：给已有 key 设置过期时间（也可以一步到位写成 `SET code:1001 "8848" EX 300`，300 秒后自动消失）
- **`TTL key`**：查看 key 还剩多少秒过期（**面试必背两个特殊返回值**）：
  - 正整数（如 `295`）：还剩 295 秒过期；
  - **`-1`**：key 存在，但**永不过期**（没设过过期时间）；
  - **`-2`**：key **不存在**（或者已经过期被自动删掉了）。

---

## 二、 40 分钟实战任务

### 任务 1（15 分钟）：补全 `docker-compose.yml` 并一键启动 MySQL 8 + Redis 7

1. 打开 [docker-compose.yml](../infra/docker-compose.yml)，按注释补全里面的 **4 个 TODO**（`ports`、`environment`、`volumes`、Redis `command`）。
2. 在终端进入 `infra` 目录并启动容器（镜像我已帮你提前拉好，启动只要几秒！）：
   ```cmd
   cd infra
   docker compose up -d
   docker compose ps
   ```

   看到 `ai-coach-mysql` 和 `ai-coach-redis` 都是 **`Up (healthy)`** 即成功！

---

### 任务 2（15 分钟）：手写建表、插数与查询 SQL 并落库

1. 打开 [01_init_prompt.sql](../infra/sql/01_init_prompt.sql)，按要求补全 **3 个 TODO**：
   - `CREATE TABLE IF NOT EXISTS prompt_template (...)`
   - `INSERT INTO prompt_template (...) VALUES ...`（至少 3 条，包含 2 条 `coding` + 1 条 `writing`，试着放一个 Emoji 🚀 验证 `utf8mb4`！）
   - 2 条查询 SQL（按分类筛选未删除模板 + 按 `category` 分组计数）
2. **执行 SQL 脚本落库**（任选你最顺手的方式）：
   - **方式 A（推荐，命令行一键执行，0 安装）** —— 在 CMD / PowerShell 的 `infra` 目录运行：
     ```cmd
     docker exec -i ai-coach-mysql mysql -uroot -p123456 --default-character-set=utf8mb4 < sql/01_init_prompt.sql
     ```
   - **方式 B（图形化工具 DBeaver / VS Code 数据库插件）**：
     - 如果你本机装了 **DBeaver**（或想装）：新建 MySQL 连接，填 `localhost` / `3306` / 账号 `root` / 密码 `123456` / 库名 `ai_coach`；
     - **⚠️ DBeaver 连 MySQL 8 必踩 1 号坑**：点「驱动属性（Driver properties）」，把 **`allowPublicKeyRetrieval`** 改成 **`true`**，否则会报 `Public Key Retrieval is not allowed`！
     - （如果你不想下几百 MB 的 DBeaver，告诉我一声，我可以直接帮你装一个轻量 **VS Code MySQL 插件**，就在编辑器里可视化看表！）

---

### 任务 3（10 分钟）：亲手体验 Redis 4 个核心命令

在终端执行（进入容器内的 `redis-cli` 并用密码 `123456` 登录）：

```cmd
docker exec -it ai-coach-redis redis-cli -a 123456
```

进去后依次敲这 4 行，亲眼看看返回值：

```redis
SET s6:user "moy"
TTL s6:user
SET s6:code "2026" EX 600
TTL s6:code
```

敲完 `exit` 退出即可（请保留 `s6:user` 和 `s6:code` 两个 key，等下我连进 Redis 自动帮你验收！）。

---

## 三、 10 分钟复盘 & S6 面试拷问（验收标准，全部出自讲义！）

全部完成后，回复我 **“S6 做完了帮我验收”**（我会直接连进你的 MySQL 和 Redis 容器跑自动验收检查！），并回答这 3 个问题：

1. **在 `docker-compose.yml` 里，为什么一定要给 MySQL 配置 `volumes` 数据卷挂载？如果不配会有什么后果？**
2. **MySQL 建表时，为什么字符集必须选 `utf8mb4` 而不是 `utf8`？**
3. **Redis 里执行 `TTL mykey` 返回 `-1` 和 `-2` 分别代表什么意思？**
