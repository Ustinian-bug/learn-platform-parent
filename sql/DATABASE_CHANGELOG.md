# 数据库脚本更新日志

## 2026-04-02 - 重大更新

### 📦 新增数据表（8 张）

#### 5. favorite - 收藏表
- **用途**: 用户收藏知识文档、题目、资源
- **特点**: 
  - 支持多种目标类型（1-知识文档 2-题目 3-资源）
  - 唯一索引防止重复收藏
  - 逻辑删除支持
- **测试数据**: 3 条收藏记录

#### 6. comment - 评论表
- **用途**: 用户对知识文档等内容进行评论
- **特点**:
  - 支持多级评论（通过 parent_id）
  - 支持评论审核（status 字段）
  - 自动统计回复数和点赞数
- **测试数据**: 3 条评论

#### 7. learning_record - 学习记录表
- **用途**: 记录用户的学习行为和进度
- **特点**:
  - 多种操作类型（阅读、学习、下载、练习）
  - 记录学习时长和进度
  - 支持学习数据分析
- **测试数据**: 4 条学习记录

#### 8. answer_record - 答题记录表
- **用途**: 记录用户的答题历史
- **特点**:
  - 完整记录答题信息（题目、答案、耗时、得分）
  - 自动判断正误
  - 支持答题数据分析
- **测试数据**: 5 条答题记录

#### 9. wrong_book - 错题本表
- **用途**: 用户错题收集和管理
- **特点**:
  - 自动记录错题
  - 统计错误次数
  - 标记掌握状态
  - 支持个人笔记
- **测试数据**: 2 条错题记录

#### 10. message - 消息通知表
- **用途**: 系统消息和用户通知
- **特点**:
  - 多种消息类型（系统通知、互动消息、学习提醒）
  - 优先级区分（普通、重要、紧急）
  - 已读/未读状态管理
- **测试数据**: 3 条消息

#### 11. user_points - 用户积分表
- **用途**: 用户积分账户管理
- **特点**:
  - 总积分、已用积分、可用积分分离
  - 用户等级管理
  - 与用户表一对一关系
- **测试数据**: 自动为所有普通用户初始化 100 积分

#### 12. points_log - 积分流水表
- **用途**: 积分变动明细记录
- **特点**:
  - 详细记录每次积分变动
  - 区分获得和消费
  - 记录变动原因和关联业务
- **测试数据**: 5 条积分流水

---

### 🎯 新增功能支持

#### 学习功能
- ✅ 学习进度追踪
- ✅ 答题历史记录
- ✅ 错题自动收集
- ✅ 学习时长统计

#### 互动功能
- ✅ 内容收藏
- ✅ 评论和回复
- ✅ 评论点赞
- ✅ 消息通知

#### 用户体系
- ✅ 积分账户
- ✅ 积分流水
- ✅ 等级管理
- ✅ 签到奖励

---

### 📊 测试数据完善

#### 原有测试数据
- 2 个测试用户（admin、test）
- 3 篇知识文档
- 10 道各类题目
- 5 个学习资源

#### 新增测试数据
- 3 条收藏记录
- 3 条评论
- 4 条学习记录
- 5 条答题记录
- 2 条错题记录
- 3 条消息通知
- 5 条积分流水

---

### 🔧 技术改进

#### 数据库设计
- ✅ 统一使用 utf8mb4 字符集
- ✅ 所有表支持逻辑删除（deleted 字段）
- ✅ 自动时间戳（create_time、update_time）
- ✅ 合理的索引设计
- ✅ 注释完整清晰

#### 查询优化
- ✅ 关键字段建立索引
- ✅ 避免全表扫描
- ✅ 支持覆盖索引查询

---

### 📝 使用说明

#### 执行脚本
```bash
# 方式 1: 命令行执行
mysql -u root -p < sql/init.sql

# 方式 2: MySQL Workbench
# 打开 init.sql 文件，执行全部语句

# 方式 3: Navicat
# 运行 SQL 文件功能，选择 init.sql
```

