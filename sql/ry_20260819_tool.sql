CREATE TABLE IF NOT EXISTS `tool`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '工具标识',
    `tool_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '工具代码',
    `tool_name` VARCHAR
(
    100
) NOT NULL COMMENT '工具名称',
    `arrival_time` DATETIME NOT NULL COMMENT '到货时间',
    `status` CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` VARCHAR
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_tool_code`
(
    `tool_code`
),
    KEY `idx_tool_name`
(
    `tool_name`
),
    KEY `idx_tool_arrival_time`
(
    `arrival_time`
),
    KEY `idx_tool_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工具信息表';
