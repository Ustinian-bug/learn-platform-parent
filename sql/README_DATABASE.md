# 学习平台数据库设计文档

## 📋 数据库概述

本学习平台采用微服务架构，数据库使用 MySQL 8.0，包含以下核心功能模块：

- **用户管理** - 用户信息、权限、积分等
- **知识文档** - 技术文章、教程、学习笔记等
- **题目练习** - 各类编程题目、选择题、判断题等
- **资源管理** - 视频教程、文档资料、图片资源等
- **互动功能** - 收藏、评论、点赞等
- **学习记录** - 学习进度、答题历史、错题本等
- **消息通知** - 系统通知、互动消息等

---

## 🗂️ 数据表清单

### 基础表（已有）

| 序号 | 表名 | 说明 | 备注 |
|------|------|------|------|
| 1 | `sys_user` | 用户表 | 包含管理员和普通用户 |
| 2 | `knowledge` | 知识文档表 | Markdown 格式的技术文章 |
| 3 | `question` | 题目表 | 支持单选、多选、判断、编程题 |
| 4 | `resource` | 资源表 | 视频、文档、图片等资源 |

### 新增表

| 序号 | 表名 | 说明 | 主要功能 |
|------|------|------|----------|
| 5 | `favorite` | 收藏表 | 用户收藏知识文档、题目、资源 |
| 6 | `comment` | 评论表 | 支持多级评论和回复 |
| 7 | `learning_record` | 学习记录表 | 记录用户学习行为和进度 |
| 8 | `answer_record` | 答题记录表 | 用户答题历史和成绩 |
| 9 | `wrong_book` | 错题本表 | 用户错题收集和管理 |
| 10 | `message` | 消息通知表 | 系统消息和用户通知 |
| 11 | `user_points` | 用户积分表 | 用户积分账户 |
| 12 | `points_log` | 积分流水表 | 积分变动明细 |

---

## 📊 详细表结构

### 1. sys_user - 用户表

```sql
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `username`    VARCHAR(50)  DEFAULT NULL,      -- 用户名（管理员登录）
  `password`    VARCHAR(100) DEFAULT NULL,      -- 密码（加密存储）
  `openid`      VARCHAR(100) DEFAULT NULL,      -- 微信 openid
  `nickname`    VARCHAR(50)  DEFAULT NULL,      -- 昵称
  `avatar`      VARCHAR(500) DEFAULT NULL,      -- 头像 URL
  `phone`       VARCHAR(20)  DEFAULT NULL,      -- 手机号
  `email`       VARCHAR(100) DEFAULT NULL,      -- 邮箱
  `role`        INT          DEFAULT 2,         -- 角色：1-管理员 2-普通用户 3-VIP
  `status`      INT          DEFAULT 1,         -- 状态：0-禁用 1-启用
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_openid`   (`openid`)
);
```

**字段说明：**
- `role`: 1-管理员（可访问管理后台）、2-普通用户、3-VIP 用户
- `status`: 0-禁用（无法登录）、1-启用（正常使用）
- `openid`: 微信小程序用户唯一标识

---

### 2. knowledge - 知识文档表

```sql
CREATE TABLE `knowledge` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `title`         VARCHAR(200) NOT NULL,        -- 标题
  `content`       LONGTEXT     DEFAULT NULL,    -- 内容 (Markdown)
  `summary`       VARCHAR(500) DEFAULT NULL,    -- 摘要
  `author_id`     BIGINT       DEFAULT NULL,    -- 作者 ID
  `author_name`   VARCHAR(50)  DEFAULT NULL,    -- 作者名称
  `author_avatar` VARCHAR(500) DEFAULT NULL,    -- 作者头像
  `category`      VARCHAR(50)  DEFAULT NULL,    -- 分类
  `tags`          VARCHAR(255) DEFAULT NULL,    -- 标签 (逗号分隔)
  `views`         INT          DEFAULT 0,       -- 浏览量
  `likes`         INT          DEFAULT 0,       -- 点赞数
  `status`        INT          DEFAULT 0,       -- 状态：0-草稿 1-已发布 2-已下架
  `cover_image`   VARCHAR(500) DEFAULT NULL,    -- 封面图片
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_category`  (`category`),
  KEY `idx_status`    (`status`)
);
```

**业务规则：**
- `status`: 0-草稿（仅作者可见）、1-已发布（所有人可见）、2-已下架（仅管理员可见）
- 每次浏览自动增加 `views`
- 点赞操作自动增加 `likes`

