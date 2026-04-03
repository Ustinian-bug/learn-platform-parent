# 数据库表结构快速参考

## 📋 表概览

| 序号 | 表名 | 中文名 | 记录数 | 说明 |
|------|------|--------|--------|------|
| 1 | `sys_user` | 用户表 | 2 | 管理员 + 测试用户 |
| 2 | `knowledge` | 知识文档表 | 3 | Spring Boot/Vue3/MySQL 教程 |
| 3 | `question` | 题目表 | 10 | 单选/多选/判断/编程题 |
| 4 | `resource` | 资源表 | 5 | 视频/文档资源 |
| 5 | `favorite` | 收藏表 | 3 | 用户收藏记录 |
| 6 | `comment` | 评论表 | 3 | 用户评论 |
| 7 | `learning_record` | 学习记录表 | 4 | 学习行为记录 |
| 8 | `answer_record` | 答题记录表 | 5 | 答题历史 |
| 9 | `wrong_book` | 错题本表 | 2 | 错题收集 |
| 10 | `message` | 消息通知表 | 3 | 系统消息 |
| 11 | `user_points` | 用户积分表 | 1 | 积分账户 |
| 12 | `points_log` | 积分流水表 | 5 | 积分明细 |

---

## 🔍 常用查询 SQL

### 用户相关

```sql
-- 获取所有用户
SELECT * FROM sys_user WHERE deleted = 0;

-- 获取 VIP 用户
SELECT * FROM sys_user WHERE role = 3 AND deleted = 0;

-- 获取用户的积分
SELECT u.nickname, p.total_points, p.available_points, p.level
FROM sys_user u
LEFT JOIN user_points p ON u.id = p.user_id
WHERE u.deleted = 0;
```

### 知识文档相关

```sql
-- 获取已发布的文档列表
SELECT id, title, author_name, category, views, likes, status
FROM knowledge
WHERE status = 1 AND deleted = 0
ORDER BY create_time DESC;

-- 统计各分类的文档数量
SELECT category, COUNT(*) as count
FROM knowledge
WHERE deleted = 0
GROUP BY category;

-- 获取热门文档（浏览前 10）
SELECT id, title, views, likes
FROM knowledge
WHERE status = 1 AND deleted = 0
ORDER BY views DESC, likes DESC
LIMIT 10;
```

### 题目相关

```sql
-- 按难度和分类获取题目
SELECT id, content, type, difficulty, category, use_count
FROM question
WHERE deleted = 0
ORDER BY category, difficulty;

-- 获取某分类的随机题目（用于练习）
SELECT id, content, options, type
FROM question
WHERE category = '后端开发' AND deleted = 0
ORDER BY RAND()
LIMIT 10;

-- 统计各题型数量
SELECT type, COUNT(*) as count
FROM question
WHERE deleted = 0
GROUP BY type;
```

### 收藏相关

```sql
-- 获取用户的收藏列表
SELECT f.target_type, f.target_id, k.title, k.category
FROM favorite f
LEFT JOIN knowledge k ON f.target_id = k.id AND f.target_type = 1
WHERE f.user_id = 2 AND f.deleted = 0;

-- 检查是否已收藏
SELECT COUNT(*) FROM favorite
WHERE user_id = 2 AND target_type = 1 AND target_id = 1 AND deleted = 0;
```

### 评论相关

```sql
-- 获取文档的一级评论
SELECT c.id, c.user_name, c.content, c.likes, c.create_time
FROM comment c
WHERE c.target_type = 1 AND c.target_id = 1 AND c.parent_id = 0 AND c.status = 1 AND c.deleted = 0
ORDER BY c.create_time DESC;

-- 获取评论的回复
SELECT c.id, c.user_name, c.content, c.create_time
FROM comment c
WHERE c.parent_id = 1 AND c.deleted = 0
ORDER BY c.create_time ASC;

-- 统计文档的评论数
SELECT target_id, COUNT(*) as comment_count
FROM comment
WHERE target_type = 1 AND target_id = 1 AND deleted = 0
GROUP BY target_id;
```

### 学习记录相关

```sql
-- 获取用户的学习记录
SELECT lr.target_type, lr.target_id, lr.action_type, lr.duration, lr.progress, lr.create_time
FROM learning_record lr
WHERE lr.user_id = 2 AND lr.deleted = 0
ORDER BY lr.create_time DESC;

-- 统计用户学习时长（按天）
SELECT DATE(create_time) as date, SUM(duration) as total_duration
FROM learning_record
WHERE user_id = 2 AND deleted = 0
GROUP BY DATE(create_time);

-- 获取用户的学习进度
SELECT target_type, target_id, MAX(progress) as max_progress
FROM learning_record
WHERE user_id = 2 AND deleted = 0
GROUP BY target_type, target_id;
```

### 答题记录相关

```sql
-- 获取用户的答题历史
SELECT ar.question_id, q.content, ar.user_answer, ar.correct_answer, ar.is_correct, ar.time_cost
FROM answer_record ar
LEFT JOIN question q ON ar.question_id = q.id
WHERE ar.user_id = 2 AND ar.deleted = 0
ORDER BY ar.create_time DESC;

-- 统计答题正确率
SELECT 
    COUNT(*) as total_count,
    SUM(CASE WHEN is_correct = 1 THEN 1 ELSE 0 END) as correct_count,
    ROUND(SUM(CASE WHEN is_correct = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as correct_rate
FROM answer_record
WHERE user_id = 2 AND deleted = 0;

-- 按分类统计答题情况
SELECT category, 
    COUNT(*) as count,
    SUM(CASE WHEN is_correct = 1 THEN 1 ELSE 0 END) as correct
FROM answer_record
WHERE user_id = 2 AND deleted = 0
GROUP BY category;
```

