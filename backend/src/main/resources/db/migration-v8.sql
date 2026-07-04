USE creator_passage;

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
