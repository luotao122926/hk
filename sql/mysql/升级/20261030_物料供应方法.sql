-- 物料供应方法，保留默认数值id，数量统一四位小数，工艺路线暂仅校验制造类型必填。
USE `hk-basic`;

CREATE TABLE IF NOT EXISTS `supply_method` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar(20) NOT NULL COMMENT '物料编码',
    `item_name` varchar(100) DEFAULT NULL COMMENT '物料名称',
    `bom_version` varchar(20) DEFAULT NULL COMMENT 'BOM版本',
    `routing_id` varchar(20) DEFAULT NULL COMMENT '工艺路线编码',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar(20) DEFAULT NULL COMMENT '计划地点编码',
    `plan_location_name` varchar(100) DEFAULT NULL COMMENT '计划地点名称',
    `method_type` varchar(2) NOT NULL COMMENT '方法类型',
    `source_code` varchar(20) DEFAULT NULL COMMENT '来源编码',
    `lot_size_min` decimal(20,4) NOT NULL COMMENT '批量下限',
    `lot_size_inc` decimal(20,4) NOT NULL COMMENT '批量增量',
    `lot_size_max` decimal(20,4) NOT NULL COMMENT '批量上限',
    `fixed_lead_time_days` int DEFAULT NULL COMMENT '固定提前期（天）',
    `yield_rate` decimal(5,4) NOT NULL COMMENT '产出率',
    `effective_from` date DEFAULT NULL COMMENT '生效日期起',
    `effective_to` date DEFAULT NULL COMMENT '生效日期止',
    `method_priority` int DEFAULT NULL COMMENT '优先级',
    `default_flag` varchar(1) NOT NULL DEFAULT 'N' COMMENT '是否默认',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    `default_item_id` bigint GENERATED ALWAYS AS (CASE WHEN `default_flag` = 'Y' THEN `item_id` ELSE NULL END) STORED COMMENT '默认方法唯一性辅助标识',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supply_method_default_item` (`default_item_id`),
    KEY `idx_supply_method_item` (`item_id`),
    KEY `idx_supply_method_location` (`plan_location_id`),
    CONSTRAINT `chk_supply_method_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_supply_method_type` CHECK (`method_type` IN ('MK', 'PU', 'TR')),
    CONSTRAINT `chk_supply_method_default` CHECK (`default_flag` IN ('Y', 'N')),
    CONSTRAINT `chk_supply_method_lots` CHECK (`lot_size_min` >= 0 AND `lot_size_inc` > 0 AND `lot_size_max` >= `lot_size_min`),
    CONSTRAINT `chk_supply_method_lead_time` CHECK (`fixed_lead_time_days` IS NULL OR `fixed_lead_time_days` BETWEEN 0 AND 999999999),
    CONSTRAINT `chk_supply_method_yield` CHECK (`yield_rate` BETWEEN 0 AND 1),
    CONSTRAINT `chk_supply_method_priority` CHECK (`method_priority` IS NULL OR `method_priority` BETWEEN 0 AND 99),
    CONSTRAINT `chk_supply_method_dates` CHECK (`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`),
    CONSTRAINT `chk_supply_method_configuration` CHECK (
        (`method_type` = 'MK' AND `bom_version` IS NOT NULL AND LENGTH(TRIM(`bom_version`)) > 0
          AND `routing_id` IS NOT NULL AND LENGTH(TRIM(`routing_id`)) > 0
          AND (`source_code` IS NULL OR LENGTH(TRIM(`source_code`)) = 0))
        OR (`method_type` IN ('PU', 'TR') AND `source_code` IS NOT NULL AND LENGTH(TRIM(`source_code`)) > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物料供应方法';

USE `hk`;
-- 物料供应方法页面资源，按HTML“工艺与供应”分类；不默认授予角色。
-- 通过元数据兼容主键 id 与历史 page_id/menu_id；使用当前数据库的实际主键。
START TRANSACTION;
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @supply_parent_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '工艺与供应', @supply_parent_id, '基础数据管理', 11, 'ibp-process-supply', '0', '0', 'layers', 'system', NOW()
WHERE @supply_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-process-supply');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_menu_id FROM sys_menu WHERE path = ''ibp-process-supply'' LIMIT 1');
SET @supply_menu_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @supply_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @supply_parent_id
AND @supply_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @supply_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '物料供应方法', 28, 'supply-methods', 'hk-basic-data/supply-methods/index', 'SupplyMethods', '0', '0', 'git-branch', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/supply-methods/index');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_page_id FROM sys_page WHERE component = ''hk-basic-data/supply-methods/index'' LIMIT 1');
SET @supply_page_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @supply_menu_id, @supply_page_id
WHERE @supply_menu_id IS NOT NULL AND @supply_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @supply_menu_id AND page_id = @supply_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemName', '物料名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'bomVersion', 'BOM版本', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'bomVersion');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'routingId', '工艺路线编码', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'routingId');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationCode', '计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationName', '计划地点名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodType', '方法类型', 'ENUM', 'SupplyMethodType', 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'sourceCode', '来源编码', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'sourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMin', '批量下限', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMin');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeInc', '批量增量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeInc');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMax', '批量上限', 'NUMBER', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMax');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'fixedLeadTimeDays', '固定提前期（天）', 'NUMBER', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'fixedLeadTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'yieldRate', '产出率', 'NUMBER', NULL, 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'yieldRate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodPriority', '优先级', 'NUMBER', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodPriority');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'defaultFlag', '是否默认', 'ENUM', 'YesNoFlag', 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'defaultFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createBy', '创建人', 'STRING', NULL, 19, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createTime', '创建时间', 'DATETIME', NULL, 20, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateBy', '更新人', 'STRING', NULL, 21, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 22, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'remark', '备注', 'STRING', NULL, 23, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'remark');

COMMIT;

