-- 04_公共消息必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_message_template` (`template_id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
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
       '工作流待办站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `template_id` <=> 1);

INSERT INTO `sys_message_template` (`template_id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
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
       '工作流抄送站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `template_id` <=> 2);

INSERT INTO `sys_message_template` (`template_id`, `template_code`, `channel`, `title`, `content`, `version`, `status`,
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
       '工作流结果站内消息' WHERE NOT EXISTS (SELECT 1 FROM `sys_message_template` WHERE `template_id` <=> 3);

COMMIT;
