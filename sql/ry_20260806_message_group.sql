/*
 * MySQL 消息发件箱增加 MQ 消息分组字段。
 */
ALTER TABLE `sys_message_outbox`
    ADD COLUMN `message_group` varchar(128) DEFAULT NULL COMMENT 'MQ消息分组标识' AFTER `topic`;
