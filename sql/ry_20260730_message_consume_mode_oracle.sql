/*
 * 消息发件箱增加消费模式，历史消息统一按普通消费处理。
 * 仅用于旧版 Oracle 表；全新环境使用完整消息表基线。
 */
DECLARE
    column_count NUMBER;
BEGIN
    SELECT COUNT(*)
    INTO column_count
    FROM user_tab_columns
    WHERE table_name = 'SYS_MESSAGE_OUTBOX'
      AND column_name = 'CONSUME_MODE';

    IF column_count = 0 THEN
        EXECUTE IMMEDIATE
            'ALTER TABLE sys_message_outbox ADD (consume_mode VARCHAR2(20 CHAR) DEFAULT ''NORMAL'' NOT NULL)';
    END IF;
END;
/

UPDATE sys_message_outbox
SET consume_mode = 'NORMAL'
WHERE consume_mode IS NULL OR TRIM(consume_mode) IS NULL;

COMMENT ON COLUMN sys_message_outbox.consume_mode IS '消费模式，NORMAL普通，BROADCAST广播';

COMMIT;
