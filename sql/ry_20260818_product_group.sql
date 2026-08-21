CREATE TABLE IF NOT EXISTS `product_group`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '产品组标识',
    `product_group_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '产品组代码',
    `product_group_name` VARCHAR
(
    100
) NOT NULL COMMENT '产品组名称',
    `custom_spec_enabled` CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '是否启用自定义规格（0否 1是）',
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
    UNIQUE KEY `uk_product_group_code`
(
    `product_group_code`
),
    KEY `idx_product_group_status`
(
    `status`
),
    KEY `idx_product_group_custom_spec`
(
    `custom_spec_enabled`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='产品组信息表';
