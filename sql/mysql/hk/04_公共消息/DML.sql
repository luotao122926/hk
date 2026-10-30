-- hk / 04_公共消息：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_message_template` (`id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
                                    `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       'WORKFLOW_TASK_CREATED',
       'LOCAL',
       '${title}',
       '您有一条新的流程待办：${title}',
       1,
       '0',
       'system',
       '2026-09-28 14:55:28',
       '',
       NULL,
       '工作流待办站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `id` <=> 1);

INSERT INTO `sys_message_template` (`id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
                                    `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2,
       'WORKFLOW_CC',
       'LOCAL',
       '${title}',
       '您收到一条流程抄送：${title}',
       1,
       '0',
       'system',
       '2026-09-28 14:55:28',
       '',
       NULL,
       '工作流抄送站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `id` <=> 2);

INSERT INTO `sys_message_template` (`id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
                                    `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 3,
       'WORKFLOW_RESULT',
       'LOCAL',
       '${title}',
       '流程 ${title} 的当前状态为 ${status}',
       1,
       '0',
       'system',
       '2026-09-28 14:55:28',
       '',
       NULL,
       '工作流结果站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `id` <=> 3);

COMMIT;
