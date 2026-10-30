-- 转运路径使用默认数值id；启用标志统一为status；地点和物料冗余标识、编码、名称。
USE `hk-basic`;

CREATE TABLE IF NOT EXISTS `transfer_path` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `from_plan_location_id` bigint NOT NULL COMMENT '来源计划地点标识',
    `from_plan_location` varchar(20) NOT NULL COMMENT '来源计划地点编码',
    `from_plan_location_name` varchar(100) DEFAULT NULL COMMENT '来源计划地点名称',
    `to_plan_location_id` bigint NOT NULL COMMENT '终点计划地点标识',
    `to_plan_location` varchar(20) NOT NULL COMMENT '终点计划地点编码',
    `to_plan_location_name` varchar(100) DEFAULT NULL COMMENT '终点计划地点名称',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar(20) NOT NULL COMMENT '物料编码',
    `item_name` varchar(100) DEFAULT NULL COMMENT '物料名称',
    `transit_time_days` decimal(9,4) NOT NULL COMMENT '转运时长（天）',
    `unit_transfer_cost` decimal(12,4) DEFAULT NULL COMMENT '单位转运成本（元/件）',
    `min_transfer_qty` decimal(20,4) DEFAULT NULL COMMENT '最小转运批量',
    `max_transfer_qty` decimal(20,4) DEFAULT NULL COMMENT '最大转运批量',
    `effective_from` date DEFAULT NULL COMMENT '生效日期起',
    `effective_to` date DEFAULT NULL COMMENT '生效日期止',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_transfer_path_locations_item` (`from_plan_location_id`, `to_plan_location_id`, `item_id`),
    KEY `idx_transfer_path_item` (`item_id`),
    CONSTRAINT `chk_transfer_path_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_transfer_path_locations` CHECK (`from_plan_location_id` <> `to_plan_location_id`
        AND `from_plan_location` <> `to_plan_location`),
    CONSTRAINT `chk_transfer_path_time` CHECK (`transit_time_days` > 0),
    CONSTRAINT `chk_transfer_path_cost` CHECK (`unit_transfer_cost` IS NULL OR `unit_transfer_cost` >= 0),
    CONSTRAINT `chk_transfer_path_min_qty` CHECK (`min_transfer_qty` IS NULL OR `min_transfer_qty` >= 0),
    CONSTRAINT `chk_transfer_path_max_qty` CHECK (`max_transfer_qty` IS NULL OR
        (`max_transfer_qty` >= 0 AND (`min_transfer_qty` IS NULL OR `max_transfer_qty` >= `min_transfer_qty`))),
    CONSTRAINT `chk_transfer_path_dates` CHECK (`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转运路径';

USE `hk`;
-- 转运路径按HTML“转运与补货”分类登记；不默认授予角色。
-- 通过元数据兼容当前 id 及历史 menu_id/page_id 主键。
START TRANSACTION;
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @transfer_parent_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '转运与补货', @transfer_parent_id, '基础数据管理', 12, 'ibp-transfer-replenishment', '0', '0', 'truck', 'system', NOW()
WHERE @transfer_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-transfer-replenishment');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_menu_id FROM sys_menu WHERE path = ''ibp-transfer-replenishment'' LIMIT 1');
SET @transfer_menu_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @transfer_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @transfer_parent_id
AND @transfer_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @transfer_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '转运路径', 29, 'transfer-paths', 'hk-basic-data/transfer-paths/index', 'TransferPaths', '0', '0', 'truck', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/transfer-paths/index');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_page_id FROM sys_page WHERE component = ''hk-basic-data/transfer-paths/index'' LIMIT 1');
SET @transfer_page_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @transfer_menu_id, @transfer_page_id
WHERE @transfer_menu_id IS NOT NULL AND @transfer_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @transfer_menu_id AND page_id = @transfer_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocation', '来源计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocationName', '来源计划地点名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocation', '终点计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocationName', '终点计划地点名称', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemName', '物料名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'transitTimeDays', '转运时长（天）', 'NUMBER', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'transitTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'unitTransferCost', '单位转运成本（元/件）', 'NUMBER', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'unitTransferCost');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'minTransferQty', '最小转运批量', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'minTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'maxTransferQty', '最大转运批量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'maxTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createBy', '创建人', 'STRING', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createTime', '创建时间', 'DATETIME', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateBy', '更新人', 'STRING', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'remark', '备注', 'STRING', NULL, 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'remark');

COMMIT;

