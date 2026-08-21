/*
 * PostgreSQL 消息平台完整表结构。
 */
CREATE TABLE IF NOT EXISTS sys_message_template
(
    template_id
    bigint
    GENERATED
    BY
    DEFAULT AS
    IDENTITY,
    template_code
    varchar
(
    100
) NOT NULL,
    channel varchar
(
    20
) NOT NULL,
    title varchar
(
    255
),
    content text NOT NULL,
    version integer NOT NULL DEFAULT 1,
    status char
(
    1
) NOT NULL DEFAULT '0',
    create_by varchar
(
    64
) DEFAULT '',
    create_time timestamp,
    update_by varchar
(
    64
) DEFAULT '',
    update_time timestamp,
    remark varchar
(
    500
),
    CONSTRAINT pk_sys_message_template PRIMARY KEY
(
    template_id
),
    CONSTRAINT uk_sys_message_template UNIQUE
(
    template_code,
    channel,
    version
)
    );

CREATE TABLE IF NOT EXISTS sys_message_outbox
(
    outbox_id
    bigint
    GENERATED
    BY
    DEFAULT AS
    IDENTITY,
    delivery_id
    varchar
(
    64
) NOT NULL,
    message_id varchar
(
    64
) NOT NULL,
    business_type varchar
(
    100
) NOT NULL,
    topic varchar
(
    255
),
    message_group varchar
(
    128
),
    channel varchar
(
    20
) NOT NULL,
    send_type varchar
(
    100
),
    consume_mode varchar
(
    20
) NOT NULL DEFAULT 'NORMAL',
    consume_required boolean NOT NULL DEFAULT false,
    consume_status varchar
(
    20
) NOT NULL DEFAULT 'NOT_REQUIRED',
    consume_error_message varchar
(
    2000
),
    consumed_time timestamp,
    payload_json text,
    content text,
    title varchar
(
    255
),
    receivers_json text,
    status char
(
    1
) NOT NULL DEFAULT '0',
    retry_count integer NOT NULL DEFAULT 0,
    error_message varchar
(
    2000
),
    create_by varchar
(
    64
) DEFAULT '',
    create_time timestamp,
    update_by varchar
(
    64
) DEFAULT '',
    update_time timestamp,
    remark varchar
(
    500
),
    CONSTRAINT pk_sys_message_outbox PRIMARY KEY
(
    outbox_id
),
    CONSTRAINT uk_sys_message_outbox_delivery UNIQUE
(
    delivery_id
)
    );

CREATE INDEX IF NOT EXISTS idx_sys_msg_outbox_target
    ON sys_message_outbox (message_id, channel, send_type);

CREATE INDEX IF NOT EXISTS idx_sys_msg_outbox_status
    ON sys_message_outbox (status);

CREATE TABLE IF NOT EXISTS sys_message_consume
(
    consume_id
    bigint
    GENERATED
    BY
    DEFAULT AS
    IDENTITY,
    message_id
    varchar
(
    64
) NOT NULL,
    consumer_code varchar
(
    100
) NOT NULL,
    status char
(
    1
) NOT NULL,
    error_message varchar
(
    2000
),
    create_by varchar
(
    64
) DEFAULT '',
    create_time timestamp,
    update_by varchar
(
    64
) DEFAULT '',
    update_time timestamp,
    remark varchar
(
    500
),
    CONSTRAINT pk_sys_message_consume PRIMARY KEY
(
    consume_id
),
    CONSTRAINT uk_sys_message_consume UNIQUE
(
    message_id,
    consumer_code
)
    );

COMMENT
ON TABLE sys_message_template IS '消息模板表';
COMMENT
ON TABLE sys_message_outbox IS '消息发件箱表';
COMMENT
ON TABLE sys_message_consume IS '消息消费记录表';
COMMENT
ON COLUMN sys_message_outbox.message_group IS 'MQ消息分组标识';
COMMENT
ON COLUMN sys_message_outbox.consume_mode IS '消费模式，NORMAL普通，BROADCAST广播';
COMMENT
ON COLUMN sys_message_outbox.consume_status IS '广播消息使用NOT_TRACKED且不参与集中式状态跟踪';
