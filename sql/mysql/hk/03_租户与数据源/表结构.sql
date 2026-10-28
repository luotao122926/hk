-- 03_租户与数据源最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_data_source_config：数据源配置表
CREATE TABLE IF NOT EXISTS `sys_data_source_config`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '主键',
    `data_source_key`
    varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '系统类型',
    `url` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据库连接地址',
    `username` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
    `password` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
    `driver_class_name` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '驱动类名',
    `initial_size` int DEFAULT '1' COMMENT '初始化连接数',
    `min_idle` int DEFAULT '1' COMMENT '最小空闲连接数',
    `max_active` int DEFAULT '20' COMMENT '最大活动连接数',
    `max_wait` bigint DEFAULT '60000' COMMENT '获取连接等待超时时间(毫秒)',
    `connect_timeout` int DEFAULT '30000' COMMENT '连接超时时间(毫秒)',
    `socket_timeout` int DEFAULT '60000' COMMENT 'Socket 超时时间(毫秒)',
    `test_while_idle` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '1' COMMENT '空闲时校验 0否 1是',
    `test_on_borrow` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '0' COMMENT '申请连接时校验 0否 1是',
    `test_on_return` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '0' COMMENT '归还连接时校验 0否 1是',
    `keep_alive` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '1' COMMENT '保持连接存活 0否 1是',
    `time_between_eviction_runs_millis` bigint DEFAULT '60000' COMMENT '驱逐线程执行间隔(毫秒)',
    `min_evictable_idle_time_millis` bigint DEFAULT '300000' COMMENT '最小空闲驱逐时间(毫秒)',
    `max_evictable_idle_time_millis` bigint DEFAULT '900000' COMMENT '最大空闲驱逐时间(毫秒)',
    `connect_properties` varchar
(
    1000
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '连接扩展属性',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    `create_dept` bigint DEFAULT NULL COMMENT '创建部门',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `status` varchar
(
    255
) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '数据源状态',
    PRIMARY KEY
(
    `id`
) USING BTREE,
    KEY `idx_sys_data_source_config_system`
(
    `data_source_key`
)
  USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_general_ci ROW_FORMAT= DYNAMIC COMMENT='数据源配置表';

-- hk.sys_tenant：租户目录表
CREATE TABLE IF NOT EXISTS `sys_tenant`
(
    `tenant_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '租户ID',
    `tenant_code`
    varchar
(
    64
) NOT NULL COMMENT '租户编码',
    `tenant_name` varchar
(
    128
) NOT NULL COMMENT '租户名称',
    `data_source_key` varchar
(
    64
) NOT NULL COMMENT '数据源键',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `create_by` varchar
(
    64
) DEFAULT '',
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) DEFAULT '',
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) DEFAULT NULL,
    `data_source_id` bigint DEFAULT NULL COMMENT '数据源配置标识快照',
    PRIMARY KEY
(
    `tenant_id`
),
    UNIQUE KEY `uk_sys_tenant_code`
(
    `tenant_code`
),
    UNIQUE KEY `uk_sys_tenant_datasource`
(
    `data_source_key`
),
    KEY `idx_sys_tenant_status_sort`
(
    `status`,
    `order_num`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='租户目录表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
