/*
 * 消息发件箱增加消费模式，历史消息统一按普通消费处理。
 * 仅用于尚未包含 consume_mode 列的旧版 MySQL 表，新建表时不要重复执行。
 */
ALTER TABLE `sys_message_outbox`
    ADD COLUMN `consume_mode` varchar(20) NOT NULL DEFAULT 'NORMAL'
        COMMENT '消费模式，NORMAL普通，BROADCAST广播' AFTER `send_type`;

UPDATE `sys_message_outbox`
SET `consume_mode` = 'NORMAL'
WHERE `consume_mode` IS NULL OR `consume_mode` = '';
