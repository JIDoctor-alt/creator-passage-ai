CREATE DATABASE IF NOT EXISTS creator_passage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE creator_passage;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(64) NOT NULL,
    `password` VARCHAR(128) NOT NULL,
    `email` VARCHAR(128) DEFAULT NULL,
    `role` VARCHAR(32) NOT NULL DEFAULT 'user',
    `vip_expire_time` DATETIME DEFAULT NULL COMMENT 'VIP 到期时间',
    `avatar` VARCHAR(512) DEFAULT NULL,
    `is_delete` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `topic` VARCHAR(256) NOT NULL,
    `style` VARCHAR(64) DEFAULT 'professional',
    `title` VARCHAR(256) DEFAULT NULL,
    `title_candidates`   TEXT                   DEFAULT NULL COMMENT '标题候选 JSON',
    `user_description`   VARCHAR(512)           DEFAULT NULL COMMENT '用户补充描述',
    `outline`            TEXT                   DEFAULT NULL COMMENT '文章大纲',
    `content` LONGTEXT DEFAULT NULL,
    `final_content` LONGTEXT DEFAULT NULL,
    `phase` VARCHAR(64) NOT NULL DEFAULT 'title_generating',
    `image_requirements` TEXT DEFAULT NULL,
    `is_delete` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `article_id` BIGINT NOT NULL,
    `placeholder` VARCHAR(128) NOT NULL,
    `type` VARCHAR(32) NOT NULL,
    `source_url` VARCHAR(1024) DEFAULT NULL,
    `cos_url` VARCHAR(1024) DEFAULT NULL,
    `keywords` VARCHAR(256) DEFAULT NULL,
    `is_delete` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `stripe_session_id` VARCHAR(128) NOT NULL,
    `amount` INT NOT NULL COMMENT '金额（分）',
    `currency` VARCHAR(16) NOT NULL DEFAULT 'usd',
    `status` VARCHAR(32) NOT NULL DEFAULT 'pending',
    `plan_type` VARCHAR(32) NOT NULL DEFAULT 'vip_monthly',
    `is_delete` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_stripe_session_id` (`stripe_session_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `agent_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `article_id` BIGINT DEFAULT NULL COMMENT '关联文章 ID',
    `agent_name` VARCHAR(64) NOT NULL COMMENT 'Agent 名称',
    `input` TEXT DEFAULT NULL COMMENT '输入摘要',
    `output` TEXT DEFAULT NULL COMMENT '输出摘要',
    `duration_ms` BIGINT NOT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
    `status` VARCHAR(32) NOT NULL DEFAULT 'success' COMMENT 'success / failed',
    `error_message` VARCHAR(512) DEFAULT NULL COMMENT '失败原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_article_id` (`article_id`),
    KEY `idx_agent_name` (`agent_name`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
