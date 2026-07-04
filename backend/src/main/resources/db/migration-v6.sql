-- 第 6 期：已有数据库执行（若列已存在请忽略错误）
ALTER TABLE `article` ADD COLUMN `user_description` VARCHAR(512) DEFAULT NULL COMMENT '用户补充描述' AFTER `title_candidates`;
