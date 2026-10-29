-- 主库、业务库结构及页面资源；不自动授予角色权限。
USE
`hk`;
CREATE TABLE IF NOT EXISTS `pool_item_matrix`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `std_hours_per_unit` decimal
(
    13,
    4
) NOT NULL COMMENT '单件标准工时',
    `setup_time` decimal
(
    13,
    4
) DEFAULT NULL COMMENT '准备时间',
    `yield_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '良率',
    `changeover_cost` decimal
(
    16,
    4
) DEFAULT NULL COMMENT '换型成本',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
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
    UNIQUE KEY `uk_pool_item_matrix`
(
    `pool_id`,
    `item_id`
),
    KEY `idx_pool_item_matrix_item`
(
    `item_id`
),
    CONSTRAINT `chk_pim_std_hours` CHECK
(
    `std_hours_per_unit` >
    0
),
    CONSTRAINT `chk_pim_setup` CHECK
(
    `setup_time`
    >=
    0
),
    CONSTRAINT `chk_pim_yield` CHECK
(
    `yield_rate`
    >=
    0
    AND
    `yield_rate`
    <=
    1
),
    CONSTRAINT `chk_pim_cost` CHECK
(
    `changeover_cost`
    >=
    0
),
    CONSTRAINT `chk_pool_item_matrix_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消耗矩阵';

CREATE TABLE IF NOT EXISTS `pool_capacity_bucket`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `bucket_start_date` date NOT NULL COMMENT '时桶起始日期',
    `bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '时桶粒度',
    `available_hours` decimal
(
    16,
    4
) NOT NULL COMMENT '可用量（小时）',
    `source_type` varchar
(
    20
) DEFAULT NULL COMMENT '来源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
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
    UNIQUE KEY `uk_pool_capacity_bucket`
(
    `pool_id`,
    `bucket_start_date`,
    `bucket_granularity`
),
    CONSTRAINT `chk_pcb_granularity` CHECK
(
    `bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_pcb_hours` CHECK
(
    `available_hours`
    >=
    0
),
    CONSTRAINT `chk_pool_capacity_bucket_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='池产能桶';

USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `pool_item_matrix`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `std_hours_per_unit` decimal
(
    13,
    4
) NOT NULL COMMENT '单件标准工时',
    `setup_time` decimal
(
    13,
    4
) DEFAULT NULL COMMENT '准备时间',
    `yield_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '良率',
    `changeover_cost` decimal
(
    16,
    4
) DEFAULT NULL COMMENT '换型成本',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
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
    UNIQUE KEY `uk_pool_item_matrix`
(
    `pool_id`,
    `item_id`
),
    KEY `idx_pool_item_matrix_item`
(
    `item_id`
),
    CONSTRAINT `chk_pim_std_hours` CHECK
(
    `std_hours_per_unit` >
    0
),
    CONSTRAINT `chk_pim_setup` CHECK
(
    `setup_time`
    >=
    0
),
    CONSTRAINT `chk_pim_yield` CHECK
(
    `yield_rate`
    >=
    0
    AND
    `yield_rate`
    <=
    1
),
    CONSTRAINT `chk_pim_cost` CHECK
(
    `changeover_cost`
    >=
    0
),
    CONSTRAINT `chk_pool_item_matrix_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消耗矩阵';

CREATE TABLE IF NOT EXISTS `pool_capacity_bucket`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `bucket_start_date` date NOT NULL COMMENT '时桶起始日期',
    `bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '时桶粒度',
    `available_hours` decimal
(
    16,
    4
) NOT NULL COMMENT '可用量（小时）',
    `source_type` varchar
(
    20
) DEFAULT NULL COMMENT '来源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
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
    UNIQUE KEY `uk_pool_capacity_bucket`
(
    `pool_id`,
    `bucket_start_date`,
    `bucket_granularity`
),
    CONSTRAINT `chk_pcb_granularity` CHECK
(
    `bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_pcb_hours` CHECK
(
    `available_hours`
    >=
    0
),
    CONSTRAINT `chk_pool_capacity_bucket_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='池产能桶';

USE
`hk`;
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '消耗矩阵',
       1,
       'pool-item-matrices',
       'hk-basic-data/pool-item-matrices/index',
       'PoolItemMatrices',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='hk-basic-data/pool-item-matrices/index');
SET
@page_id=(SELECT page_id FROM sys_page WHERE component='hk-basic-data/pool-item-matrices/index' LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出当前',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出全部',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出模板',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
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
       '消耗矩阵',
       0,
       'itemCode',
       '物料编码',
       'API',
       '/basic-data/planUnit/itemOptions',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'stdHoursPerUnit',
       '单件标准工时',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='stdHoursPerUnit');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'setupTime',
       '准备时间',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='setupTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'yieldRate',
       '良率',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='yieldRate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'changeoverCost',
       '换型成本',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='changeoverCost');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '池产能桶',
       1,
       'pool-capacity-buckets',
       'hk-basic-data/pool-capacity-buckets/index',
       'PoolCapacityBuckets',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='hk-basic-data/pool-capacity-buckets/index');
SET
@page_id=(SELECT page_id FROM sys_page WHERE component='hk-basic-data/pool-capacity-buckets/index' LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出当前',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出全部',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出模板',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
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
       '池产能桶',
       0,
       'bucketStartDate',
       '时桶起始日期',
       'DATA_INTERVAL',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='bucketStartDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'bucketGranularity',
       '时桶粒度',
       'ENUM',
       'PlanBucketGranularity',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='bucketGranularity');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'availableHours',
       '可用量（小时）',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='availableHours');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'sourceType',
       '来源',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='sourceType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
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
       '池产能桶',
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
       '池产能桶',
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
       '池产能桶',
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
       '池产能桶',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');
