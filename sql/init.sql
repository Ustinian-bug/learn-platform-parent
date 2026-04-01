-- ============================================================
-- 学习平台数据库完整初始化脚本
-- 执行前请确保 MySQL 已启动，密码为 Cmz123..
-- ============================================================

CREATE DATABASE IF NOT EXISTS learn_platform
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE learn_platform;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(50)  DEFAULT NULL COMMENT '用户名（管理员登录）',
  `password`    VARCHAR(100) DEFAULT NULL COMMENT '密码',
  `openid`      VARCHAR(100) DEFAULT NULL COMMENT '微信openid',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role`        INT          DEFAULT 2    COMMENT '角色: 1-管理员 2-普通用户 3-VIP',
  `status`      INT          DEFAULT 1    COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_openid`   (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 默认管理员（密码 admin123 的简单加密：直接存明文，PasswordUtil.simpleEncrypt 做 MD5）
-- 这里先插入明文，启动后可通过接口重置
INSERT IGNORE INTO `sys_user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', 'admin123', '超级管理员', 1, 1),
('test',  '123456',   '测试用户',   2, 1);

-- ============================================================
-- 2. 知识文档表
-- ============================================================
CREATE TABLE IF NOT EXISTS `knowledge` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`         VARCHAR(200) NOT NULL COMMENT '标题',
  `content`       LONGTEXT     DEFAULT NULL COMMENT '内容(Markdown)',
  `summary`       VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  `author_id`     BIGINT       DEFAULT NULL COMMENT '作者ID',
  `author_name`   VARCHAR(50)  DEFAULT NULL COMMENT '作者名称',
  `author_avatar` VARCHAR(500) DEFAULT NULL COMMENT '作者头像',
  `category`      VARCHAR(50)  DEFAULT NULL COMMENT '分类',
  `tags`          VARCHAR(255) DEFAULT NULL COMMENT '标签(逗号分隔)',
  `views`         INT          DEFAULT 0   COMMENT '浏览量',
  `likes`         INT          DEFAULT 0   COMMENT '点赞数',
  `status`        INT          DEFAULT 0   COMMENT '状态: 0-草稿 1-已发布 2-已下架',
  `cover_image`   VARCHAR(500) DEFAULT NULL COMMENT '封面图片',
  `create_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`       INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_category`  (`category`),
  KEY `idx_status`    (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识文档表';

INSERT IGNORE INTO `knowledge` (`id`, `title`, `content`, `summary`, `author_id`, `author_name`, `category`, `status`) VALUES
(1, 'Spring Boot 入门指南',
 '# Spring Boot 入门\n\n## 什么是 Spring Boot\n\nSpring Boot 是由 Pivotal 团队提供的全新框架，其设计目的是用来简化新 Spring 应用的初始搭建以及开发过程。\n\n## 快速开始\n\n```java\n@SpringBootApplication\npublic class Application {\n    public static void main(String[] args) {\n        SpringApplication.run(Application.class, args);\n    }\n}\n```\n\n## 核心特性\n\n- **自动配置**：根据依赖自动配置 Spring\n- **起步依赖**：简化 Maven/Gradle 配置\n- **内嵌服务器**：无需部署 WAR 文件\n- **Actuator**：生产就绪的监控功能',
 'Spring Boot 是由 Pivotal 团队提供的全新框架，用来简化新 Spring 应用的初始搭建以及开发过程。',
 1, 'admin', '后端开发', 1),

(2, 'Vue3 组合式 API 详解',
 '# Vue3 组合式 API\n\n## setup() 函数\n\n```javascript\nimport { ref, reactive, computed } from "vue"\n\nexport default {\n  setup() {\n    const count = ref(0)\n    const state = reactive({ name: "Vue3" })\n    const double = computed(() => count.value * 2)\n    return { count, state, double }\n  }\n}\n```\n\n## 响应式 API\n\n- `ref()` - 基本类型响应式\n- `reactive()` - 对象响应式\n- `computed()` - 计算属性\n- `watch()` - 侦听器',
 'Vue3 组合式 API 详解，包括 setup、ref、reactive、computed 等核心概念。',
 1, 'admin', '前端开发', 1),

(3, 'MySQL 索引优化实战',
 '# MySQL 索引优化\n\n## 索引类型\n\n- **B+Tree 索引**：最常用，适合范围查询\n- **Hash 索引**：等值查询快，不支持范围\n- **全文索引**：文本搜索\n\n## 优化原则\n\n1. 最左前缀原则\n2. 避免在索引列上使用函数\n3. 覆盖索引减少回表\n4. 合理使用联合索引\n\n```sql\n-- 查看执行计划\nEXPLAIN SELECT * FROM user WHERE username = "admin";\n```',
 'MySQL 索引优化实战，包括索引类型、优化原则和执行计划分析。',
 1, 'admin', '数据库', 1);

-- ============================================================
-- 3. 题目表
-- ============================================================
CREATE TABLE IF NOT EXISTS `question` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content`     TEXT     NOT NULL COMMENT '题目内容',
  `answer`      TEXT     DEFAULT NULL COMMENT '答案',
  `options`     TEXT     DEFAULT NULL COMMENT '选项(JSON)',
  `type`        INT      DEFAULT 1 COMMENT '类型: 1-单选 2-多选 3-判断 4-编程',
  `category`    VARCHAR(50)  DEFAULT NULL COMMENT '分类',
  `tags`        VARCHAR(255) DEFAULT NULL COMMENT '标签',
  `difficulty`  INT      DEFAULT 1 COMMENT '难度: 1-简单 2-中等 3-困难',
  `use_count`   INT      DEFAULT 0 COMMENT '使用次数',
  `explanation` TEXT     DEFAULT NULL COMMENT '解析',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     INT      DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_category`   (`category`),
  KEY `idx_difficulty` (`difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目表';

INSERT IGNORE INTO `question` (`id`, `content`, `answer`, `options`, `type`, `category`, `difficulty`, `explanation`) VALUES
(1, 'Spring Boot 的核心注解是？', 'A',
 '{"A":"@SpringBootApplication","B":"@Controller","C":"@Service","D":"@Repository"}',
 1, '后端开发', 1, '@SpringBootApplication 是一个组合注解，包含 @SpringBootConfiguration、@EnableAutoConfiguration 和 @ComponentScan。'),

(2, 'Vue3 中用于定义响应式数据的 API 是？', 'C',
 '{"A":"data()","B":"props","C":"ref()","D":"computed()"}',
 1, '前端开发', 1, 'ref() 用于创建基本类型的响应式数据，reactive() 用于对象类型。'),

(3, 'MySQL 中 InnoDB 和 MyISAM 的区别，以下说法正确的是？', 'AB',
 '{"A":"InnoDB 支持事务，MyISAM 不支持","B":"InnoDB 支持外键，MyISAM 不支持","C":"MyISAM 查询速度比 InnoDB 慢","D":"InnoDB 不支持全文索引"}',
 2, '数据库', 2, 'InnoDB 支持事务、外键、行级锁；MyISAM 不支持事务和外键，但查询速度较快，支持全文索引。'),

(4, 'HTTP 状态码 404 表示什么？', 'T', NULL,
 3, '计算机基础', 1, '404 Not Found 表示服务器找不到请求的资源。'),

(5, 'Redis 的数据类型有哪些？', 'String、List、Hash、Set、ZSet（有序集合）', NULL,
 4, '数据库', 2, 'Redis 支持 5 种基本数据类型：String、List、Hash、Set、ZSet，以及 Stream、Bitmap、HyperLogLog 等高级类型。'),

(6, '以下哪些是 JavaScript 的基本数据类型？', 'ABD',
 '{"A":"String","B":"Number","C":"Array","D":"Boolean","E":"Object"}',
 2, '前端开发', 1, 'JavaScript 基本类型：String、Number、Boolean、Null、Undefined、Symbol、BigInt。Array 和 Object 是引用类型。'),

(7, 'TCP 三次握手的过程是？', 'A',
 '{"A":"SYN → SYN+ACK → ACK","B":"ACK → SYN → SYN+ACK","C":"SYN → ACK → SYN+ACK","D":"SYN+ACK → SYN → ACK"}',
 1, '计算机基础', 2, '三次握手：客户端发 SYN，服务端回 SYN+ACK，客户端再发 ACK，连接建立。'),

(8, 'Java 中 HashMap 的默认初始容量是多少？', 'B',
 '{"A":"8","B":"16","C":"32","D":"64"}',
 1, '后端开发', 2, 'HashMap 默认初始容量为 16，负载因子为 0.75，扩容时容量翻倍。'),

(9, '什么是 SQL 注入？如何防止？', '通过在输入中插入恶意 SQL 代码来攻击数据库。防止方法：使用预编译语句（PreparedStatement）、参数化查询、ORM 框架、输入验证。', NULL,
 4, '数据库', 3, ''),

(10, 'Vue3 中 v-model 的原理是什么？', 'A',
 '{"A":"绑定 modelValue prop 和 update:modelValue 事件","B":"绑定 value prop 和 input 事件","C":"绑定 data 和 watch","D":"绑定 ref 和 emit"}',
 1, '前端开发', 2, 'Vue3 中 v-model 默认绑定 modelValue prop 和 update:modelValue 事件，可通过参数自定义。');

-- ============================================================
-- 4. 资源表
-- ============================================================
CREATE TABLE IF NOT EXISTS `resource` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`           VARCHAR(200) NOT NULL COMMENT '资源名称',
  `url`            VARCHAR(500) NOT NULL COMMENT '资源URL',
  `type`           VARCHAR(20)  DEFAULT NULL COMMENT '类型: video/document/image/other',
  `size`           BIGINT       DEFAULT 0   COMMENT '文件大小(字节)',
  `uploader_id`    BIGINT       DEFAULT NULL COMMENT '上传者ID',
  `uploader_name`  VARCHAR(50)  DEFAULT NULL COMMENT '上传者名称',
  `download_count` INT          DEFAULT 0   COMMENT '下载次数',
  `category`       VARCHAR(50)  DEFAULT NULL COMMENT '分类',
  `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`        INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_type`     (`type`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源表';

INSERT IGNORE INTO `resource` (`id`, `name`, `url`, `type`, `size`, `uploader_id`, `uploader_name`, `download_count`, `category`) VALUES
(1, 'Spring Boot 入门视频教程', 'https://example.com/video/springboot.mp4', 'video', 524288000, 1, 'admin', 156, '后端开发'),
(2, 'Vue3 官方文档 PDF', 'https://example.com/doc/vue3.pdf', 'document', 5242880, 1, 'admin', 89, '前端开发'),
(3, 'MySQL 优化实战手册', 'https://example.com/doc/mysql.pdf', 'document', 3145728, 1, 'admin', 67, '数据库'),
(4, 'Docker 快速入门', 'https://example.com/video/docker.mp4', 'video', 314572800, 1, 'admin', 45, 'DevOps'),
(5, 'Java 面试题汇总', 'https://example.com/doc/java-interview.pdf', 'document', 2097152, 1, 'admin', 234, '后端开发');
