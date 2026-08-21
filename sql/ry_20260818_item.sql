CREATE TABLE IF NOT EXISTS `item`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料标识',
    `material_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '物料代码',
    `material_name` VARCHAR
(
    100
) NOT NULL COMMENT '物料名称',
    `product_group_id` BIGINT NOT NULL COMMENT '产品组标识',
    `product_group_code` VARCHAR
(
    64
) NOT NULL COMMENT '产品组代码',
    `product_group_name` VARCHAR
(
    100
) NOT NULL COMMENT '产品组名称',
    `manufacturing_enabled` CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '制造属性（0否 1是）',
    `purchasing_enabled` CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '采购属性（0否 1是）',
    `material_category` VARCHAR
(
    32
) NOT NULL COMMENT '物料类别（FINISHED成品 SEMI_FINISHED半成品 RAW_MATERIAL原材料）',
    `unit` VARCHAR
(
    32
) NOT NULL COMMENT '计量单位',
    `grade` INT NOT NULL DEFAULT 0 COMMENT '物料等级',
    `packaging_type` VARCHAR
(
    64
) NOT NULL COMMENT '包装类型',
    `manufacturing_cycle` INT NOT NULL DEFAULT 0 COMMENT '制造周期',
    `purchasing_cycle` INT NOT NULL DEFAULT 0 COMMENT '采购周期',
    `key_material` CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '是否关键物料（0否 1是）',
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
    UNIQUE KEY `uk_item_code`
(
    `material_code`
),
    KEY `idx_item_group_id`
(
    `product_group_id`
),
    KEY `idx_item_category`
(
    `material_category`
),
    KEY `idx_item_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='物料主数据表';
