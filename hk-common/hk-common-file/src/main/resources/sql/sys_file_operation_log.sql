CREATE TABLE IF NOT EXISTS `sys_file_operation_log`
(
    `file_log_id`
    BIGINT
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '文件操作日志标识',
    `business_type`
    VARCHAR
(
    100
) DEFAULT NULL COMMENT '业务类型编码',
    `operation_type` VARCHAR
(
    32
) DEFAULT NULL COMMENT '文件操作类型',
    `status` VARCHAR
(
    32
) DEFAULT NULL COMMENT '文件操作状态',
    `storage_type` VARCHAR
(
    32
) DEFAULT NULL COMMENT '文件存储方式',
    `download_type` VARCHAR
(
    32
) DEFAULT NULL COMMENT '文件下载方式',
    `file_name` VARCHAR
(
    255
) DEFAULT NULL COMMENT '文件名称',
    `file_key` VARCHAR
(
    500
) DEFAULT NULL COMMENT '文件存储唯一标识',
    `file_url` VARCHAR
(
    1000
) DEFAULT NULL COMMENT '文件访问地址',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件字节大小',
    `total_count` INT DEFAULT NULL COMMENT '数据总数量',
    `success_count` INT DEFAULT NULL COMMENT '成功数据数量',
    `error_count` INT DEFAULT NULL COMMENT '失败数据数量',
    `error_message` VARCHAR
(
    2000
) DEFAULT NULL COMMENT '错误消息',
    `cost_time` BIGINT DEFAULT NULL COMMENT '执行耗时毫秒数',
    `oper_name` VARCHAR
(
    64
) DEFAULT NULL COMMENT '操作人员名称',
    `create_by` VARCHAR
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_by` VARCHAR
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `remark` VARCHAR
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `file_log_id`
),
    KEY `idx_sys_file_operation_log_bt`
(
    `business_type`
),
    KEY `idx_sys_file_operation_log_type`
(
    `operation_type`
),
    KEY `idx_sys_file_operation_log_status`
(
    `status`
),
    KEY `idx_sys_file_operation_log_time`
(
    `create_time`
)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_0900_ai_ci COMMENT ='文件操作日志表';
