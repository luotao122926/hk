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
