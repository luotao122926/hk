-- 业务表兼容主库及租户库；页面资源仅保存在主库。
SET NAMES utf8mb4;
USE
`hk`;
CREATE TABLE IF NOT EXISTS `item_warehouse`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '关系记录标识',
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
    50
) DEFAULT NULL COMMENT '物料名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库编码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '生产组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '生产组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '生产组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态，0启用、1停用',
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
    UNIQUE KEY `uk_item_warehouse`
(
    `item_id`,
    `warehouse_id`
),
    KEY `idx_item_warehouse_code`
(
    `item_code`
),
    KEY `idx_item_warehouse_warehouse`
(
    `warehouse_id`
),
    KEY `idx_item_warehouse_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='物料仓库关系';
USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `item_warehouse`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '关系记录标识',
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
    50
) DEFAULT NULL COMMENT '物料名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库编码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '生产组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '生产组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '生产组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态，0启用、1停用',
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
    UNIQUE KEY `uk_item_warehouse`
(
    `item_id`,
    `warehouse_id`
),
    KEY `idx_item_warehouse_code`
(
    `item_code`
),
    KEY `idx_item_warehouse_warehouse`
(
    `warehouse_id`
),
    KEY `idx_item_warehouse_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='物料仓库关系';

-- 物料仓库关系页面、按钮、列；不创建菜单或绑定关系，不自动授予角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '物料仓库关系',
       40,
       'item-warehouses',
       'hk-basic-data/item-warehouses/index',
       'ItemWarehouses',
       '0',
       '0',
       'warehouse',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/item-warehouses/index');
SET
@iw_page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/item-warehouses/index' ORDER BY page_id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'warehouseCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'warehouseName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'orgCode',
       '组织编码',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'remark');

COMMIT;
