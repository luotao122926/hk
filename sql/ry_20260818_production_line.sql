CREATE TABLE IF NOT EXISTS `production_line`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '产线标识',
    `line_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '产线编码',
    `line_name` VARCHAR
(
    100
) NOT NULL COMMENT '产线名称',
    `org_id` BIGINT NOT NULL COMMENT '组织标识',
    `org_code` VARCHAR
(
    64
) NOT NULL COMMENT '组织编码',
    `org_name` VARCHAR
(
    100
) NOT NULL COMMENT '组织名称',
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
    UNIQUE KEY `uk_production_line_code_org`
(
    `line_code`,
    `org_code`
),
    KEY `idx_production_line_org_id`
(
    `org_id`
),
    KEY `idx_production_line_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='产线信息表';
