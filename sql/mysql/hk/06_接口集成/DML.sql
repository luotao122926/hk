-- hk / 06_接口集成：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_integration_log` a JOIN `sys_integration_api` b
ON CONVERT (a.`api_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`api_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci AND CONVERT (a.`channel_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`channel_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci AND CONVERT (a.`direction` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`direction` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`api_id`=b.`id`, a.`api_name`=b.`api_name`, a.`channel_name`=b.`channel_name`;
