-- 第 7 期迁移
ALTER TABLE `user` ADD COLUMN `vip_expire_time` DATETIME DEFAULT NULL COMMENT 'VIP 到期时间' AFTER `role`;

CREATE TABLE IF NOT EXISTS `payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `stripe_session_id` VARCHAR(128) NOT NULL,
    `amount` INT NOT NULL,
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
