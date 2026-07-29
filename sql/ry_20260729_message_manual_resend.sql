/*
 * 消息发送改为单次执行，失败消息仅允许通过发件箱状态重新发送。
 */
ALTER TABLE `sys_message_outbox`
    DROP COLUMN `max_retries`,
    DROP COLUMN `allow_retry`,
    DROP COLUMN `next_retry_time`,
    DROP INDEX `idx_message_outbox_status_time`,
    ADD INDEX `idx_message_outbox_status` (`status`),
    MODIFY COLUMN `status` char(1) NOT NULL DEFAULT '0'
        COMMENT '状态，0待发送，1成功，2失败，3发送中',
    MODIFY COLUMN `retry_count` int NOT NULL DEFAULT 0
        COMMENT '消息表重发次数';
