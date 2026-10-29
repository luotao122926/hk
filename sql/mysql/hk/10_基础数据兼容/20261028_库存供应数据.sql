-- 库存余额、在途库存、在制库存；统一使用默认数值 id，不增加文档行编号。
SET NAMES utf8mb4;
USE
`hk`;
CREATE TABLE IF NOT EXISTS `inventory_balance`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库代码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '所属组织名称',
    `lot_no` varchar
(
    20
) NOT NULL DEFAULT '' COMMENT '批次号',
    `shelf_life_until` date DEFAULT NULL COMMENT '保质期至',
    `on_hand_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '库存数量',
    `allocated_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '已分配量',
    `inventory_type` varchar
(
    20
) NOT NULL COMMENT '库存类型',
    `inventory_upper_limit` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '库存上限',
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
    KEY `idx_inventory_balance_unit`
(
    `plan_unit_id`
),
    UNIQUE KEY `uk_inventory_balance_unit_warehouse_lot`
(
    `plan_unit_id`,
    `warehouse_id`,
    `lot_no`
),
    CONSTRAINT `chk_inventory_allocated` CHECK
(
    `allocated_qty`
    <=
    `on_hand_qty`
),
    CONSTRAINT `chk_inventory_lot_shelf` CHECK
(
    `lot_no` =
    ''
    OR
    `shelf_life_until`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_inventory_balance_on_hand_qty` CHECK
(
    `on_hand_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_allocated_qty` CHECK
(
    `allocated_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_inventory_upper_limit` CHECK
(
    `inventory_upper_limit`
    >=
    0
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='库存余额';

CREATE TABLE IF NOT EXISTS `in_transit_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `doc_type` varchar
(
    20
) NOT NULL COMMENT '单据类型',
    `doc_no` varchar
(
    30
) NOT NULL COMMENT '单据号',
    `receipt_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '供应数量',
    `expected_date` date NOT NULL COMMENT '预计到期日',
    `receipt_status` varchar
(
    10
) NOT NULL COMMENT '供应状态',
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
    KEY `idx_in_transit_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_in_transit_inventory_receipt_qty` CHECK
(
    `receipt_qty` >
    0
),
    CONSTRAINT `chk_in_transit_inventory_doc_type` CHECK
(
    `doc_type`
    IN
(
    'PURCHASE',
    'PRODUCTION',
    'TRANSFER'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在途库存';

CREATE TABLE IF NOT EXISTS `wip_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `wip_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '在制数量',
    `expected_completion_date` date NOT NULL COMMENT '预计完工日期',
    `wip_status` varchar
(
    20
) NOT NULL COMMENT '在制状态',
    `source_prod_order_no` varchar
(
    30
) DEFAULT NULL COMMENT '来源生产订单号',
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
    KEY `idx_wip_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_wip_inventory_wip_qty` CHECK
(
    `wip_qty` >
    0
),
    CONSTRAINT `chk_wip_inventory_wip_status` CHECK
(
    `wip_status`
    IN
(
    'RELEASED',
    'PROCESSING',
    'COMPLETED'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在制库存';

USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `inventory_balance`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库代码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '所属组织名称',
    `lot_no` varchar
(
    20
) NOT NULL DEFAULT '' COMMENT '批次号',
    `shelf_life_until` date DEFAULT NULL COMMENT '保质期至',
    `on_hand_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '库存数量',
    `allocated_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '已分配量',
    `inventory_type` varchar
(
    20
) NOT NULL COMMENT '库存类型',
    `inventory_upper_limit` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '库存上限',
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
    KEY `idx_inventory_balance_unit`
(
    `plan_unit_id`
),
    UNIQUE KEY `uk_inventory_balance_unit_warehouse_lot`
(
    `plan_unit_id`,
    `warehouse_id`,
    `lot_no`
),
    CONSTRAINT `chk_inventory_allocated` CHECK
(
    `allocated_qty`
    <=
    `on_hand_qty`
),
    CONSTRAINT `chk_inventory_lot_shelf` CHECK
(
    `lot_no` =
    ''
    OR
    `shelf_life_until`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_inventory_balance_on_hand_qty` CHECK
(
    `on_hand_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_allocated_qty` CHECK
(
    `allocated_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_inventory_upper_limit` CHECK
(
    `inventory_upper_limit`
    >=
    0
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='库存余额';

CREATE TABLE IF NOT EXISTS `in_transit_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `doc_type` varchar
(
    20
) NOT NULL COMMENT '单据类型',
    `doc_no` varchar
(
    30
) NOT NULL COMMENT '单据号',
    `receipt_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '供应数量',
    `expected_date` date NOT NULL COMMENT '预计到期日',
    `receipt_status` varchar
(
    10
) NOT NULL COMMENT '供应状态',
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
    KEY `idx_in_transit_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_in_transit_inventory_receipt_qty` CHECK
(
    `receipt_qty` >
    0
),
    CONSTRAINT `chk_in_transit_inventory_doc_type` CHECK
(
    `doc_type`
    IN
(
    'PURCHASE',
    'PRODUCTION',
    'TRANSFER'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在途库存';

CREATE TABLE IF NOT EXISTS `wip_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `wip_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '在制数量',
    `expected_completion_date` date NOT NULL COMMENT '预计完工日期',
    `wip_status` varchar
(
    20
) NOT NULL COMMENT '在制状态',
    `source_prod_order_no` varchar
(
    30
) DEFAULT NULL COMMENT '来源生产订单号',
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
    KEY `idx_wip_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_wip_inventory_wip_qty` CHECK
(
    `wip_qty` >
    0
),
    CONSTRAINT `chk_wip_inventory_wip_status` CHECK
(
    `wip_status`
    IN
(
    'RELEASED',
    'PROCESSING',
    'COMPLETED'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在制库存';

USE
`hk`;
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '库存余额',
       1,
       'inventory-balances',
       'hk-basic-data/inventory-balances/index',
       'InventoryBalances',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/inventory-balances/index');
SET
@page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/inventory-balances/index' ORDER BY page_id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'warehouseCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'warehouseName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'orgCode',
       '所属组织编码',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orgCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'orgName',
       '所属组织名称',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orgName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'lotNo',
       '批次号',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'shelfLifeUntil',
       '保质期至',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'shelfLifeUntil');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'onHandQty',
       '库存数量',
       'NUMBER',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'onHandQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'allocatedQty',
       '已分配量',
       'NUMBER',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'allocatedQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'inventoryType',
       '库存类型',
       'API',
       '/system/dict/data/options/inventory_type',
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'inventoryUpperLimit',
       '库存上限',
       'NUMBER',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryUpperLimit');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       18,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       19,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       20,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       21,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '在途库存',
       1,
       'in-transit-inventories',
       'hk-basic-data/in-transit-inventories/index',
       'InTransitInventories',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/in-transit-inventories/index');
SET
@page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/in-transit-inventories/index' ORDER BY page_id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'docType',
       '单据类型',
       'ENUM',
       'InTransitInventoryDocType',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'docType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'docNo',
       '单据号',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'docNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'receiptQty',
       '供应数量',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'receiptQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'expectedDate',
       '预计到期日',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'expectedDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'receiptStatus',
       '供应状态',
       'ENUM',
       'InTransitInventoryReceiptStatus',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'receiptStatus');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '在制库存',
       1,
       'wip-inventories',
       'hk-basic-data/wip-inventories/index',
       'WipInventories',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/wip-inventories/index');
SET
@page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/wip-inventories/index' ORDER BY page_id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'wipQty',
       '在制数量',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'wipQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'expectedCompletionDate',
       '预计完工日期',
       'DATA_INTERVAL',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'expectedCompletionDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'wipStatus',
       '在制状态',
       'ENUM',
       'WipStatus',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'wipStatus');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'sourceProdOrderNo',
       '来源生产订单号',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'sourceProdOrderNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
SELECT '库存类型',
       'inventory_type',
       '0',
       'admin',
       NOW(),
       '按业务维护选项后刷新字典缓存' WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'inventory_type');

-- 在途库存供应状态使用枚举，兼容已存在的页面列配置。
UPDATE sys_column c JOIN sys_page p
ON p.page_id = c.page_id
    SET c.data_type = 'ENUM', c.data_source = 'InTransitInventoryReceiptStatus', c.update_by = 'admin', c.update_time = NOW()
WHERE p.component = 'hk-basic-data/in-transit-inventories/index' AND c.column_code = 'receiptStatus';
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.column_id = d.column_id
    JOIN sys_page p ON p.page_id = c.page_id
    SET d.data_type = c.data_type, d.data_source = c.data_source
WHERE p.component = 'hk-basic-data/in-transit-inventories/index' AND c.column_code = 'receiptStatus';
DELETE
FROM sys_dict_data
WHERE dict_type = 'receipt_status';
DELETE
FROM sys_dict_type
WHERE dict_type = 'receipt_status';