#### 验证结果
```sql
-- 检查表数量
SHOW TABLES;
-- 应该看到 12 张表

-- 检查测试数据
SELECT 
    (SELECT COUNT(*) FROM sys_user WHERE deleted = 0) as users,
    (SELECT COUNT(*) FROM knowledge WHERE deleted = 0) as knowledge,
    (SELECT COUNT(*) FROM question WHERE deleted = 0) as questions,
    (SELECT COUNT(*) FROM resource WHERE deleted = 0) as resources,
    (SELECT COUNT(*) FROM favorite WHERE deleted = 0) as favorites,
    (SELECT COUNT(*) FROM comment WHERE deleted = 0) as comments,
    (SELECT COUNT(*) FROM learning_record WHERE deleted = 0) as records,
    (SELECT COUNT(*) FROM answer_record WHERE deleted = 0) as answers,
    (SELECT COUNT(*) FROM wrong_book WHERE deleted = 0) as wrong_books,
    (SELECT COUNT(*) FROM message WHERE deleted = 0 AND user_id = 2) as messages,
    (SELECT COUNT(*) FROM user_points WHERE deleted = 0) as points_accounts,
    (SELECT COUNT(*) FROM points_log WHERE deleted = 0) as points_logs;
```

---

### 🔍 常见问题

#### Q1: 为什么要用逻辑删除？
**A**: 微服务架构下，数据一致性很重要。逻辑删除可以：
- 保留历史数据
- 支持数据恢复
- 便于数据统计
- 避免外键约束问题

#### Q2: 积分如何获取？
**A**: 系统提供多种积分获取方式：
- 每日签到：+10 分
- 完成学习任务：+20 分
- 答题奖励：+15 分
- 发布笔记：+25 分
- 初始奖励：+30 分

#### Q3: 错题本如何使用？
**A**: 当用户答题错误时：
1. 自动记录到 `answer_record`
2. 检查 `wrong_book` 是否已存在
3. 不存在则插入，存在则增加错误次数
4. 更新最后错误时间

#### Q4: 消息通知如何触发？
**A**: 系统会在以下情况发送消息：
- 新用户注册：发送欢迎消息
- 系统维护：提前发送通知
- 学习计划：定期提醒
- 互动消息：有人评论/点赞时

---

### 📈 后续规划

#### v2.1 计划
- [ ] 添加课程表（course）
- [ ] 添加章节表（chapter）
- [ ] 添加视频观看进度表（video_progress）
- [ ] 添加学习计划表（study_plan）
- [ ] 添加用户等级表（user_level）

#### v2.2 计划
- [ ] 添加考试表（exam）
- [ ] 添加考试记录表（exam_record）
- [ ] 添加证书表（certificate）
- [ ] 添加讨论区表（forum）
- [ ] 添加问答表（qa）

---

### 🎓 最佳实践

#### 数据查询
```sql
-- 始终加上 deleted = 0 条件
SELECT * FROM knowledge WHERE deleted = 0;

-- 使用参数化查询防止 SQL 注入
SELECT * FROM sys_user WHERE id = ? AND deleted = 0;

-- 使用索引字段提高查询性能
SELECT * FROM knowledge WHERE category = '后端开发' AND status = 1;
```

#### 数据插入
```sql
-- 使用 INSERT IGNORE 避免重复插入
INSERT IGNORE INTO user_points (user_id, available_points) VALUES (1, 100);

-- 批量插入提高效率
INSERT INTO knowledge (title, content) VALUES 
('标题 1', '内容 1'),
('标题 2', '内容 2');
```

#### 数据更新
```sql
-- 使用时间戳自动更新
UPDATE knowledge SET title = '新标题' WHERE id = 1;
-- update_time 会自动更新为当前时间

-- 逻辑删除而不是物理删除
UPDATE knowledge SET deleted = 1 WHERE id = 1;
```

---

### 📞 技术支持

如有问题，请：
1. 查看 [数据库设计文档](README_DATABASE.md)
2. 查看 [快速参考](QUICK_REFERENCE.md)
3. 联系开发团队

---

### 📋 变更总结

| 项目 | 变更前 | 变更后 | 增量 |
|------|--------|--------|------|
| 数据表数量 | 4 | 12 | +8 |
| 测试数据量 | ~20 条 | ~50 条 | +30 |
| 支持的 SQL 行数 | 169 | 398 | +229 |
| 文档页数 | 0 | 3 | +3 |

---

**更新时间**: 2026-04-02  
**版本**: v2.0  
**维护者**: 学习平台开发团队
