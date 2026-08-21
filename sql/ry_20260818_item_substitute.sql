CREATE TABLE IF NOT EXISTS `item_substitute`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '替代关系标识',
    `item_id`
    BIGINT
    NOT
    NULL
    COMMENT
    '原物料标识',
    `item_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '原物料代码',
    `item_name` VARCHAR
(
    100
) NOT NULL COMMENT '原物料名称',
    `substitute_item_id` BIGINT NOT NULL COMMENT '替代料标识',
    `substitute_item_code` VARCHAR
(
    64
) NOT NULL COMMENT '替代料代码',
    `substitute_item_name` VARCHAR
(
    100
) NOT NULL COMMENT '替代料名称',
    `effective_time` DATETIME NOT NULL COMMENT '生效时间',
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
    UNIQUE KEY `uk_item_substitute_relation`
(
    `item_id`,
    `substitute_item_id`,
    `effective_time`
),
    KEY `idx_item_substitute_item_id`
(
    `item_id`
),
    KEY `idx_item_substitute_substitute_id`
(
    `substitute_item_id`
),
    KEY `idx_item_substitute_effective_time`
(
    `effective_time`
),
    KEY `idx_item_substitute_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='物料替代料关系表';
