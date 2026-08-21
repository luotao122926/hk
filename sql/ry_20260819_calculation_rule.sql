CREATE TABLE IF NOT EXISTS `sys_calculation_rule`
(
    `rule_id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计算规则标识',
    `rule_code`
    VARCHAR
(
    100
) NOT NULL COMMENT '规则编码',
    `rule_name` VARCHAR
(
    100
) NOT NULL COMMENT '规则名称',
    `expression` VARCHAR
(
    2000
) NOT NULL COMMENT '计算表达式',
    `input_definition` TEXT NOT NULL COMMENT '输入参数定义JSON',
    `result_type` VARCHAR
(
    20
) NOT NULL COMMENT '返回类型',
    `decimal_scale` TINYINT UNSIGNED DEFAULT NULL COMMENT '数字结果保留的小数位数',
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
    `rule_id`
),
    UNIQUE KEY `uk_calculation_rule_code`
(
    `rule_code`
),
    KEY `idx_calculation_rule_name`
(
    `rule_name`
),
    KEY `idx_calculation_rule_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='计算规则表';
