/*
 * Oracle 消息发件箱增加 MQ 消息分组字段。
 */
DECLARE
    column_count NUMBER;
BEGIN
    SELECT COUNT(*)
      INTO column_count
      FROM user_tab_columns
     WHERE table_name = 'SYS_MESSAGE_OUTBOX'
       AND column_name = 'MESSAGE_GROUP';

    IF column_count = 0 THEN
        EXECUTE IMMEDIATE
            'ALTER TABLE sys_message_outbox ADD (message_group VARCHAR2(128 CHAR))';
    END IF;
END;
/

COMMENT ON COLUMN sys_message_outbox.message_group IS 'MQ消息分组标识';

COMMIT;