---

### 3. question - 题目表

```sql
CREATE TABLE `question` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `content`     TEXT     NOT NULL,           -- 题目内容
  `answer`      TEXT     DEFAULT NULL,       -- 答案
  `options`     TEXT     DEFAULT NULL,       -- 选项 (JSON)
  `type`        INT      DEFAULT 1,          -- 类型：1-单选 2-多选 3-判断 4-编程
  `category`    VARCHAR(50)  DEFAULT NULL,   -- 分类
  `tags`        VARCHAR(255) DEFAULT NULL,   -- 标签
  `difficulty`  INT      DEFAULT 1,          -- 难度：1-简单 2-中等 3-困难
  `use_count`   INT      DEFAULT 0,          -- 使用次数
  `explanation` TEXT     DEFAULT NULL,       -- 解析
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_category`   (`category`),
  KEY `idx_difficulty` (`difficulty`)
);
```

**题目类型：**
- `type = 1`: 单选题（一个正确答案）
- `type = 2`: 多选题（多个正确答案）
- `type = 3`: 判断题（T/F）
- `type = 4`: 编程题（代码解答）

**难度等级：**
- `difficulty = 1`: 简单（基础概念）
- `difficulty = 2`: 中等（应用实践）
- `difficulty = 3`: 困难（综合挑战）

---

### 4. resource - 资源表

```sql
CREATE TABLE `resource` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT,
  `name`           VARCHAR(200) NOT NULL,        -- 资源名称
  `url`            VARCHAR(500) NOT NULL,        -- 资源 URL
  `type`           VARCHAR(20)  DEFAULT NULL,    -- 类型：video/document/image/other
  `size`           BIGINT       DEFAULT 0,       -- 文件大小 (字节)
  `uploader_id`    BIGINT       DEFAULT NULL,    -- 上传者 ID
  `uploader_name`  VARCHAR(50)  DEFAULT NULL,    -- 上传者名称
  `download_count` INT          DEFAULT 0,       -- 下载次数
  `category`       VARCHAR(50)  DEFAULT NULL,    -- 分类
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`        INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_type`     (`type`),
  KEY `idx_category` (`category`)
);
```

**资源类型：**
- `video`: 视频教程
- `document`: 文档资料
- `image`: 图片素材
- `other`: 其他资源

---

### 5. favorite - 收藏表 ⭐ NEW

```sql
CREATE TABLE `favorite` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT   NOT NULL,           -- 用户 ID
  `target_type` INT      NOT NULL,           -- 目标类型：1-知识文档 2-题目 3-资源
  `target_id`   BIGINT   NOT NULL,           -- 目标 ID
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_user_id`    (`user_id`),
  KEY `idx_target`     (`target_type`, `target_id`)
);
```

**功能说明：**
- 用户可以收藏知识文档、题目、资源
- 唯一索引防止重复收藏
- 支持按用户 ID 查询所有收藏

---

### 6. comment - 评论表 💬 NEW

