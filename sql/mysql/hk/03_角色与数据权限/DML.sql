-- hk / 03_角色与数据权限：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_data_scope` a JOIN `sys_role` b
ON a.`role_id`=b.`id` SET a.`role_key`=b.`role_key`, a.`role_name`=b.`role_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_data_scope_column` a JOIN `sys_data_scope` b
ON a.`data_scope_id`=b.`id` SET a.`scope_name`=b.`scope_name`;

-- 2026-11-04：同步销售订单字段值权限快照，保留过滤条件及列标识。
UPDATE sys_data_scope_column d
JOIN sys_column c ON c.id = d.column_id
JOIN sys_page p ON p.id = d.page_id
SET d.field_code = 'orderCode',
    d.column_label = '订单编码',
    d.update_by = 'system',
    d.update_time = NOW()
WHERE p.component = 'hk-basic-data/sales-orders/index'
  AND c.column_code = 'orderCode'
  AND d.field_code IN ('orderLineId', 'order_line_id');