### 错题本相关

```sql
-- 获取用户的错题
SELECT wb.question_id, q.content, wb.wrong_count, wb.mastered, wb.note
FROM wrong_book wb
LEFT JOIN question q ON wb.question_id = q.id
WHERE wb.user_id = 2 AND wb.deleted = 0
ORDER BY wb.last_wrong_time DESC;

-- 获取未掌握的错题
SELECT question_id, wrong_count
FROM wrong_book
WHERE user_id = 2 AND mastered = 0 AND deleted = 0
ORDER BY wrong_count DESC;
```

### 消息通知相关

```sql
-- 获取用户的未读消息
SELECT id, title, msg_type, priority, create_time
FROM message
WHERE user_id = 2 AND is_read = 0 AND deleted = 0
ORDER BY priority DESC, create_time DESC;

-- 标记消息为已读
UPDATE message SET is_read = 1, read_time = NOW()
WHERE id = 1 AND user_id = 2;

-- 统计未读消息数
SELECT 
    SUM(CASE WHEN msg_type = 1 THEN 1 ELSE 0 END) as system_count,
    SUM(CASE WHEN msg_type = 2 THEN 1 ELSE 0 END) as interaction_count,
    SUM(CASE WHEN msg_type = 3 THEN 1 ELSE 0 END) as reminder_count
FROM message
WHERE user_id = 2 AND is_read = 0 AND deleted = 0;
```

### 积分相关

```sql
-- 获取用户积分
SELECT total_points, used_points, available_points, level
FROM user_points
WHERE user_id = 2 AND deleted = 0;

-- 获取积分流水
SELECT change_type, reason, points, balance, create_time
FROM points_log
WHERE user_id = 2 AND deleted = 0
ORDER BY create_time DESC;

-- 统计每月获得积分
SELECT DATE_FORMAT(create_time, '%Y-%m') as month, SUM(points) as total_points
FROM points_log
WHERE user_id = 2 AND change_type = 1 AND deleted = 0
GROUP BY DATE_FORMAT(create_time, '%Y-%m');
```

---

## 📊 数据统计 SQL

### 平台统计数据

```sql
-- 总用户数
SELECT COUNT(*) FROM sys_user WHERE deleted = 0;

-- 总文档数
SELECT COUNT(*) FROM knowledge WHERE deleted = 0;

-- 总题目数
SELECT COUNT(*) FROM question WHERE deleted = 0;

-- 总资源数
SELECT COUNT(*) FROM resource WHERE deleted = 0;

-- 今日新增用户
SELECT COUNT(*) FROM sys_user 
WHERE DATE(create_time) = CURDATE() AND deleted = 0;

-- 活跃用户数（最近 7 天有学习记录）
SELECT COUNT(DISTINCT user_id) FROM learning_record
WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) AND deleted = 0;
```

### 用户学习统计

```sql
-- 用户总学习时长（小时）
SELECT ROUND(SUM(duration) / 3600, 2) as total_hours
FROM learning_record
WHERE user_id = 2 AND deleted = 0;

-- 用户答题总数和正确率
SELECT 
    COUNT(*) as total_questions,
    ROUND(SUM(CASE WHEN is_correct = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as correct_rate
FROM answer_record
WHERE user_id = 2 AND deleted = 0;

-- 用户收藏总数
SELECT COUNT(*) FROM favorite
WHERE user_id = 2 AND deleted = 0;
```

---

## 🔧 数据维护 SQL

### 逻辑删除恢复

```sql
-- 恢复误删的用户
UPDATE sys_user SET deleted = 0 WHERE id = 1;

-- 恢复误删的文档
UPDATE knowledge SET deleted = 0 WHERE id = 1;
```

### 数据清理

```sql
-- 清理 30 天前的临时数据（示例）
DELETE FROM learning_record 
WHERE create_time < DATE_SUB(NOW(), INTERVAL 30 DAY) AND deleted = 0;

-- 清理无效收藏（目标不存在的收藏）
DELETE f FROM favorite f
LEFT JOIN knowledge k ON f.target_id = k.id AND f.target_type = 1
WHERE k.id IS NULL AND f.deleted = 0;
```

### 批量更新

```sql
-- 批量修改文档状态
UPDATE knowledge 
SET status = 2 
WHERE category = '过时分类' AND deleted = 0;

-- 批量重置密码
UPDATE sys_user 
SET password = MD5('newpassword123') 
WHERE role = 2 AND deleted = 0;
```

---

## ⚡ 性能优化建议

### 索引使用

```sql
-- 查看索引使用情况
SHOW INDEX FROM knowledge;
SHOW INDEX FROM question;

-- 添加索引（如需要）
CREATE INDEX idx_views ON knowledge(views DESC);
CREATE INDEX idx_difficulty_category ON question(difficulty, category);
```

### 查询优化

```sql
-- 使用 EXPLAIN 分析查询
EXPLAIN SELECT * FROM knowledge WHERE category = '后端开发' AND status = 1;

-- 避免全表扫描，使用覆盖索引
SELECT id, title, category FROM knowledge WHERE category = '后端开发';
```

---

## 📝 注意事项

1. **所有查询都要加上 `deleted = 0` 条件**，因为系统使用逻辑删除
2. **时间字段使用 DATETIME**，时区设置为 `Asia/Shanghai`
3. **字符集统一使用 utf8mb4**，支持 emoji 等特殊字符
4. **外键关系在应用层维护**，数据库层面不使用物理外键
5. **定期清理过期数据**，保持数据库性能

---

## 🔗 相关文档

- [完整数据库设计文档](README_DATABASE.md)
- [初始化脚本](init.sql)
