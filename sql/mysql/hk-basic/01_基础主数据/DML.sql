-- hk-basic / 01_基础主数据：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk-basic`;

-- 2026-10-27 历史组织测试编码规范化记录；不创建测试数据，保留原 id。
-- 表结构已使用 production_org；上级编码、层级已在本次在线迁移时从原 parent_id 转换。
UPDATE production_org
SET org_code='ORG_000001'
WHERE id = 1
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1';
UPDATE warehouse
SET org_code='ORG_000001'
WHERE org_id = 1
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1';
UPDATE production_line
SET org_code='ORG_000001'
WHERE org_id = 1
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1';
UPDATE production_org
SET org_code='ORG_000002'
WHERE id = 2
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2';
UPDATE warehouse
SET org_code='ORG_000002'
WHERE org_id = 2
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2';
UPDATE production_line
SET org_code='ORG_000002'
WHERE org_id = 2
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2';
UPDATE production_org
SET org_code='ORG_000003'
WHERE id = 3
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3';
UPDATE warehouse
SET org_code='ORG_000003'
WHERE org_id = 3
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3';
UPDATE production_line
SET org_code='ORG_000003'
WHERE org_id = 3
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3';
UPDATE production_org
SET org_code='ORG_000004'
WHERE id = 4
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1';
UPDATE warehouse
SET org_code='ORG_000004'
WHERE org_id = 4
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1';
UPDATE production_line
SET org_code='ORG_000004'
WHERE org_id = 4
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1';
UPDATE production_org
SET org_code='ORG_000005'
WHERE id = 5
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2';
UPDATE warehouse
SET org_code='ORG_000005'
WHERE org_id = 5
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2';
UPDATE production_line
SET org_code='ORG_000005'
WHERE org_id = 5
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2';
UPDATE production_org
SET org_code='ORG_000006'
WHERE id = 6
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3';
UPDATE warehouse
SET org_code='ORG_000006'
WHERE org_id = 6
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3';
UPDATE production_line
SET org_code='ORG_000006'
WHERE org_id = 6
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3';
UPDATE production_org
SET org_code='ORG_000007'
WHERE id = 7
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1';
UPDATE warehouse
SET org_code='ORG_000007'
WHERE org_id = 7
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1';
UPDATE production_line
SET org_code='ORG_000007'
WHERE org_id = 7
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1';
UPDATE production_org
SET org_code='ORG_000008'
WHERE id = 8
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2';
UPDATE warehouse
SET org_code='ORG_000008'
WHERE org_id = 8
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2';
UPDATE production_line
SET org_code='ORG_000008'
WHERE org_id = 8
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2';
UPDATE production_org
SET org_code='ORG_000009'
WHERE id = 9
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3';
UPDATE warehouse
SET org_code='ORG_000009'
WHERE org_id = 9
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3';
UPDATE production_line
SET org_code='ORG_000009'
WHERE org_id = 9
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3';
UPDATE production_org
SET org_code='ORG_000010'
WHERE id = 10
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1';
UPDATE warehouse
SET org_code='ORG_000010'
WHERE org_id = 10
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1';
UPDATE production_line
SET org_code='ORG_000010'
WHERE org_id = 10
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1';
UPDATE production_org
SET org_code='ORG_000011'
WHERE id = 11
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2';
UPDATE warehouse
SET org_code='ORG_000011'
WHERE org_id = 11
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2';
UPDATE production_line
SET org_code='ORG_000011'
WHERE org_id = 11
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2';
UPDATE production_org
SET org_code='ORG_000012'
WHERE id = 12
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3';
UPDATE warehouse
SET org_code='ORG_000012'
WHERE org_id = 12
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3';
UPDATE production_line
SET org_code='ORG_000012'
WHERE org_id = 12
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3';
UPDATE production_org
SET org_code='ORG_000013'
WHERE id = 13
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L1';
UPDATE warehouse
SET org_code='ORG_000013'
WHERE org_id = 13
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L1';
UPDATE production_line
SET org_code='ORG_000013'
WHERE org_id = 13
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L1';
UPDATE production_org
SET org_code='ORG_000014'
WHERE id = 14
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L2';
UPDATE warehouse
SET org_code='ORG_000014'
WHERE org_id = 14
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L2';
UPDATE production_line
SET org_code='ORG_000014'
WHERE org_id = 14
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B1_L2';
UPDATE production_org
SET org_code='ORG_000015'
WHERE id = 15
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L1';
UPDATE warehouse
SET org_code='ORG_000015'
WHERE org_id = 15
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L1';
UPDATE production_line
SET org_code='ORG_000015'
WHERE org_id = 15
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L1';
UPDATE production_org
SET org_code='ORG_000016'
WHERE id = 16
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L2';
UPDATE warehouse
SET org_code='ORG_000016'
WHERE org_id = 16
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L2';
UPDATE production_line
SET org_code='ORG_000016'
WHERE org_id = 16
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B2_L2';
UPDATE production_org
SET org_code='ORG_000017'
WHERE id = 17
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L1';
UPDATE warehouse
SET org_code='ORG_000017'
WHERE org_id = 17
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L1';
UPDATE production_line
SET org_code='ORG_000017'
WHERE org_id = 17
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L1';
UPDATE production_org
SET org_code='ORG_000018'
WHERE id = 18
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L2';
UPDATE warehouse
SET org_code='ORG_000018'
WHERE org_id = 18
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L2';
UPDATE production_line
SET org_code='ORG_000018'
WHERE org_id = 18
  AND org_code = 'TEST_ORG_20261016_A54CA5_R1_B3_L2';
UPDATE production_org
SET org_code='ORG_000019'
WHERE id = 19
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L1';
UPDATE warehouse
SET org_code='ORG_000019'
WHERE org_id = 19
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L1';
UPDATE production_line
SET org_code='ORG_000019'
WHERE org_id = 19
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L1';
UPDATE production_org
SET org_code='ORG_000020'
WHERE id = 20
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L2';
UPDATE warehouse
SET org_code='ORG_000020'
WHERE org_id = 20
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L2';
UPDATE production_line
SET org_code='ORG_000020'
WHERE org_id = 20
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B1_L2';
UPDATE production_org
SET org_code='ORG_000021'
WHERE id = 21
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L1';
UPDATE warehouse
SET org_code='ORG_000021'
WHERE org_id = 21
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L1';
UPDATE production_line
SET org_code='ORG_000021'
WHERE org_id = 21
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L1';
UPDATE production_org
SET org_code='ORG_000022'
WHERE id = 22
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L2';
UPDATE warehouse
SET org_code='ORG_000022'
WHERE org_id = 22
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L2';
UPDATE production_line
SET org_code='ORG_000022'
WHERE org_id = 22
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B2_L2';
UPDATE production_org
SET org_code='ORG_000023'
WHERE id = 23
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L1';
UPDATE warehouse
SET org_code='ORG_000023'
WHERE org_id = 23
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L1';
UPDATE production_line
SET org_code='ORG_000023'
WHERE org_id = 23
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L1';
UPDATE production_org
SET org_code='ORG_000024'
WHERE id = 24
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L2';
UPDATE warehouse
SET org_code='ORG_000024'
WHERE org_id = 24
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L2';
UPDATE production_line
SET org_code='ORG_000024'
WHERE org_id = 24
  AND org_code = 'TEST_ORG_20261016_A54CA5_R2_B3_L2';
UPDATE production_org
SET org_code='ORG_000025'
WHERE id = 25
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L1';
UPDATE warehouse
SET org_code='ORG_000025'
WHERE org_id = 25
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L1';
UPDATE production_line
SET org_code='ORG_000025'
WHERE org_id = 25
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L1';
UPDATE production_org
SET org_code='ORG_000026'
WHERE id = 26
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L2';
UPDATE warehouse
SET org_code='ORG_000026'
WHERE org_id = 26
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L2';
UPDATE production_line
SET org_code='ORG_000026'
WHERE org_id = 26
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B1_L2';
UPDATE production_org
SET org_code='ORG_000027'
WHERE id = 27
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L1';
UPDATE warehouse
SET org_code='ORG_000027'
WHERE org_id = 27
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L1';
UPDATE production_line
SET org_code='ORG_000027'
WHERE org_id = 27
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L1';
UPDATE production_org
SET org_code='ORG_000028'
WHERE id = 28
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L2';
UPDATE warehouse
SET org_code='ORG_000028'
WHERE org_id = 28
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L2';
UPDATE production_line
SET org_code='ORG_000028'
WHERE org_id = 28
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B2_L2';
UPDATE production_org
SET org_code='ORG_000029'
WHERE id = 29
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L1';
UPDATE warehouse
SET org_code='ORG_000029'
WHERE org_id = 29
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L1';
UPDATE production_line
SET org_code='ORG_000029'
WHERE org_id = 29
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L1';
UPDATE production_org
SET org_code='ORG_000030'
WHERE id = 30
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L2';
UPDATE warehouse
SET org_code='ORG_000030'
WHERE org_id = 30
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L2';
UPDATE production_line
SET org_code='ORG_000030'
WHERE org_id = 30
  AND org_code = 'TEST_ORG_20261016_A54CA5_R3_B3_L2';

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

-- 2026-11-16：plan_period 不预置业务日期；在计划周期页面首次保存时建立唯一记录。
