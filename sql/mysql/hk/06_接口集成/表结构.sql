-- 06_接口集成最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_integration_api：
CREATE TABLE IF NOT EXISTS `sys_integration_api`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `channel_code`
    varchar
(
    64
) NOT NULL,
    `channel_name` varchar
(
    100
) DEFAULT NULL,
    `api_code` varchar
(
    64
) NOT NULL,
    `api_name` varchar
(
    100
) DEFAULT NULL,
    `direction` varchar
(
    20
) NOT NULL,
    `operation_type` varchar
(
    20
) NOT NULL DEFAULT 'PULL',
    `request_method` varchar
(
    10
) DEFAULT NULL,
    `request_path` varchar
(
    500
) DEFAULT NULL,
    `base_url` varchar
(
    500
) DEFAULT NULL,
    `request_header_params` json DEFAULT NULL,
    `request_body_params` json DEFAULT NULL,
    `batch_enabled` char
(
    1
) DEFAULT '0',
    `batch_param_position` varchar
(
    20
) DEFAULT NULL,
    `batch_no_param` varchar
(
    64
) DEFAULT NULL,
    `batch_size_param` varchar
(
    64
) DEFAULT NULL,
    `batch_start_no` int DEFAULT '1',
    `batch_size` int DEFAULT '100',
    `max_batch_count` int DEFAULT '1000',
    `connect_timeout` int DEFAULT '5000',
    `read_timeout` int DEFAULT '30000',
    `sort_order` int DEFAULT '0',
    `enabled` char
(
    1
) DEFAULT '1',
    `remark` varchar
(
    500
) DEFAULT NULL,
    `create_by` varchar
(
    64
) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_integration_api_operation`
(
    `channel_code`,
    `api_code`,
    `direction`,
    `operation_type`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

-- hk.sys_integration_auth：
CREATE TABLE IF NOT EXISTS `sys_integration_auth`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `channel_code`
    varchar
(
    64
) NOT NULL,
    `auth_direction` varchar
(
    20
) NOT NULL,
    `auth_type` varchar
(
    50
) NOT NULL,
    `token_name` varchar
(
    100
) DEFAULT NULL,
    `token_value` varchar
(
    1000
) DEFAULT NULL,
    `token_prefix` varchar
(
    50
) DEFAULT NULL,
    `token_position` varchar
(
    20
) DEFAULT NULL,
    `app_key` varchar
(
    200
) DEFAULT NULL,
    `app_secret` varchar
(
    1000
) DEFAULT NULL,
    `token_url` varchar
(
    500
) DEFAULT NULL,
    `expire_time` datetime DEFAULT NULL,
    `enabled` char
(
    1
) DEFAULT '1',
    `remark` varchar
(
    500
) DEFAULT NULL,
    `create_by` varchar
(
    64
) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_integration_auth_direction`
(
    `channel_code`,
    `auth_direction`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

-- hk.sys_integration_log：
CREATE TABLE IF NOT EXISTS `sys_integration_log`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `trace_id`
    varchar
(
    64
) DEFAULT NULL,
    `channel_code` varchar
(
    64
) DEFAULT NULL,
    `api_code` varchar
(
    64
) DEFAULT NULL,
    `direction` varchar
(
    20
) DEFAULT NULL,
    `request_method` varchar
(
    10
) DEFAULT NULL,
    `request_path` varchar
(
    500
) DEFAULT NULL,
    `request_count` int DEFAULT NULL,
    `success_count` int DEFAULT NULL,
    `fail_count` int DEFAULT NULL,
    `page_no` int DEFAULT NULL,
    `page_size` int DEFAULT NULL,
    `total_count` bigint DEFAULT NULL,
    `status` varchar
(
    20
) DEFAULT NULL,
    `auth_status` varchar
(
    20
) DEFAULT NULL,
    `auth_error_msg` text,
    `caller_ip` varchar
(
    64
) DEFAULT NULL,
    `error_msg` text,
    `start_time` datetime DEFAULT NULL,
    `end_time` datetime DEFAULT NULL,
    `duration_ms` bigint DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `api_id` bigint DEFAULT NULL COMMENT '接口标识快照',
    `api_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '接口名称快照',
    `channel_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '第三方系统名称快照',
    PRIMARY KEY
(
    `id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
