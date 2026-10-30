-- 在已初始化的 hk 和 hk-basic 数据库执行，重复执行不会重复建表或创建资源。
USE `hk`;
-- 班次规则、假日规则、异常日历；仅默认数值 id 唯一，不设置业务组合唯一键。

CREATE TABLE IF NOT EXISTS `shift_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `pool_id` bigint NOT NULL COMMENT '资源池标识',
    `pool_code` varchar(20) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar(100) DEFAULT NULL COMMENT '资源池名称',
    `start_date` date DEFAULT NULL COMMENT '起始日期',
    `end_date` date DEFAULT NULL COMMENT '截止日期',
    `shift_hours_per_day` decimal(9,4) NOT NULL COMMENT '每天班次时长（小时）',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_shift_rule_pool` (`pool_id`),
    CONSTRAINT `chk_shift_rule_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_shift_rule_dates` CHECK (`start_date` IS NULL OR `end_date` IS NULL OR `end_date` >= `start_date`),
    CONSTRAINT `chk_shift_rule_hours` CHECK (`shift_hours_per_day` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班次规则';

CREATE TABLE IF NOT EXISTS `holiday_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `org_id` bigint NOT NULL COMMENT '组织标识',
    `org_code` varchar(20) NOT NULL COMMENT '组织编码',
    `org_name` varchar(100) DEFAULT NULL COMMENT '组织名称',
    `holiday_rule` varchar(100) DEFAULT NULL COMMENT '规则',
    `is_holiday_flag` varchar(2) NOT NULL COMMENT '是否假日',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_holiday_rule_org` (`org_id`),
    CONSTRAINT `chk_holiday_rule_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_holiday_rule_flag` CHECK (`is_holiday_flag` IN ('Y', 'N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='假日规则';

CREATE TABLE IF NOT EXISTS `exception_calendar` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `resource_id` bigint NOT NULL COMMENT '资源标识',
    `resource_code` varchar(20) NOT NULL COMMENT '资源编码',
    `resource_name` varchar(100) DEFAULT NULL COMMENT '资源名称',
    `rule` varchar(100) DEFAULT NULL COMMENT '规则',
    `maintenance_hours` decimal(9,4) NOT NULL COMMENT '维护保养时长（小时）',
    `source_type` varchar(20) NOT NULL COMMENT '来源',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_exception_calendar_resource` (`resource_id`),
    CONSTRAINT `chk_exception_calendar_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_exception_calendar_hours` CHECK (`maintenance_hours` >= 0),
    CONSTRAINT `chk_exception_calendar_source` CHECK (`source_type` IN ('ENTERPRISE_IMPORT', 'STANDARD_MAINTENANCE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='异常日历';

-- 2026-10-30：班次规则、假日规则、异常日历页面资源；幂等执行，不默认授予角色。
START TRANSACTION;

-- 兼容尚未完成统一主键迁移的数据库，仅识别已知主键名称。
SET @calendar_page_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_page'
      AND column_name IN ('id', 'page_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_menu'
      AND column_name IN ('id', 'menu_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_menu_pk,
    '` INTO @calendar_menu_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '班次规则', 21, 'shift-rules', 'hk-basic-data/shift-rules/index', 'ShiftRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/shift-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''hk-basic-data/shift-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'poolCode', '资源池编码', 'API', '/basic-data/resourcePool/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'poolCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'poolName', '资源池名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'poolName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'startDate', '起始日期', 'DATE', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'startDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'endDate', '截止日期', 'DATE', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'endDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'shiftHoursPerDay', '每天班次时长（小时）', 'NUMBER', NULL, 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'shiftHoursPerDay');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '假日规则', 22, 'holiday-rules', 'hk-basic-data/holiday-rules/index', 'HolidayRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/holiday-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''hk-basic-data/holiday-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgCode', '组织编码', 'API', '/basic-data/organization/codeLabelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgName', '组织名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'holidayRule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'holidayRule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'isHolidayFlag', '是否假日', 'ENUM', 'YesNoFlag', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'isHolidayFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createBy', '创建人', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createTime', '创建时间', 'DATETIME', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateBy', '更新人', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'remark', '备注', 'STRING', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '异常日历', 23, 'exception-calendars', 'hk-basic-data/exception-calendars/index', 'ExceptionCalendars', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'hk-basic-data/exception-calendars/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''hk-basic-data/exception-calendars/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceCode', '资源编码', 'API', '/basic-data/resource/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceName', '资源名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'rule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'rule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'maintenanceHours', '维护保养时长（小时）', 'NUMBER', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'maintenanceHours');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'sourceType', '来源', 'ENUM', 'ExceptionCalendarSourceType', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'sourceType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

COMMIT;

USE `hk-basic`;
-- 班次规则、假日规则、异常日历；仅默认数值 id 唯一，不设置业务组合唯一键。

CREATE TABLE IF NOT EXISTS `shift_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `pool_id` bigint NOT NULL COMMENT '资源池标识',
    `pool_code` varchar(20) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar(100) DEFAULT NULL COMMENT '资源池名称',
    `start_date` date DEFAULT NULL COMMENT '起始日期',
    `end_date` date DEFAULT NULL COMMENT '截止日期',
    `shift_hours_per_day` decimal(9,4) NOT NULL COMMENT '每天班次时长（小时）',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_shift_rule_pool` (`pool_id`),
    CONSTRAINT `chk_shift_rule_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_shift_rule_dates` CHECK (`start_date` IS NULL OR `end_date` IS NULL OR `end_date` >= `start_date`),
    CONSTRAINT `chk_shift_rule_hours` CHECK (`shift_hours_per_day` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班次规则';

CREATE TABLE IF NOT EXISTS `holiday_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `org_id` bigint NOT NULL COMMENT '组织标识',
    `org_code` varchar(20) NOT NULL COMMENT '组织编码',
    `org_name` varchar(100) DEFAULT NULL COMMENT '组织名称',
    `holiday_rule` varchar(100) DEFAULT NULL COMMENT '规则',
    `is_holiday_flag` varchar(2) NOT NULL COMMENT '是否假日',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_holiday_rule_org` (`org_id`),
    CONSTRAINT `chk_holiday_rule_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_holiday_rule_flag` CHECK (`is_holiday_flag` IN ('Y', 'N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='假日规则';

CREATE TABLE IF NOT EXISTS `exception_calendar` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `resource_id` bigint NOT NULL COMMENT '资源标识',
    `resource_code` varchar(20) NOT NULL COMMENT '资源编码',
    `resource_name` varchar(100) DEFAULT NULL COMMENT '资源名称',
    `rule` varchar(100) DEFAULT NULL COMMENT '规则',
    `maintenance_hours` decimal(9,4) NOT NULL COMMENT '维护保养时长（小时）',
    `source_type` varchar(20) NOT NULL COMMENT '来源',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_exception_calendar_resource` (`resource_id`),
    CONSTRAINT `chk_exception_calendar_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_exception_calendar_hours` CHECK (`maintenance_hours` >= 0),
    CONSTRAINT `chk_exception_calendar_source` CHECK (`source_type` IN ('ENTERPRISE_IMPORT', 'STANDARD_MAINTENANCE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='异常日历';
