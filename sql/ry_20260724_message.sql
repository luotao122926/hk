/*
 * 消息平台表结构。
 */
CREATE TABLE IF NOT EXISTS `sys_message_template` (
    `template_id` bigint NOT NULL AUTO_INCREMENT COMMENT '模板主键',
    `template_code` varchar(100) NOT NULL COMMENT '模板编码',
    `channel` varchar(20) NOT NULL COMMENT '消息通道',
    `title` varchar(255) DEFAULT NULL COMMENT '模板标题',
    `content` text NOT NULL COMMENT '模板正文',
    `version` int NOT NULL DEFAULT 1 COMMENT '模板版本',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态，0启用，1停用',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`template_id`),
    UNIQUE KEY `uk_message_template` (`template_code`, `channel`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息模板表';

CREATE TABLE IF NOT EXISTS `sys_message_outbox` (
    `outbox_id` bigint NOT NULL AUTO_INCREMENT COMMENT '发件箱主键',
    `message_id` varchar(64) NOT NULL COMMENT '消息唯一标识',
    `business_type` varchar(100) NOT NULL COMMENT '业务类型',
    `topic` varchar(255) DEFAULT NULL COMMENT '消息主题',
    `channel` varchar(20) NOT NULL COMMENT '消息通道',
    `payload_json` json DEFAULT NULL COMMENT 'JSON消息内容',
    `content` text COMMENT '消息正文',
    `title` varchar(255) DEFAULT NULL COMMENT '消息标题',
    `receivers_json` text COMMENT '接收人JSON',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '状态，0待发送，1成功，2失败',
    `retry_count` int NOT NULL DEFAULT 0 COMMENT '已重试次数',
    `max_retries` int NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    `allow_retry` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否允许发送失败后自动重试，0否，1是',
    `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间',
    `error_message` varchar(2000) DEFAULT NULL COMMENT '错误信息',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`outbox_id`),
    UNIQUE KEY `uk_message_outbox_message` (`message_id`, `channel`),
    KEY `idx_message_outbox_status_time` (`status`, `next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息发件箱表';

CREATE TABLE IF NOT EXISTS `sys_message_consume` (
    `consume_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消费记录主键',
    `message_id` varchar(64) NOT NULL COMMENT '消息唯一标识',
    `consumer_code` varchar(100) NOT NULL COMMENT '消费者标识',
    `status` char(1) NOT NULL COMMENT '状态，0处理中，1成功，2失败',
    `error_message` varchar(2000) DEFAULT NULL COMMENT '错误信息',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`consume_id`),
    UNIQUE KEY `uk_message_consume` (`message_id`, `consumer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息消费记录表';
