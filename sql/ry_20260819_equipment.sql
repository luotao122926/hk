CREATE TABLE IF NOT EXISTS `equipment`
(
    `id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '数据主键',
    `equipment_code`
    VARCHAR
(
    64
) NOT NULL COMMENT '设备代码',
    `equipment_name` VARCHAR
(
    100
) NOT NULL COMMENT '设备名称',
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
    UNIQUE KEY `uk_equipment_code`
(
    `equipment_code`
),
    KEY `idx_equipment_name`
(
    `equipment_name`
),
    KEY `idx_equipment_arrival_time`
(
    `arrival_time`
),
    KEY `idx_equipment_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='设备信息表';
