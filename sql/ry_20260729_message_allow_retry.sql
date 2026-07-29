/*
 * 消息发件箱增加是否允许重试字段。
 */
ALTER TABLE `sys_message_outbox`
    ADD COLUMN `allow_retry` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否允许发送失败后自动重试，0否，1是'
        AFTER `max_retries`;
