-- 07_任务调度必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `job_lock` (`lock_name`)
SELECT 'schedule_lock' WHERE NOT EXISTS (SELECT 1 FROM `job_lock` WHERE `lock_name` <=> 'schedule_lock');

COMMIT;
