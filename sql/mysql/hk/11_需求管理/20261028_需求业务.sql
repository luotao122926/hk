-- 需求业务迁移：保留客户数据及数值主键，业务编号唯一。
SET NAMES utf8mb4;

USE
`hk`;
SET
@ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'customer' AND column_name = 'customer_level'),
  'ALTER TABLE customer CHANGE COLUMN customer_level customer_grade varchar(10) NULL COMMENT ''客户等级''', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
ALTER TABLE customer MODIFY COLUMN customer_code varchar (20) NOT NULL COMMENT '客户编码',
    MODIFY COLUMN customer_name varchar (50) NOT NULL COMMENT '客户名称',
    MODIFY COLUMN contact_phone varchar (32) NULL COMMENT '联系方式，支持区号和手机号';
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
CREATE TABLE IF NOT EXISTS `Sales_order`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '客户订单行标识',
    `order_line_id`
    varchar
(
    20
) NOT NULL COMMENT '订单行编号',
    `customer_id` bigint DEFAULT NULL COMMENT '客户标识',
    `customer_code` varchar
(
    20
) NOT NULL COMMENT '客户编码',
    `customer_name` varchar
(
    50
) DEFAULT NULL COMMENT '客户名称',
    `plan_unit_id` bigint NOT NULL COMMENT '计划单元标识',
    `order_qty` decimal
(
    20,
    4
) NOT NULL COMMENT '订单数量',
    `delivery_date` date NOT NULL COMMENT '交付日期',
    `priority` int DEFAULT NULL COMMENT '优先级',
    `accept_early_flag` boolean DEFAULT NULL COMMENT '是否接受提前',
    `early_tolerance_days` int DEFAULT NULL COMMENT '提前交付时长',
    `late_tolerance_days` int DEFAULT NULL COMMENT '延迟交付时长',
    `delay_cost_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '延迟成本率',
    `customer_order_no` varchar
(
    30
) DEFAULT NULL COMMENT '客户订单号',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_sales_order_order_line_id`
(
    `order_line_id`
),
    KEY `idx_sales_order_customer`
(
    `customer_id`
),
    KEY `idx_sales_order_plan_delivery`
