-- hk / 07_任务调度：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `job_lock` (`lock_name`)
SELECT 'schedule_lock' WHERE NOT EXISTS (SELECT 1 FROM `job_lock` WHERE `lock_name` <=> 'schedule_lock');

COMMIT;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `job_info` a JOIN `job_group` b
ON a.`job_group`=b.`id` SET a.`job_group_appname`=b.`app_name`, a.`job_group_name`=b.`name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `job_log` a JOIN `job_group` b
ON a.`job_group`=b.`id` SET a.`job_group_appname`=b.`app_name`, a.`job_group_name`=b.`name`;
UPDATE `job_log` a JOIN `job_info` b
ON a.`job_id`=b.`id` SET a.`job_name`=b.`name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `job_logglue` a JOIN `job_info` b
ON a.`job_id`=b.`id` SET a.`job_name`=b.`name`;
