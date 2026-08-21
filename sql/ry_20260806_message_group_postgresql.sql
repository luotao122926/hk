/*
 * PostgreSQL 消息发件箱增加 MQ 消息分组字段。
 */
ALTER TABLE sys_message_outbox
    ADD COLUMN IF NOT EXISTS message_group varchar (128);

COMMENT
ON COLUMN sys_message_outbox.message_group IS 'MQ消息分组标识';
