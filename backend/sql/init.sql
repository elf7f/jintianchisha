SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `jintianchisha`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

ALTER DATABASE `jintianchisha`
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

USE `jintianchisha`;

DROP TABLE IF EXISTS `diet_preference`;

CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE `diet_recommend_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `meal_type` VARCHAR(20) NOT NULL COMMENT '用餐类型',
  `people_count` INT NOT NULL COMMENT '用餐人数',
  `budget_amount` DECIMAL(10,2) NOT NULL COMMENT '预算金额',
  `taste_preference` VARCHAR(255) DEFAULT NULL COMMENT '本次口味偏好',
  `taboo_info` VARCHAR(255) DEFAULT NULL COMMENT '本次忌口信息',
  `ingredient_info` VARCHAR(255) DEFAULT NULL COMMENT '当前食材',
  `dining_mode` VARCHAR(20) DEFAULT NULL COMMENT '用餐方式',
  `health_goal` VARCHAR(100) DEFAULT NULL COMMENT '饮食目标',
  `prompt_content` TEXT COMMENT '实际发送给模型的 Prompt',
  `ai_result` TEXT COMMENT 'AI 推荐结果',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_diet_record_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 推荐记录表';

CREATE TABLE `diet_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `record_id` BIGINT NOT NULL COMMENT '推荐记录ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_diet_favorite_user_record` (`user_id`, `record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

CREATE TABLE `prompt_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `template_type` VARCHAR(50) NOT NULL COMMENT '模板类型',
  `template_content` TEXT NOT NULL COMMENT '模板内容',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Prompt 模板表';

INSERT INTO `prompt_template` (`template_name`, `template_type`, `template_content`, `status`) VALUES
('通用推荐模板', 'GENERAL', '优先给出日常、好执行、预算可控的建议。', 1),
('多人聚餐模板', 'GROUP', '兼顾多人接受度，尽量做到荤素搭配和预算均衡。', 1),
('减脂轻食模板', 'SLIM', '优先考虑高蛋白、低油盐、饱腹感和可持续执行。', 1),
('家常做饭模板', 'HOME', '优先利用现有食材，步骤尽量控制在 20 分钟内。', 1);
