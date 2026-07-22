CREATE TABLE IF NOT EXISTS `sys_import_log`
(
    `import_log_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '主键ID',
    `business_type`
    varchar
(
    100
) NOT NULL COMMENT '导入业务类型',
    `total_count` int NOT NULL DEFAULT 0 COMMENT '导入总条数',
    `error_count` int NOT NULL DEFAULT 0 COMMENT '错误条数',
    `success_count` int NOT NULL DEFAULT 0 COMMENT '正确条数',
    `error_log` varchar
(
    2000
) DEFAULT NULL COMMENT '错误日志，超过2000字符截断',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '操作人',
    `create_time` datetime DEFAULT NULL COMMENT '操作时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `import_log_id`
),
    KEY `idx_sys_import_log_business_type`
(
    `business_type`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='导入日志表';
