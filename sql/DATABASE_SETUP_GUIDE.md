# 数据库初始化快速指南

## 🚀 快速开始（3 分钟完成）

### 步骤 1: 确认 MySQL 已安装并运行

```bash
# Windows - 检查 MySQL 服务
net start | findstr MySQL

# 或者在任务管理器中查看 MySQL 服务是否运行
```

如果未运行，请先启动 MySQL：
```bash
# Windows
net start MySQL80

# 或者使用 MySQL Workbench 启动
```

---

### 步骤 2: 执行初始化脚本

#### 方式 A: 使用命令行（推荐）

```bash
# 进入项目目录
cd D:\project\learn-platform\learn-platform-parent

# 执行初始化脚本（会提示输入密码）
mysql -u root -p < sql/init.sql

# 如果密码是 root（默认），直接回车即可
```

#### 方式 B: 使用 MySQL Workbench

1. 打开 MySQL Workbench
2. 连接到本地 MySQL（localhost:3306）
3. 点击 `File` → `Open SQL Script`
4. 选择 `sql/init.sql` 文件
5. 点击闪电图标 ⚡ 执行全部脚本

#### 方式 C: 使用 Navicat

1. 打开 Navicat，连接到 MySQL
2. 右键点击连接 → `Execute SQL File`
3. 选择 `sql/init.sql` 文件
4. 点击 `Start` 执行

---

### 步骤 3: 验证结果

```sql
-- 登录 MySQL
mysql -u root -p

-- 查看数据库
SHOW DATABASES;
-- 应该看到 learn_platform

-- 使用数据库
USE learn_platform;

-- 查看所有表
SHOW TABLES;
-- 应该看到 12 张表

-- 查看测试数据
SELECT 
    (SELECT COUNT(*) FROM sys_user WHERE deleted = 0) as '用户数',
    (SELECT COUNT(*) FROM knowledge WHERE deleted = 0) as '文档数',
    (SELECT COUNT(*) FROM question WHERE deleted = 0) as '题目数',
    (SELECT COUNT(*) FROM resource WHERE deleted = 0) as '资源数';
```

**预期结果：**
```
+--------+--------+--------+--------+
| 用户数 | 文档数 | 题目数 | 资源数 |
+--------+--------+--------+--------+
|   2    |   3    |   10   |   5    |
+--------+--------+--------+--------+
```

---

## ✅ 完成标志

当你看到以下输出时，说明数据库初始化成功：

```
Database changed
Tables_in_learn_platform (learn_platform)
+------------------------------------------+
| answer_record                            |
| comment                                  |
| favorite                                 |
| knowledge                                |
| learning_record                          |
| message                                  |
| points_log                               |
| question                                 |
| resource                                 |
| sys_user                                 |
| user_points                              |
| wrong_book                               |
+------------------------------------------+
12 rows in set
```

---

## 🔧 常见问题解决

### 问题 1: 无法连接 MySQL

**错误信息**: `Can't connect to MySQL server on 'localhost'`

**解决方案**:
```bash
# 1. 检查 MySQL 服务是否启动
net start | findstr MySQL

# 2. 如果未启动，启动服务
net start MySQL80

# 3. 检查端口是否正确（默认 3306）
netstat -an | findstr 3306
```

---

### 问题 2: 权限不足

**错误信息**: `Access denied for user 'root'@'localhost'`

**解决方案**:
```bash
# 方案 1: 使用正确的密码
mysql -u root -p
# 输入正确的 root 密码

# 方案 2: 重置密码（如果忘记密码）
# 停止 MySQL 服务
net stop MySQL80

# 以跳过权限表模式启动
mysqld --skip-grant-tables

# 另开一个命令行窗口
mysql -u root
> UPDATE mysql.user SET authentication_string=PASSWORD('新密码') WHERE User='root';
> FLUSH PRIVILEGES;
> EXIT;

# 重启 MySQL 服务
net stop MySQL80
net start MySQL80
```

---

### 问题 3: 数据库已存在

**错误信息**: `Can't create database 'learn_platform'; database exists`

**解决方案**:

**选项 A - 保留数据，跳过创建**:
```sql
-- 编辑 init.sql，注释掉第 6-10 行
-- CREATE DATABASE IF NOT EXISTS learn_platform
--   DEFAULT CHARACTER SET utf8mb4
--   COLLATE utf8mb4_unicode_ci;
-- USE learn_platform;

-- 然后重新执行脚本
```

