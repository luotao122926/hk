/*
 * 消息发件箱增加消费模式，历史消息统一按普通消费处理。
 * 仅用于旧版 PostgreSQL 表；全新环境使用完整消息表基线。
 */
ALTER TABLE sys_message_outbox
    ADD COLUMN IF NOT EXISTS consume_mode varchar (20) NOT NULL DEFAULT 'NORMAL';

UPDATE sys_message_outbox
SET consume_mode = 'NORMAL'
WHERE consume_mode IS NULL
   OR btrim(consume_mode) = '';

COMMENT
ON COLUMN sys_message_outbox.consume_mode IS '消费模式，NORMAL普通，BROADCAST广播';
