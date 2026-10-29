-- 计划单元与计划参数，主库和租户库兼容结构。
SET NAMES utf8mb4;
USE
`hk`;
CREATE TABLE IF NOT EXISTS `plan_unit`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `growth_rule` varchar
(
    20
) NOT NULL COMMENT '建行规则',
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
    UNIQUE KEY `uk_plan_unit_item_location`
(
    `item_code`,
    `plan_location_code`
),
    KEY `idx_plan_unit_item`
(
    `item_id`
),
    KEY `idx_plan_unit_location`
(
    `plan_location_id`
),
    CONSTRAINT `chk_plan_unit_growth` CHECK
(
    `growth_rule`
    IN
(
    'DEMAND',
    'SUPPLY',
    'INVENTORY'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划单元';

CREATE TABLE IF NOT EXISTS `plan_parameter`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划参数标识',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `lot_size_rule`
    varchar
(
    10
) NOT NULL COMMENT '批量规则',
    `lot_size_base` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '批量基数',
    `lot_size_max` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大批量',
    `safety_stock_level` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '安全库存水位',
    `safety_coverage_days` int DEFAULT NULL COMMENT '安全覆盖天数',
    `frozen_days` int DEFAULT NULL COMMENT '冻结天数',
    `slushy_days` int DEFAULT NULL COMMENT '协商期天数',
    `plan_bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '计划时间粒度',
    `inventory_target` decimal
(
    14,
    4
) DEFAULT NULL COMMENT '目标库存',
    `holding_cost_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '持有成本费率',
    `max_inventory` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大库存',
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
    UNIQUE KEY `uk_plan_parameter_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_plan_parameter_lot_rule` CHECK
(
    `lot_size_rule`
    IN
(
    'LFL',
    'FOQ',
    'POQ'
)),
    CONSTRAINT `chk_plan_parameter_bucket` CHECK
(
    `plan_bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_plan_parameter_foq` CHECK
(
    `lot_size_rule`
    <>
    'FOQ'
    OR
    `lot_size_base`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_pp_lot_size_base` CHECK
(
    `lot_size_base` >
    0
),
    CONSTRAINT `chk_pp_lot_size_max` CHECK
(
    `lot_size_max` >
    0
),
    CONSTRAINT `chk_pp_safety_stock_level` CHECK
(
    `safety_stock_level`
    >=
    0
),
    CONSTRAINT `chk_pp_safety_coverage_days` CHECK
(
    `safety_coverage_days`
    >=
    0
    AND
    `safety_coverage_days`
    <=
    99999
),
    CONSTRAINT `chk_pp_frozen_days` CHECK
(
    `frozen_days`
    >=
    0
    AND
    `frozen_days`
    <=
    999
),
    CONSTRAINT `chk_pp_slushy_days` CHECK
(
    `slushy_days`
    >=
    0
    AND
    `slushy_days`
    <=
    999
),
    CONSTRAINT `chk_pp_inventory_target` CHECK
(
    `inventory_target`
    >=
    0
),
    CONSTRAINT `chk_pp_holding_cost_rate` CHECK
(
    `holding_cost_rate`
    >=
    0
),
    CONSTRAINT `chk_pp_max_inventory` CHECK
(
    `max_inventory`
    >=
    0
),
    CONSTRAINT `chk_plan_parameter_lot_range` CHECK
(
    `lot_size_max`
    >=
    `lot_size_base`
),
    CONSTRAINT `chk_plan_parameter_safety` CHECK
(
    COALESCE
(
    `safety_stock_level`,
    0
) = 0 OR COALESCE
(
    `safety_coverage_days`,
    0
) = 0)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划参数';

USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `plan_unit`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `growth_rule` varchar
(
    20
) NOT NULL COMMENT '建行规则',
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
    UNIQUE KEY `uk_plan_unit_item_location`
(
    `item_code`,
    `plan_location_code`
),
    KEY `idx_plan_unit_item`
(
    `item_id`
),
    KEY `idx_plan_unit_location`
(
    `plan_location_id`
),
    CONSTRAINT `chk_plan_unit_growth` CHECK
(
    `growth_rule`
    IN
(
    'DEMAND',
    'SUPPLY',
    'INVENTORY'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划单元';

CREATE TABLE IF NOT EXISTS `plan_parameter`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划参数标识',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `lot_size_rule`
    varchar
(
    10
) NOT NULL COMMENT '批量规则',
    `lot_size_base` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '批量基数',
    `lot_size_max` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大批量',
    `safety_stock_level` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '安全库存水位',
    `safety_coverage_days` int DEFAULT NULL COMMENT '安全覆盖天数',
    `frozen_days` int DEFAULT NULL COMMENT '冻结天数',
    `slushy_days` int DEFAULT NULL COMMENT '协商期天数',
    `plan_bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '计划时间粒度',
    `inventory_target` decimal
(
    14,
    4
) DEFAULT NULL COMMENT '目标库存',
    `holding_cost_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '持有成本费率',
    `max_inventory` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大库存',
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
    UNIQUE KEY `uk_plan_parameter_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_plan_parameter_lot_rule` CHECK
(
    `lot_size_rule`
    IN
(
    'LFL',
    'FOQ',
    'POQ'
)),
    CONSTRAINT `chk_plan_parameter_bucket` CHECK
(
    `plan_bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_plan_parameter_foq` CHECK
(
    `lot_size_rule`
    <>
    'FOQ'
    OR
    `lot_size_base`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_pp_lot_size_base` CHECK
(
    `lot_size_base` >
    0
),
    CONSTRAINT `chk_pp_lot_size_max` CHECK
(
    `lot_size_max` >
    0
),
    CONSTRAINT `chk_pp_safety_stock_level` CHECK
(
    `safety_stock_level`
    >=
    0
),
    CONSTRAINT `chk_pp_safety_coverage_days` CHECK
(
    `safety_coverage_days`
    >=
    0
    AND
    `safety_coverage_days`
    <=
    99999
),
    CONSTRAINT `chk_pp_frozen_days` CHECK
(
    `frozen_days`
    >=
    0
    AND
    `frozen_days`
    <=
    999
),
    CONSTRAINT `chk_pp_slushy_days` CHECK
(
    `slushy_days`
    >=
    0
    AND
    `slushy_days`
    <=
    999
),
    CONSTRAINT `chk_pp_inventory_target` CHECK
(
    `inventory_target`
    >=
    0
),
    CONSTRAINT `chk_pp_holding_cost_rate` CHECK
(
    `holding_cost_rate`
    >=
    0
),
    CONSTRAINT `chk_pp_max_inventory` CHECK
(
    `max_inventory`
    >=
    0
),
    CONSTRAINT `chk_plan_parameter_lot_range` CHECK
(
    `lot_size_max`
    >=
    `lot_size_base`
),
    CONSTRAINT `chk_plan_parameter_safety` CHECK
(
    COALESCE
(
    `safety_stock_level`,
    0
) = 0 OR COALESCE
(
    `safety_coverage_days`,
    0
) = 0)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划参数';

-- 计划单元、计划参数全局页面与权限资源，不默认授予角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划单元',
       42,
       'plan-units',
       'hk-basic-data/plan-units/index',
       'PlanUnits',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/plan-units/index');
SET
@page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/plan-units/index' ORDER BY page_id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
UPDATE sys_column
SET column_name = '物料编码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'itemCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
UPDATE sys_column
SET column_name = '物料名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'itemName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
UPDATE sys_column
SET column_name = '计划地点代码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planLocationCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
UPDATE sys_column
SET column_name = '计划地点名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planLocationName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'growthRule',
       '建行规则',
       'ENUM',
       'PlanUnitGrowthRule',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'growthRule');
UPDATE sys_column
SET column_name = '建行规则',
    data_type   = 'ENUM',
    data_source = 'PlanUnitGrowthRule',
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'growthRule';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划参数',
       43,
       'plan-parameters',
       'hk-basic-data/plan-parameters/index',
       'PlanParameters',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/plan-parameters/index');
SET
@page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/plan-parameters/index' ORDER BY page_id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeRule',
       '批量规则',
       'ENUM',
       'LotSizeRule',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeRule');
UPDATE sys_column
SET column_name = '批量规则',
    data_type   = 'ENUM',
    data_source = 'LotSizeRule',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeRule';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeBase',
       '批量基数',
       'NUMBER',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeBase');
UPDATE sys_column
SET column_name = '批量基数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeBase';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeMax',
       '最大批量',
       'NUMBER',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeMax');
UPDATE sys_column
SET column_name = '最大批量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeMax';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'safetyStockLevel',
       '安全库存水位',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'safetyStockLevel');
UPDATE sys_column
SET column_name = '安全库存水位',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'safetyStockLevel';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'safetyCoverageDays',
       '安全覆盖天数',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'safetyCoverageDays');
UPDATE sys_column
SET column_name = '安全覆盖天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'safetyCoverageDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'frozenDays',
       '冻结天数',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'frozenDays');
UPDATE sys_column
SET column_name = '冻结天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'frozenDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'slushyDays',
       '协商期天数',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'slushyDays');
UPDATE sys_column
SET column_name = '协商期天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'slushyDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'planBucketGranularity',
       '计划时间粒度',
       'ENUM',
       'PlanBucketGranularity',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planBucketGranularity');
UPDATE sys_column
SET column_name = '计划时间粒度',
    data_type   = 'ENUM',
    data_source = 'PlanBucketGranularity',
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planBucketGranularity';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'inventoryTarget',
       '目标库存',
       'NUMBER',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryTarget');
UPDATE sys_column
SET column_name = '目标库存',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'inventoryTarget';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'holdingCostRate',
       '持有成本费率',
       'NUMBER',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'holdingCostRate');
UPDATE sys_column
SET column_name = '持有成本费率',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'holdingCostRate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'maxInventory',
       '最大库存',
       'NUMBER',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'maxInventory');
UPDATE sys_column
SET column_name = '最大库存',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'maxInventory';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 13,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 14,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 15,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 16,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 17,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       18,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 18,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

COMMIT;

