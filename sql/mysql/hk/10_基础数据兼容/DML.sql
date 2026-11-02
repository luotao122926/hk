-- hk / 10_基础数据兼容：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `bom` a JOIN `item` b
ON CONVERT (a.`material_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`material_id`=b.`id`, a.`material_name`=b.`item_name`;
UPDATE `bom` a JOIN `item` b
ON CONVERT (a.`parent_material_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`parent_material_id`=b.`id`, a.`parent_material_name`=b.`item_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `item` a JOIN `product_family` b
ON CONVERT (a.`product_family_id` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`id` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`product_family_code`=b.`product_family_code`, a.`product_family_name`=b.`product_family_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `item_substitute` a JOIN `item` b
ON CONVERT (a.`primary_item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`primary_item_id`=b.`id`, a.`primary_item_name`=b.`item_name`;
UPDATE `item_substitute` a JOIN `item` b
ON CONVERT (a.`substitute_item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`item_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`substitute_item_id`=b.`id`, a.`substitute_item_name`=b.`item_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `production_org` a JOIN `production_org` b
ON CONVERT (a.`parent_org_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`org_code` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`parent_org_id`=b.`id`, a.`parent_org_name`=b.`org_name`;
