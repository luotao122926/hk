-- 计划地点业务表兼容主库和租户库。
SET NAMES utf8mb4;
USE
`hk`;
CREATE TABLE IF NOT EXISTS `plan_location`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划地点标识',
    `plan_location_code`
    varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `location_name` varchar
(
    50
) NOT NULL COMMENT '地点名称',
    `location_type` varchar
(
    20
) DEFAULT NULL COMMENT '地点类型，工厂、仓或DC',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码，空值表示多组织挂点',
    `org_name` varchar
(
    50
) DEFAULT NULL COMMENT '所属组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态，0启用、1停用',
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
    UNIQUE KEY `uk_plan_location_code`
(
    `plan_location_code`
),
    KEY `idx_plan_location_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划地点';

USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `plan_location`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划地点标识',
    `plan_location_code`
    varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `location_name` varchar
(
    50
) NOT NULL COMMENT '地点名称',
    `location_type` varchar
(
    20
) DEFAULT NULL COMMENT '地点类型，工厂、仓或DC',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码，空值表示多组织挂点',
    `org_name` varchar
(
    50
) DEFAULT NULL COMMENT '所属组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态，0启用、1停用',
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
    UNIQUE KEY `uk_plan_location_code`
(
    `plan_location_code`
),
    KEY `idx_plan_location_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划地点';

-- 计划地点页面、按钮、列；不绑定菜单，不默认授权角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划地点',
       41,
       'plan-locations',
       'hk-basic-data/plan-locations/index',
       'PlanLocations',
       '0',
       '0',
       'location',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/plan-locations/index');
SET
@pl_page_id = (SELECT page_id FROM sys_page WHERE component = 'hk-basic-data/plan-locations/index' ORDER BY page_id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '重置');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'planLocationCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'locationName',
       '地点名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'locationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'locationType',
       '地点类型',
       'ENUM',
       'PlanLocationType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'locationType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'orgCode',
       '所属组织编码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'orgName',
       '所属组织名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'remark');

COMMIT;

