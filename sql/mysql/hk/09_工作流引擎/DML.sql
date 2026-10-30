-- hk / 09_工作流引擎：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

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