```sql
CREATE TABLE `comment` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`      BIGINT       NOT NULL,        -- 用户 ID
  `user_name`    VARCHAR(50)  DEFAULT NULL,    -- 用户名
  `user_avatar`  VARCHAR(500) DEFAULT NULL,    -- 用户头像
  `target_type`  INT          NOT NULL,        -- 目标类型：1-知识文档 2-题目 3-资源
  `target_id`    BIGINT       NOT NULL,        -- 目标 ID
  `parent_id`    BIGINT       DEFAULT 0,       -- 父评论 ID（0 表示一级评论）
  `content`      TEXT         NOT NULL,        -- 评论内容
  `likes`        INT          DEFAULT 0,       -- 点赞数
  `reply_count`  INT          DEFAULT 0,       -- 回复数
  `status`       INT          DEFAULT 1,       -- 状态：0-待审核 1-已发布 2-已删除
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`      INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_target`     (`target_type`, `target_id`),
  KEY `idx_user_id`    (`user_id`),
  KEY `idx_parent_id`  (`parent_id`),
  KEY `idx_status`     (`status`)
);
```

**评论机制：**
- `parent_id = 0`: 一级评论（直接评论）
- `parent_id > 0`: 回复评论（二级评论）
- `reply_count`: 记录回复数量，便于统计
- `status`: 支持评论审核机制

---

### 7. learning_record - 学习记录表 📚 NEW

```sql
CREATE TABLE `learning_record` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT   NOT NULL,           -- 用户 ID
  `target_type`   INT      NOT NULL,           -- 目标类型：1-知识文档 2-题目 3-资源
  `target_id`     BIGINT   NOT NULL,           -- 目标 ID
  `action_type`   INT      NOT NULL,           -- 操作类型：1-阅读 2-学习 3-下载 4-练习
  `duration`      INT      DEFAULT 0,          -- 学习时长（秒）
  `progress`      INT      DEFAULT 0,          -- 学习进度（百分比）
  `score`         INT      DEFAULT 0,          -- 得分/评分
  `remark`        VARCHAR(500) DEFAULT NULL,   -- 备注
  `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id`    (`user_id`),
  KEY `idx_target`     (`target_type`, `target_id`),
  KEY `idx_action`     (`action_type`),
  KEY `idx_create_time` (`create_time`)
);
```

**行为追踪：**
- `action_type = 1`: 阅读文章
- `action_type = 2`: 学习课程
- `action_type = 3`: 下载资源
- `action_type = 4`: 做题练习

**应用场景：**
- 生成学习报告
- 推荐学习内容
- 统计学习时长

---

### 8. answer_record - 答题记录表 📝 NEW

```sql
CREATE TABLE `answer_record` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT       NOT NULL,        -- 用户 ID
  `question_id`   BIGINT       NOT NULL,        -- 题目 ID
  `question_type` INT          DEFAULT NULL,    -- 题目类型
  `category`      VARCHAR(50)  DEFAULT NULL,    -- 题目分类
  `user_answer`   TEXT         DEFAULT NULL,    -- 用户答案
  `correct_answer` TEXT        DEFAULT NULL,    -- 正确答案
  `is_correct`    INT          DEFAULT 0,       -- 是否正确：0-错误 1-正确
  `time_cost`     INT          DEFAULT 0,       -- 耗时（秒）
  `score`         INT          DEFAULT 0,       -- 得分
  `explanation`   TEXT         DEFAULT NULL,    -- 答案解析
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id`     (`user_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_category`    (`category`),
  KEY `idx_is_correct`  (`is_correct`),
  KEY `idx_create_time` (`create_time`)
);
```

**数据分析：**
- 答题正确率统计
- 各分类掌握程度
- 答题速度分析
- 错题分布分析

---

### 9. wrong_book - 错题本表 ❌ NEW

```sql
CREATE TABLE `wrong_book` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT   NOT NULL,           -- 用户 ID
  `question_id`   BIGINT   NOT NULL,           -- 题目 ID
  `category`      VARCHAR(50)  DEFAULT NULL,   -- 题目分类
  `wrong_count`   INT      DEFAULT 1,          -- 错误次数
  `last_wrong_time` DATETIME DEFAULT NULL,    -- 最后错误时间
  `mastered`      INT      DEFAULT 0,          -- 是否掌握：0-未掌握 1-已掌握
  `note`          TEXT     DEFAULT NULL,       -- 笔记
  `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_question` (`user_id`, `question_id`),
  KEY `idx_user_id`    (`user_id`),
  KEY `idx_category`   (`category`),
  KEY `idx_mastered`   (`mastered`)
);
```

**智能学习：**
- 自动记录答错的题目
- 统计错误次数
- 标记掌握状态
- 支持个人笔记

---

### 10. message - 消息通知表 🔔 NEW

