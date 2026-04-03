-- ============================================================
-- 资源表字段扩展（如已存在可忽略）
-- ============================================================

-- 添加原始文件名字段
ALTER TABLE `resource` ADD COLUMN IF NOT EXISTS `original_name` VARCHAR(255) DEFAULT NULL COMMENT '原始文件名' AFTER `url`;

-- 添加文件扩展名字段
ALTER TABLE `resource` ADD COLUMN IF NOT EXISTS `extension` VARCHAR(20) DEFAULT NULL COMMENT '文件扩展名' AFTER `size`;

-- 添加描述字段
ALTER TABLE `resource` ADD COLUMN IF NOT EXISTS `description` TEXT DEFAULT NULL COMMENT '描述' AFTER `category`;

-- 添加缩略图字段
ALTER TABLE `resource` ADD COLUMN IF NOT EXISTS `thumbnail` VARCHAR(500) DEFAULT NULL COMMENT '缩略图URL' AFTER `description`;

-- 添加扩展名索引
ALTER TABLE `resource` ADD INDEX IF NOT EXISTS `idx_extension` (`extension`);