(
    `plan_unit_id`,
    `delivery_date`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='客户订单行';

CREATE TABLE IF NOT EXISTS `demand`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '其他需求标识',
    `demand_row_id`
    varchar
(
    20
) NOT NULL COMMENT '需求行编号',
    `plan_unit_id` bigint NOT NULL COMMENT '计划单元标识',
    `demand_version` varchar
(
    20
) DEFAULT NULL COMMENT '需求版本',
    `demand_start_date` date NOT NULL COMMENT '需求开始时间',
    `demand_end_date` date NOT NULL COMMENT '需求完成时间',
    `demand_qty` decimal
(
    20,
    4
) NOT NULL COMMENT '需求数量',
    `customer_ref` varchar
(
    2
) DEFAULT NULL COMMENT '客户信息',
    `priority` int DEFAULT NULL COMMENT '优先级',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_demand_demand_row_id`
(
    `demand_row_id`
),
    KEY `idx_demand_plan_version`
(
    `plan_unit_id`,
    `demand_version`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='其他需求';

USE
`hk-basic`;
SET
@ddl = IF(EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'customer' AND column_name = 'customer_level'),
  'ALTER TABLE customer CHANGE COLUMN customer_level customer_grade varchar(10) NULL COMMENT ''客户等级''', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
ALTER TABLE customer MODIFY COLUMN customer_code varchar (20) NOT NULL COMMENT '客户编码',
    MODIFY COLUMN customer_name varchar (50) NOT NULL COMMENT '客户名称',
    MODIFY COLUMN contact_phone varchar (32) NULL COMMENT '联系方式，支持区号和手机号';
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
CREATE TABLE IF NOT EXISTS `Sales_order`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '客户订单行标识',
    `order_line_id`
    varchar
(
    20
) NOT NULL COMMENT '订单行编号',
    `customer_id` bigint DEFAULT NULL COMMENT '客户标识',
    `customer_code` varchar
(
    20
) NOT NULL COMMENT '客户编码',
    `customer_name` varchar
(
    50
) DEFAULT NULL COMMENT '客户名称',
    `plan_unit_id` bigint NOT NULL COMMENT '计划单元标识',
    `order_qty` decimal
(
    20,
    4
) NOT NULL COMMENT '订单数量',
    `delivery_date` date NOT NULL COMMENT '交付日期',
    `priority` int DEFAULT NULL COMMENT '优先级',
    `accept_early_flag` boolean DEFAULT NULL COMMENT '是否接受提前',
    `early_tolerance_days` int DEFAULT NULL COMMENT '提前交付时长',
    `late_tolerance_days` int DEFAULT NULL COMMENT '延迟交付时长',
    `delay_cost_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '延迟成本率',
    `customer_order_no` varchar
(
    30
) DEFAULT NULL COMMENT '客户订单号',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_sales_order_order_line_id`
(
    `order_line_id`
),
    KEY `idx_sales_order_customer`
(
    `customer_id`
),
    KEY `idx_sales_order_plan_delivery`
(
    `plan_unit_id`,
    `delivery_date`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='客户订单行';

CREATE TABLE IF NOT EXISTS `demand`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '其他需求标识',
    `demand_row_id`
    varchar
(
    20
) NOT NULL COMMENT '需求行编号',
    `plan_unit_id` bigint NOT NULL COMMENT '计划单元标识',
    `demand_version` varchar
(
    20
) DEFAULT NULL COMMENT '需求版本',
    `demand_start_date` date NOT NULL COMMENT '需求开始时间',
    `demand_end_date` date NOT NULL COMMENT '需求完成时间',
    `demand_qty` decimal
(
    20,
    4
) NOT NULL COMMENT '需求数量',
    `customer_ref` varchar
(
    2
) DEFAULT NULL COMMENT '客户信息',
    `priority` int DEFAULT NULL COMMENT '优先级',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_demand_demand_row_id`
(
    `demand_row_id`
),
    KEY `idx_demand_plan_version`
(
    `plan_unit_id`,
    `demand_version`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='其他需求';
-- 复用既有客户和订单页面身份，不默认授权角色、不新增菜单绑定。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

SET
@page_id = (SELECT id FROM sys_page WHERE component IN ('hk-basic-data/customers/index', 'hk-basic-data/ibp/customer-information/index', 'hk-basic-data/customers/index') ORDER BY page_id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '客户信息',
       45,
       'customers',
       'hk-basic-data/customers/index',
       'Customers',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '客户信息',
    component   = 'hk-basic-data/customers/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '客户信息'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '客户信息'
WHERE page_id = @page_id;
UPDATE sys_column
SET column_code = 'customerGrade',
    column_name = '客户等级'
WHERE page_id = @page_id
  AND column_code = 'customerLevel'
  AND NOT EXISTS (SELECT 1
                  FROM (SELECT id
                        FROM sys_column
                        WHERE page_id = @page_id AND column_code = 'customerGrade') existing);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerCode',
       '客户编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerCode');
UPDATE sys_column
SET column_name = '客户编码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerName');
UPDATE sys_column
SET column_name = '客户名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerGrade',
       '客户等级',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerGrade');
UPDATE sys_column
SET column_name = '客户等级',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerGrade';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'contactPhone',
       '联系方式',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'contactPhone');
UPDATE sys_column
SET column_name = '联系方式',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'contactPhone';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'address',
       '客户地址',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'address');
UPDATE sys_column
SET column_name = '客户地址',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'address';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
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
       '客户信息',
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
       '客户信息',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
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
       '客户信息',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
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

SET
@page_id = (SELECT id FROM sys_page WHERE component IN ('hk-basic-data/ibp/order-information/index', 'hk-basic-data/sales-orders/index') ORDER BY page_id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '客户订单行',
       45,
       'sales-orders',
       'hk-basic-data/sales-orders/index',
       'SalesOrders',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '客户订单行',
    component   = 'hk-basic-data/sales-orders/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '客户订单行'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '客户订单行'
WHERE page_id = @page_id;
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'orderLineId',
       '订单行编号',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orderLineId');
UPDATE sys_column
SET column_name = '订单行编号',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'orderLineId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerCode',
       '客户编码',
       'API',
       '/basic-data/customer/labelValueOptions',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerCode');
UPDATE sys_column
SET column_name = '客户编码',
    data_type   = 'API',
    data_source = '/basic-data/customer/labelValueOptions',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerName');
UPDATE sys_column
SET column_name = '客户名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'orderQty',
       '订单数量',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orderQty');
UPDATE sys_column
SET column_name = '订单数量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'orderQty';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'deliveryDate',
       '交付日期',
       'DATE',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'deliveryDate');