**选项 B - 完全重建**:
```sql
-- 删除已有数据库（谨慎操作！会删除所有数据）
DROP DATABASE IF EXISTS learn_platform;

-- 重新执行初始化脚本
mysql -u root -p < sql/init.sql
```

---

### 问题 4: 字符集问题

**错误信息**: `Incorrect string value`

**解决方案**:
```sql
-- 检查数据库字符集
SHOW CREATE DATABASE learn_platform;

-- 应该是 utf8mb4，如果不是，删除后重新创建
DROP DATABASE learn_platform;

CREATE DATABASE learn_platform
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

---

### 问题 5: SQL 语法错误

**错误信息**: `You have an error in your SQL syntax`

**解决方案**:
1. 检查 MySQL 版本（需要 8.0+）
```sql
SELECT VERSION();
```

2. 如果是 MySQL 5.7，需要升级或修改部分语法
3. 确保使用的是最新版本的 init.sql 文件

---

## 📊 初始化后的数据结构

### 12 张数据表

| 序号 | 表名 | 中文名 | 记录数 |
|------|------|--------|--------|
| 1 | sys_user | 用户表 | 2 |
| 2 | knowledge | 知识文档表 | 3 |
| 3 | question | 题目表 | 10 |
| 4 | resource | 资源表 | 5 |
| 5 | favorite | 收藏表 | 3 |
| 6 | comment | 评论表 | 3 |
| 7 | learning_record | 学习记录表 | 4 |
| 8 | answer_record | 答题记录表 | 5 |
| 9 | wrong_book | 错题本表 | 2 |
| 10 | message | 消息通知表 | 3 |
| 11 | user_points | 用户积分表 | 1 |
| 12 | points_log | 积分流水表 | 5 |

---

## 🎯 测试用户账号

### 管理员账号
- **用户名**: admin
- **密码**: admin123
- **角色**: 超级管理员（role=1）
- **用途**: 管理后台登录

### 普通用户账号
- **用户名**: test
- **密码**: 123456
- **角色**: 普通用户（role=2）
- **用途**: 小程序/APP 端测试

---

## 🔍 快速验证查询

```sql
-- 1. 查看所有表
SHOW TABLES;

-- 2. 查看用户表数据
SELECT id, username, nickname, role, status 
FROM sys_user 
WHERE deleted = 0;

-- 3. 查看知识文档
SELECT id, title, author_name, category, status 
FROM knowledge 
WHERE deleted = 0;

-- 4. 查看题目（前 5 道）
SELECT id, LEFT(content, 50) as content_preview, type, difficulty 
FROM question 
WHERE deleted = 0 
LIMIT 5;

-- 5. 查看用户的收藏
SELECT f.id, u.nickname, k.title as favorited_item
FROM favorite f
JOIN sys_user u ON f.user_id = u.id
LEFT JOIN knowledge k ON f.target_id = k.id AND f.target_type = 1
WHERE f.deleted = 0;

-- 6. 查看用户的答题记录
SELECT ar.id, q.content as question, ar.user_answer, ar.is_correct
FROM answer_record ar
JOIN question q ON ar.question_id = q.id
WHERE ar.deleted = 0
LIMIT 5;
```

---

## 📝 下一步

数据库初始化完成后，你可以：

1. **启动后端服务**
   ```bash
   # 在项目根目录执行
   .\startup.bat dev
   ```

2. **查看 API 文档**
   - 访问 http://localhost:8800/doc.html

3. **测试接口**
   - 使用 Postman 或 Apifox 测试各个微服务接口

4. **查看完整文档**
   - [数据库设计文档](README_DATABASE.md)
   - [快速参考](QUICK_REFERENCE.md)
   - [更新日志](DATABASE_CHANGELOG.md)

---

## 💡 提示

- ✅ 所有表都支持逻辑删除（deleted 字段）
- ✅ 时间戳自动维护（create_time、update_time）
- ✅ 使用 utf8mb4 字符集，支持 emoji
- ✅ 已建立合理索引，优化查询性能
- ✅ 包含完整测试数据，可直接用于开发测试

---

## 📞 需要帮助？

如果遇到问题：
1. 查看 [故障排除指南](../TROUBLESHOOTING.md)
2. 查看 [数据库设计文档](README_DATABASE.md)
3. 联系开发团队

---

**最后更新**: 2026-04-02  
**适用版本**: v2.0
