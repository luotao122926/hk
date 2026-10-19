-- 04_公共消息最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_message_consume：消息消费记录表
CREATE TABLE IF NOT EXISTS `sys_message_consume`
(
    `consume_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '消费记录主键',
    `message_id`
    varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息唯一标识',
    `consumer_code` varchar
(
    100
) NOT NULL COMMENT '消费者标识',
    `status` char
(
    1
) NOT NULL COMMENT '状态，0处理中，1成功，2失败',
    `error_message` varchar
(
    2000
) DEFAULT NULL COMMENT '错误信息',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `consume_id`
),
    UNIQUE KEY `uk_message_consume`
(
    `message_id`,
    `consumer_code`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消息消费记录表';

-- hk.sys_message_outbox：消息发件箱表
CREATE TABLE IF NOT EXISTS `sys_message_outbox`
(
    `outbox_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '发件箱主键',
    `delivery_id`
    varchar
(
    64
) NOT NULL COMMENT '物理投递唯一标识',
    `message_id` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息唯一标识',
    `business_type` varchar
(
    100
) NOT NULL COMMENT '业务类型',
    `topic` varchar
(
    255
) DEFAULT NULL COMMENT '消息主题',
    `message_group` varchar
(
    128
) DEFAULT NULL COMMENT 'MQ消息分组标识',
    `channel` varchar
(
    20
) NOT NULL COMMENT '消息通道',
    `send_type` varchar
(
    100
) DEFAULT NULL COMMENT '次级发送类型',
    `consume_mode` varchar
(
    20
) NOT NULL DEFAULT 'NORMAL' COMMENT '消费模式，NORMAL普通，BROADCAST广播',
    `consume_required` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '是否需要业务消费，0否，1是',
    `consume_status` varchar
(
    20
) NOT NULL DEFAULT 'NOT_REQUIRED' COMMENT '消费状态，广播消息为NOT_TRACKED且不参与集中式状态跟踪',
    `consume_error_message` varchar
(
    2000
) DEFAULT NULL COMMENT '消费失败原因',
    `consumed_time` datetime DEFAULT NULL COMMENT '消费完成时间',
    `payload_json` json DEFAULT NULL COMMENT 'JSON消息内容',
    `content` text COMMENT '消息正文',
    `title` varchar
(
    255
) DEFAULT NULL COMMENT '消息标题',
    `receivers_json` text COMMENT '接收人JSON',
    `status` char
(
    16
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '状态，0待发送，1成功，2失败，3发送中',
    `retry_count` int NOT NULL DEFAULT '0' COMMENT '消息表重发次数',
    `error_message` varchar
(
    2000
) DEFAULT NULL COMMENT '错误信息',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `outbox_id`
),
    UNIQUE KEY `uk_message_outbox_delivery`
(
    `delivery_id`
),
    KEY `idx_message_outbox_message_target`
(
    `message_id`,
    `channel`,
    `send_type`
),
    KEY `idx_message_outbox_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消息发件箱表';

-- hk.sys_message_template：消息模板表
CREATE TABLE IF NOT EXISTS `sys_message_template`
(
    `template_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '模板主键',
    `template_code`
    varchar
(
    100
) NOT NULL COMMENT '模板编码',
    `channel` varchar
(
    20
) NOT NULL COMMENT '消息通道',
    `title` varchar
(
    255
) DEFAULT NULL COMMENT '模板标题',
    `content` text NOT NULL COMMENT '模板正文',
    `version` int NOT NULL DEFAULT '1' COMMENT '模板版本',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态，0启用，1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `template_id`
),
    UNIQUE KEY `uk_message_template`
(
    `template_code`,
    `channel`,
    `version`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消息模板表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