UPDATE sys_column
SET column_name = '交付日期',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'deliveryDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'priority',
       '优先级',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'priority');
UPDATE sys_column
SET column_name = '优先级',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'priority';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'acceptEarlyFlag',
       '是否接受提前',
       'BOOLEAN',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'acceptEarlyFlag');
UPDATE sys_column
SET column_name = '是否接受提前',
    data_type   = 'BOOLEAN',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'acceptEarlyFlag';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'earlyToleranceDays',
       '提前交付时长',
       'NUMBER',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'earlyToleranceDays');
UPDATE sys_column
SET column_name = '提前交付时长',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'earlyToleranceDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'lateToleranceDays',
       '延迟交付时长',
       'NUMBER',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lateToleranceDays');
UPDATE sys_column
SET column_name = '延迟交付时长',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lateToleranceDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'delayCostRate',
       '延迟成本率',
       'NUMBER',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'delayCostRate');
UPDATE sys_column
SET column_name = '延迟成本率',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'delayCostRate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerOrderNo',
       '客户订单号',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerOrderNo');
UPDATE sys_column
SET column_name = '客户订单号',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerOrderNo';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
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
       '客户订单行',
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
       '客户订单行',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 15,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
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
       '客户订单行',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 17,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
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

SET
@page_id = (SELECT id FROM sys_page WHERE component = 'hk-basic-data/demands/index' ORDER BY id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '其他需求',
       45,
       'demands',
       'hk-basic-data/demands/index',
       'Demands',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '其他需求',
    component   = 'hk-basic-data/demands/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '其他需求'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '其他需求'
WHERE page_id = @page_id;
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandRowId',
       '需求行编号',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandRowId');
UPDATE sys_column
SET column_name = '需求行编号',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandRowId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandVersion',
       '需求版本',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandVersion');
UPDATE sys_column
SET column_name = '需求版本',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandVersion';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandStartDate',
       '需求开始时间',
       'DATE',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandStartDate');
UPDATE sys_column
SET column_name = '需求开始时间',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandStartDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandEndDate',
       '需求完成时间',
       'DATE',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandEndDate');
UPDATE sys_column
SET column_name = '需求完成时间',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandEndDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandQty',
       '需求数量',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandQty');
UPDATE sys_column
SET column_name = '需求数量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandQty';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'customerRef',
       '客户信息',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerRef');
UPDATE sys_column
SET column_name = '客户信息',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerRef';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'priority',
       '优先级',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'priority');
UPDATE sys_column
SET column_name = '优先级',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'priority';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 13,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 14,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id = d.column_id
    SET d.field_code = c.column_code, d.column_label = c.column_name, d.page_name = c.page_name, d.data_type = c.data_type, d.data_source = c.data_source
WHERE c.page_id = (SELECT id FROM sys_page WHERE component = 'hk-basic-data/customers/index' LIMIT 1)
  AND d.field_code = 'customerLevel';
COMMIT;

-- 客户、客户订单行、其他需求迁移至 basic-data，只修改页面组件与关联接口地址。
-- 保留原页面、按钮、列、菜单关系及角色授权，不重建业务表、不移动或删除业务数据。
USE `hk`;
START TRANSACTION;

UPDATE sys_page
SET component = 'hk-basic-data/customers/index'
WHERE component IN ('hk-mps/customers/index', 'hk-demand/customers/index', 'hk-mps/ibp/customer-information/index', 'hk-demand/ibp/customer-information/index', 'hk-basic-data/ibp/customer-information/index');

UPDATE sys_page
SET component = 'hk-basic-data/sales-orders/index'
WHERE component IN ('hk-mps/sales-orders/index', 'hk-demand/sales-orders/index', 'hk-mps/ibp/order-information/index', 'hk-demand/ibp/order-information/index', 'hk-basic-data/ibp/order-information/index');

UPDATE sys_page
SET component = 'hk-basic-data/demands/index'
WHERE component IN ('hk-mps/demands/index', 'hk-demand/demands/index');

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

COMMIT;
