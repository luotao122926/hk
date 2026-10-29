-- 资源池、资源使用默认数值主键，业务编码唯一。
SET NAMES utf8mb4;
USE
`hk`;
CREATE TABLE IF NOT EXISTS `resource_pool`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `pool_type` varchar
(
    20
) NOT NULL COMMENT '资源池类型',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点编码',
    `plan_location_name` varchar
(
    50
) NOT NULL COMMENT '计划地点名称',
    `critical_resource_flag` varchar
(
    2
) NOT NULL DEFAULT '否' COMMENT '是否关键资源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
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
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_pool_code`
(
    `pool_code`
),
    KEY `idx_resource_pool_reference`
(
    `plan_location_code`
),
    CONSTRAINT `chk_resource_pool_critical` CHECK
(
    (
    `critical_resource_flag`
    in
(
    _utf8mb4
    '是',
    _utf8mb4
    '否'
))),
    CONSTRAINT `chk_resource_pool_type` CHECK
(
    (
    `pool_type`
    in
(
    _utf8mb4
    'EQUIPMENT_GROUP',
    _utf8mb4
    'PRODUCTION_LINE',
    _utf8mb4
    'OUTSOURCE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源池';

CREATE TABLE IF NOT EXISTS `resource`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `resource_code`
    varchar
(
    20
) NOT NULL COMMENT '资源编码',
    `resource_name` varchar
(
    50
) NOT NULL COMMENT '资源名称',
    `resource_type` varchar
(
    20
) NOT NULL COMMENT '资源类型',
    `pool_id` bigint NOT NULL COMMENT '资源池标识',
    `pool_code` varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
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
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_code`
(
    `resource_code`
),
    KEY `idx_resource_reference`
(
    `pool_code`
),
    CONSTRAINT `chk_resource_type` CHECK
(
    (
    `resource_type`
    in
(
    _utf8mb4
    'PERSON',
    _utf8mb4
    'EQUIPMENT',
    _utf8mb4
    'TOOL',
    _utf8mb4
    'PRODUCTION_LINE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源';

USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `resource_pool`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `pool_type` varchar
(
    20
) NOT NULL COMMENT '资源池类型',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点编码',
    `plan_location_name` varchar
(
    50
) NOT NULL COMMENT '计划地点名称',
    `critical_resource_flag` varchar
(
    2
) NOT NULL DEFAULT '否' COMMENT '是否关键资源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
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
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_pool_code`
(
    `pool_code`
),
    KEY `idx_resource_pool_reference`
(
    `plan_location_code`
),
    CONSTRAINT `chk_resource_pool_critical` CHECK
(
    (
    `critical_resource_flag`
    in
(
    _utf8mb4
    '是',
    _utf8mb4
    '否'
))),
    CONSTRAINT `chk_resource_pool_type` CHECK
(
    (
    `pool_type`
    in
(
    _utf8mb4
    'EQUIPMENT_GROUP',
    _utf8mb4
    'PRODUCTION_LINE',
    _utf8mb4
    'OUTSOURCE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源池';

CREATE TABLE IF NOT EXISTS `resource`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `resource_code`
    varchar
(
    20
) NOT NULL COMMENT '资源编码',
    `resource_name` varchar
(
    50
) NOT NULL COMMENT '资源名称',
    `resource_type` varchar
(
    20
) NOT NULL COMMENT '资源类型',
    `pool_id` bigint NOT NULL COMMENT '资源池标识',
    `pool_code` varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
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
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_code`
(
    `resource_code`
),
    KEY `idx_resource_reference`
(
    `pool_code`
),
    CONSTRAINT `chk_resource_type` CHECK
(
    (
    `resource_type`
    in
(
    _utf8mb4
    'PERSON',
    _utf8mb4
    'EQUIPMENT',
    _utf8mb4
    'TOOL',
    _utf8mb4
    'PRODUCTION_LINE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源';

USE
`hk`;
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '资源池',
       1,
       'resource-pools',
       'hk-basic-data/resource-pools/index',
       'ResourcePools',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='hk-basic-data/resource-pools/index');
SET
@page_id=(SELECT page_id FROM sys_page WHERE component='hk-basic-data/resource-pools/index' ORDER BY page_id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolCode',
       '资源池编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolType',
       '资源池类型',
       'ENUM',
       'ResourcePoolType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'planLocationCode',
       '计划地点编码',
       'API',
       '/basic-data/planLocation/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'criticalResourceFlag',
       '是否关键资源',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='criticalResourceFlag');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '资源',
       1,
       'resources',
       'hk-basic-data/resources/index',
       'Resources',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='hk-basic-data/resources/index');
SET
@page_id=(SELECT page_id FROM sys_page WHERE component='hk-basic-data/resources/index' ORDER BY page_id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceCode',
       '资源编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceName',
       '资源名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceType',
       '资源类型',
       'ENUM',
       'ResourceType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');