```sql
CREATE TABLE `message` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT       NOT NULL,        -- 用户 ID
  `title`       VARCHAR(200) NOT NULL,        -- 消息标题
  `content`     TEXT         DEFAULT NULL,    -- 消息内容
  `msg_type`    INT          DEFAULT 1,       -- 消息类型：1-系统通知 2-互动消息 3-学习提醒
  `priority`    INT          DEFAULT 1,       -- 优先级：1-普通 2-重要 3-紧急
  `is_read`     INT          DEFAULT 0,       -- 是否已读：0-未读 1-已读
  `read_time`   DATETIME     DEFAULT NULL,    -- 阅读时间
  `link_type`   VARCHAR(50)  DEFAULT NULL,    -- 链接类型
  `link_id`     BIGINT       DEFAULT NULL,    -- 链接目标 ID
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id`   (`user_id`),
  KEY `idx_msg_type`  (`msg_type`),
  KEY `idx_is_read`   (`is_read`),
  KEY `idx_create_time` (`create_time`)
);
```

**消息类型：**
- `msg_type = 1`: 系统通知（公告、维护通知等）
- `msg_type = 2`: 互动消息（评论、点赞、回复等）
- `msg_type = 3`: 学习提醒（学习计划、打卡提醒等）

**优先级：**
- `priority = 1`: 普通消息
- `priority = 2`: 重要消息
- `priority = 3`: 紧急消息

---

### 11. user_points - 用户积分表 💰 NEW

```sql
CREATE TABLE `user_points` (
  `id`               BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT   NOT NULL,        -- 用户 ID
  `total_points`     BIGINT   DEFAULT 0,       -- 总积分
  `used_points`      BIGINT   DEFAULT 0,       -- 已使用积分
  `available_points` BIGINT   DEFAULT 0,       -- 可用积分
  `level`            INT      DEFAULT 1,       -- 等级
  `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`         INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_level`   (`level`)
);
```

**积分规则：**
- `total_points`: 累计获得的所有积分
- `used_points`: 已消费的积分
- `available_points`: 当前可用积分
- `level`: 根据积分设定的用户等级

---

### 12. points_log - 积分流水表 📊 NEW

```sql
CREATE TABLE `points_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT       NOT NULL,        -- 用户 ID
  `change_type` INT          NOT NULL,        -- 变动类型：1-获得 2-消费
  `reason`      VARCHAR(100) DEFAULT NULL,    -- 变动原因
  `points`      BIGINT       NOT NULL,        -- 变动积分
  `balance`     BIGINT       NOT NULL,        -- 变动后余额
  `ref_type`    VARCHAR(50)  DEFAULT NULL,    -- 关联类型
  `ref_id`      BIGINT       DEFAULT NULL,    -- 关联 ID
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `deleted`     INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id`    (`user_id`),
  KEY `idx_change_type` (`change_type`),
  KEY `idx_create_time` (`create_time`)
);
```

**积分获取途径：**
- 每日签到
- 完成学习任务
- 答题奖励
- 发布优质内容
- 邀请好友

**积分消费途径：**
- 兑换 VIP
- 下载付费资源
- 参与付费问答

---

## 🎯 业务场景示例

### 1. 用户学习流程

```
用户登录 → 浏览知识文档 → 收藏感兴趣的内容 → 学习课程 → 
记录学习进度 → 做练习题 → 查看答题记录 → 整理错题本 → 
收到学习提醒 → 提升积分等级
```

### 2. 互动流程

```
用户 A 发布文档 → 用户 B 评论 → 用户 A 回复 → 
用户 C 点赞评论 → 发送互动消息通知
```

### 3. 积分体系

```
用户签到 (+10) → 学习课程 (+20) → 答题正确 (+15) → 
发布笔记 (+25) → 兑换礼品 (-50) → 升级会员 (-100)
```

---

## 📈 数据统计维度

### 用户统计
- 总用户数、活跃用户数
- 用户等级分布
- 用户积分排行

### 内容统计
- 知识文档总数、分类分布
- 题目总数、难度分布
- 资源总数、类型分布

### 学习统计
- 人均学习时长
- 课程完成率
- 答题正确率
- 错题分布

### 互动统计
- 评论数、点赞数
- 收藏数、分享数
- 消息通知数

---

## 🔧 使用说明

### 初始化数据库

```bash
# 确保 MySQL 已启动
mysql -u root -p < sql/init.sql
```

### 配置连接信息

在各服务的 `application-dev.yml` 和 `application-prod.yml` 中配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/learn_platform?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 测试数据

脚本已包含完整的测试数据：
- 2 个测试用户（admin、test）
- 3 篇知识文档
- 10 道各类题目
- 5 个学习资源
- 收藏、评论、学习记录等完整测试数据

---

## 📝 注意事项

1. **字符集**: 统一使用 `utf8mb4`，支持 emoji 等特殊字符
2. **逻辑删除**: 所有表都有 `deleted` 字段，实现软删除
3. **时间戳**: `create_time` 和 `update_time` 自动维护
4. **索引优化**: 关键字段已建立索引，提高查询性能
5. **外键约束**: 未使用物理外键，通过应用层保证数据一致性

---

## 🔄 版本历史

- **v1.0** (2026-04-02): 初始版本，包含 4 张基础表
- **v2.0** (2026-04-02): 新增 8 张业务表，完善学习功能和互动功能

---

## 📞 技术支持

如有问题，请联系开发团队或查看项目文档。
