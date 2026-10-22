-- 09_工作流引擎必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'cfg.execution-related-entities-count',
       'true',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'cfg.execution-related-entities-count');

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'cfg.task-related-entities-count',
       'true',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'cfg.task-related-entities-count');

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'common.schema.version',
       '7.2.0.2',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'common.schema.version');

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'next.dbid',
       '1',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'next.dbid');

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'schema.history',
       'create(7.2.0.2)',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'schema.history');

INSERT INTO `ACT_GE_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'schema.version',
       '7.2.0.2',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_GE_PROPERTY` WHERE `NAME_` <=> 'schema.version');

INSERT INTO `ACT_ID_PROPERTY` (`NAME_`, `VALUE_`, `REV_`)
SELECT 'schema.version',
       '7.2.0.2',
       1 WHERE NOT EXISTS (SELECT 1 FROM `ACT_ID_PROPERTY` WHERE `NAME_` <=> 'schema.version');

COMMIT;
