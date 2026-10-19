-- 04_公共日志最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_file_operation_log：文件操作日志表
CREATE TABLE IF NOT EXISTS `sys_file_operation_log`
(
    `file_log_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '文件操作日志标识',
    `business_type`
    varchar
(
    100
) DEFAULT NULL COMMENT '业务类型编码',
    `operation_type` varchar
(
    32
) DEFAULT NULL COMMENT '文件操作类型',
    `status` varchar
(
    32
) DEFAULT NULL COMMENT '文件操作状态',
    `storage_type` varchar
(
    32
) DEFAULT NULL COMMENT '文件存储方式',
    `download_type` varchar
(
    32
) DEFAULT NULL COMMENT '文件下载方式',
    `file_name` varchar
(
    255
) DEFAULT NULL COMMENT '文件名称',
    `file_key` varchar
(
    500
) DEFAULT NULL COMMENT '文件存储唯一标识',
    `file_url` varchar
(
    1000
) DEFAULT NULL COMMENT '文件访问地址',
    `file_size` bigint DEFAULT NULL COMMENT '文件字节大小',
    `total_count` int DEFAULT NULL COMMENT '数据总数量',
    `success_count` int DEFAULT NULL COMMENT '成功数据数量',
    `error_count` int DEFAULT NULL COMMENT '失败数据数量',
    `error_message` varchar
(
    2000
) DEFAULT NULL COMMENT '错误消息',
    `cost_time` bigint DEFAULT NULL COMMENT '执行耗时毫秒数',
    `oper_name` varchar
(
    64
) DEFAULT NULL COMMENT '操作人员名称',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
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
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='文件操作日志表';

-- hk.sys_import_log：导入日志表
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
    `total_count` int NOT NULL DEFAULT '0' COMMENT '导入总条数',
    `error_count` int NOT NULL DEFAULT '0' COMMENT '错误条数',
    `success_count` int NOT NULL DEFAULT '0' COMMENT '正确条数',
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

-- hk.sys_logininfor：系统访问记录
CREATE TABLE IF NOT EXISTS `sys_logininfor`
(
    `info_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '访问ID',
    `user_name`
    varchar
(
    50
) DEFAULT '' COMMENT '用户账号',
    `ipaddr` varchar
(
    128
) DEFAULT '' COMMENT '登录IP地址',
    `status` char
(
    1
) DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
    `msg` varchar
(
    255
) DEFAULT '' COMMENT '提示信息',
    `access_time` datetime DEFAULT NULL COMMENT '访问时间',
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
    `info_id`
),
    KEY `idx_sys_logininfor_s`
(
    `status`
),
    KEY `idx_sys_logininfor_lt`
(
    `access_time`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='系统访问记录';

-- hk.sys_oper_log：操作日志记录
CREATE TABLE IF NOT EXISTS `sys_oper_log`
(
    `oper_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '日志主键',
    `title`
    varchar
(
    50
) DEFAULT '' COMMENT '模块标题',
    `business_type` int DEFAULT '0' COMMENT '业务类型（0其它 1新增 2修改 3删除）',
    `method` varchar
(
    200
) DEFAULT '' COMMENT '方法名称',
    `request_method` varchar
(
    10
) DEFAULT '' COMMENT '请求方式',
    `operator_type` int DEFAULT '0' COMMENT '操作类别（0其它 1后台用户 2手机端用户）',
    `oper_name` varchar
(
    50
) DEFAULT '' COMMENT '操作人员',
    `dept_name` varchar
(
    50
) DEFAULT '' COMMENT '部门名称',
    `oper_url` varchar
(
    255
) DEFAULT '' COMMENT '请求URL',
    `oper_ip` varchar
(
    128
) DEFAULT '' COMMENT '主机地址',
    `oper_location` varchar
(
    255
) DEFAULT '' COMMENT '操作地点',
    `oper_param` varchar
(
    2000
) DEFAULT '' COMMENT '请求参数',
    `json_result` varchar
(
    2000
) DEFAULT '' COMMENT '返回参数',
    `status` int DEFAULT '0' COMMENT '操作状态（0正常 1异常）',
    `error_msg` varchar
(
    2000
) DEFAULT '' COMMENT '错误消息',
    `oper_time` datetime DEFAULT NULL COMMENT '操作时间',
    `cost_time` bigint DEFAULT '0' COMMENT '消耗时间',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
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
    `oper_id`
),
    KEY `idx_sys_oper_log_bt`
(
    `business_type`
),
    KEY `idx_sys_oper_log_s`
(
    `status`
),
    KEY `idx_sys_oper_log_ot`
(
    `oper_time`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='操作日志记录';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
