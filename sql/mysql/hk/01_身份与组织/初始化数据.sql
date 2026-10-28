-- 01_身份与组织必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_dept` (`dept_id`, `parent_id`, `ancestors`, `dept_name`, `order_num`, `leader`, `phone`, `email`,
                        `status`, `del_flag`, `create_by`, `create_time`, `update_by`, `update_time`)
SELECT 335,
       0,
       '0',
       '华中科技大学',
       1,
       NULL,
       NULL,
       NULL,
       '0',
       '0',
       'admin',
       '2026-10-15 17:17:07',
       'admin',
       '2026-10-15 17:17:07' WHERE NOT EXISTS (SELECT 1 FROM `sys_dept` WHERE `dept_id` <=> 335);

INSERT INTO `sys_post` (`post_id`, `post_code`, `post_name`, `post_sort`, `status`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 1,
       'ceo',
       '董事长',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:47',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_post` WHERE `post_id` <=> 1);

INSERT INTO `sys_post` (`post_id`, `post_code`, `post_name`, `post_sort`, `status`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2,
       'se',
       '项目经理',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:47',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_post` WHERE `post_id` <=> 2);

INSERT INTO `sys_post` (`post_id`, `post_code`, `post_name`, `post_sort`, `status`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 3,
       'hr',
       '人力资源',
       3,
       '0',
       'admin',
       '2026-07-09 15:34:47',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_post` WHERE `post_id` <=> 3);

INSERT INTO `sys_post` (`post_id`, `post_code`, `post_name`, `post_sort`, `status`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 4,
       'user',
       '普通员工',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:47',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_post` WHERE `post_id` <=> 4);

INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `menu_check_strictly`,
                        `dept_check_strictly`, `status`, `del_flag`, `create_by`, `create_time`, `update_by`,
                        `update_time`, `remark`)
SELECT 1,
       '超级管理员',
       'admin',
       1,
       '1',
       1,
       1,
       '0',
       '0',
       'admin',
       '2026-07-09 15:34:48',
       '',
       NULL,
       '超级管理员' WHERE NOT EXISTS (SELECT 1 FROM `sys_role` WHERE `role_id` <=> 1);

INSERT INTO `sys_user` (`user_id`, `dept_id`, `user_name`, `nick_name`, `user_type`, `email`, `phonenumber`, `sex`,
                        `avatar`, `password`, `status`, `del_flag`, `login_ip`, `login_date`, `pwd_update_date`,
                        `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       335,
       'admin',
       '系统管理员',
       '00',
       '',
       '',
       '1',
       '',
       @HK_ADMIN_PASSWORD_HASH,
       '0',
       '0',
       '',
       NULL,
       NULL,
       'admin',
       '2026-07-09 15:34:46',
       'admin',
       '2026-10-16 15:24:27',
       '初始化管理员；密码由部署参数提供' WHERE @HK_ADMIN_PASSWORD_HASH REGEXP '^[$]2[aby][$][0-9]{2}[$][./A-Za-z0-9]{53}$' AND NOT EXISTS (SELECT 1 FROM `sys_user` WHERE `user_id` <=> 1);

INSERT INTO `sys_user_post` (`user_id`, `post_id`)
SELECT 1,
       1 WHERE NOT EXISTS (SELECT 1 FROM `sys_user_post` WHERE `user_id` <=> 1 AND `post_id` <=> 1) AND EXISTS (SELECT 1 FROM `sys_user` WHERE `user_id`=1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`)
SELECT 1,
       1 WHERE NOT EXISTS (SELECT 1 FROM `sys_user_role` WHERE `user_id` <=> 1 AND `role_id` <=> 1) AND EXISTS (SELECT 1 FROM `sys_user` WHERE `user_id`=1);

COMMIT;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_dept` a JOIN `sys_dept` b
ON a.`parent_id`=b.`dept_id` SET a.`parent_dept_name`=b.`dept_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_user` a JOIN `sys_dept` b
ON a.`dept_id`=b.`dept_id` SET a.`dept_name`=b.`dept_name`;
