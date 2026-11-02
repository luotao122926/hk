-- 05_算法执行最终表结构
-- 来源：MySQL 实际库 hk-basic，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk-basic`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk-basic.algorithm_execution_config：算法执行配置
CREATE TABLE IF NOT EXISTS `algorithm_execution_config`
(
    `config_id`
    bigint
    NOT
    NULL
    COMMENT
    '配置主键',
    `business_type`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法业务类型',
    `input_type` varchar
(
    16
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法输入类型：JSON、FILE',
    `algorithm_code` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法编码',
    `algorithm_root` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '算法执行根目录',
    `upload_root` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '上传文件服务器根目录',
    `file_storage_type` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法文件存储类型',
    `timeout_seconds` bigint NOT NULL DEFAULT '3600' COMMENT '单次运行最大持续秒数',
    `message_channel` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法内部事件消息通道',
    `message_send_type` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '次级消息发送类型',
    `notify_enabled` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '是否写入系统提示消息',
    `message_prompt_type` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'AUTO' COMMENT '系统消息提示类型',
    `upload_enabled` tinyint
(
    1
) NOT NULL DEFAULT '1' COMMENT '是否将最终算法结果上传到文件服务器',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '0' COMMENT '配置状态：0启用、1停用',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `config_id`
) USING BTREE,
    UNIQUE KEY `uk_algorithm_execution_business_input`
(
    `business_type`,
    `input_type`
)
  USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci ROW_FORMAT= DYNAMIC COMMENT='算法执行配置';

-- hk-basic.algorithm_execution_log：算法执行日志
CREATE TABLE IF NOT EXISTS `algorithm_execution_log`
(
    `execution_id`
    bigint
    NOT
    NULL
    COMMENT
    '执行日志主键',
    `config_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '本次执行选中的算法配置主键',
    `algorithm_code`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法编码',
    `business_type` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务类型',
    `input_type` varchar
(
    16
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '算法输入类型：JSON、FILE',
    `file_storage_type` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '本次执行使用的文件存储类型',
    `execution_status` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '执行生命周期状态',
    `progress` int DEFAULT NULL COMMENT '执行进度',
    `worker_id` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '执行节点标识',
    `pid` bigint DEFAULT NULL COMMENT '算法进程标识',
    `lease_expire_time` datetime DEFAULT NULL COMMENT '执行租约到期时间',
    `heartbeat_time` datetime DEFAULT NULL COMMENT '最近监控心跳时间',
    `start_time` datetime DEFAULT NULL COMMENT '进程启动时间',
    `complete_time` datetime DEFAULT NULL COMMENT '执行完成时间',
    `timeout_seconds` bigint NOT NULL COMMENT '最大执行秒数',
    `archive_file_key` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '最终执行归档文件标识',
    `error_message` varchar
(
    2000
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '执行异常或结果说明',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `execution_id`
) USING BTREE,
    KEY `idx_algorithm_execution_business_status`
(
    `business_type`,
    `execution_status`,
    `execution_id`
)
  USING BTREE,
    KEY `idx_algorithm_execution_worker_status`
(
    `worker_id`,
    `execution_status`
)
  USING BTREE,
    KEY `idx_algorithm_execution_lease`
(
    `execution_status`,
    `lease_expire_time`
)
  USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci ROW_FORMAT= DYNAMIC COMMENT='算法执行日志';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
