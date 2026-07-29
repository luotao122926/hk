/*
 * 消息发件箱增加物理投递和统一消费状态字段。
 */
ALTER TABLE `sys_message_outbox`
    ADD COLUMN `delivery_id` varchar(64) DEFAULT NULL COMMENT '物理投递唯一标识' AFTER `outbox_id`,
    ADD COLUMN `send_type` varchar(100) DEFAULT NULL COMMENT '次级发送类型' AFTER `channel`,
    ADD COLUMN `consume_required` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否需要业务消费，0否，1是'
        AFTER `send_type`,
    ADD COLUMN `consume_status` varchar(20) NOT NULL DEFAULT 'NOT_REQUIRED' COMMENT '消费状态'
        AFTER `consume_required`,
    ADD COLUMN `consume_error_message` varchar(2000) DEFAULT NULL COMMENT '消费失败原因'
        AFTER `consume_status`,
    ADD COLUMN `consumed_time` datetime DEFAULT NULL COMMENT '消费完成时间'
        AFTER `consume_error_message`;

UPDATE `sys_message_outbox`
SET `delivery_id` = UUID()
WHERE `delivery_id` IS NULL OR `delivery_id` = '';

ALTER TABLE `sys_message_outbox`
    MODIFY COLUMN `delivery_id` varchar(64) NOT NULL COMMENT '物理投递唯一标识',
    DROP INDEX `uk_message_outbox_message`,
    ADD UNIQUE KEY `uk_message_outbox_delivery` (`delivery_id`),
    ADD KEY `idx_message_outbox_message_target` (`message_id`, `channel`, `send_type`);
