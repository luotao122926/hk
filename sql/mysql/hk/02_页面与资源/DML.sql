-- hk / 02_页面与资源：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1000,
       100,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1000);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1001,
       100,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1001);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1002,
       100,
       '编辑',
       8,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1002);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1003,
       100,
       '删除',
       9,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1003);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1006,
       100,
       '重置密码',
       10,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1006);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1007,
       101,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1007);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1008,
       101,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1008);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1009,
       101,
       '编辑',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1009);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1010,
       101,
       '删除',
       5,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1010);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1012,
       102,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1012);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1013,
       102,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1013);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1014,
       102,
       '编辑',
       6,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1014);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1015,
       102,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1015);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1016,
       103,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1016);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1017,
       103,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1017);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1018,
       103,
       '编辑',
       5,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1018);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1019,
       103,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1019);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1020,
       104,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1020);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1021,
       104,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1021);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1022,
       104,
       '编辑',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1022);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1023,
       104,
       '删除',
       5,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1023);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1025,
       105,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1025);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1026,
       105,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1026);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1027,
       105,
       '编辑',
       6,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1027);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1028,
       105,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1028);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1029,
       105,
       '导出',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1029);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1030,
       106,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1030);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1031,
       106,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1031);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1032,
       106,
       '编辑',
       6,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1032);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1033,
       106,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1033);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1034,
       106,
       '导出',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1034);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1035,
       107,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1035);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1036,
       107,
       '新增',
       2,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1036);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1037,
       107,
       '编辑',
       5,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1037);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1038,
       107,
       '删除',
       6,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1038);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1039,
       500,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1039);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1040,
       500,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1040);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1041,
       500,
       '导出',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1041);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1042,
       501,
       '查询',
       1,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1042);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1043,
       501,
       '删除',
       7,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1043);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1044,
       501,
       '导出',
       4,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1044);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 1045,
       501,
       '解锁用户',
       6,
       '0',
       'admin',
       '2026-07-09 15:34:49',
       'system',
       '2026-08-13 14:39:59',
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 1045);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2000,
       2000,
       '查询',
       1,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '页面查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2000);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2001,
       2000,
       '新增',
       2,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '页面新增权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2001);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2002,
       2000,
       '编辑',
       4,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '页面修改权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2002);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2003,
       2000,
       '删除',
       5,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '页面删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2003);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2005,
       2001,
       '查询',
       1,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '按钮查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2005);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2006,
       2001,
       '新增',
       2,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '按钮新增权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2006);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2007,
       2001,
       '编辑',
       4,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '按钮修改权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2007);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2008,
       2001,
       '删除',
       5,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '按钮删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2008);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2010,
       2002,
       '查询',
       1,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '列查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2010);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2011,
       2002,
       '新增',
       2,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '列新增权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2011);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2012,
       2002,
       '编辑',
       4,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '列修改权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2012);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2013,
       2002,
       '删除',
       5,
       '0',
       'system',
       '2026-07-20 14:09:04',
       'system',
       '2026-08-13 14:39:59',
       '列删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2013);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2017,
       2003,
       '编辑',
       5,
       '0',
       'system',
       '2026-08-12 10:06:10',
       'system',
       '2026-08-13 14:39:59',
       '字典修改权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2017);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2018,
       2003,
       '删除',
       6,
       '0',
       'system',
       '2026-08-12 10:06:10',
       'system',
       '2026-08-13 14:39:59',
       '字典删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2018);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2019,
       2003,
       '导出',
       4,
       '0',
       'system',
       '2026-08-12 10:06:10',
       'system',
       '2026-08-13 14:39:59',
       '字典导出权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2019);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2020,
       2003,
       '新增',
       2,
       '0',
       'system',
       '2026-08-12 10:06:10',
       'system',
       '2026-08-13 14:39:59',
       '字典新增权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2020);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2021,
       2003,
       '查询',
       1,
       '0',
       'system',
       '2026-08-12 10:06:10',
       'system',
       '2026-08-13 14:39:59',
       '字典查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2021);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2022,
       100,
       '个人中心',
       4,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '个人中心权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2022);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2023,
       100,
       '停用',
       6,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '停用权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2023);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2024,
       100,
       '分配角色',
       11,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '分配角色权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2024);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2025,
       100,
       '启用',
       7,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '启用权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2025);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2026,
       100,
       '详情',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '详情权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2026);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2027,
       100,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2027);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2028,
       101,
       '保存权限',
       12,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '保存权限权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2028);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2029,
       101,
       '停用',
       6,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '停用权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2029);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2030,
       101,
       '分配用户',
       10,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '分配用户权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2030);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2031,
       101,
       '启用',
       7,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '启用权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2031);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2032,
       101,
       '批量分配',
       15,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '批量分配权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2032);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2033,
       101,
       '批量移除',
       13,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '批量移除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2033);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2034,
       101,
       '数据权限',
       8,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '数据权限权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2034);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2035,
       101,
       '移除',
       14,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '移除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2035);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2036,
       101,
       '编辑角色',
       11,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '编辑角色权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2036);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2037,
       101,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2037);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2038,
       102,
       '保存排序',
       4,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '保存排序权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2038);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2039,
       102,
       '新增下级',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '新增下级权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2039);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2040,
       102,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2040);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2041,
       103,
       '保存排序',
       4,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '保存排序权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2041);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2042,
       103,
       '新增子部门',
       6,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '新增子部门权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2042);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2043,
       103,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2043);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2044,
       104,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2044);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2045,
       105,
       '刷新缓存',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '刷新缓存权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2045);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2046,
       105,
       '数据项',
       8,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '数据项权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2046);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2047,
       105,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2047);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2048,
       106,
       '刷新缓存',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '刷新缓存权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2048);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2049,
       106,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2049);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2050,
       107,
       '导出',
       4,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '导出权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2050);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2051,
       107,
       '已读用户',
       7,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '已读用户权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2051);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2052,
       107,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2052);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2057,
       116,
       '删除',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2057);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2058,
       116,
       '新增',
       2,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '新增权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2058);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2059,
       116,
       '查询',
       1,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2059);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2060,
       116,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '编辑权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2060);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2061,
       116,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2061);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2062,
       500,
       '删除选中',
       2,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '删除选中权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2062);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2063,
       500,
       '清空日志',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '清空日志权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2063);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2064,
       500,
       '详情',
       6,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '详情权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2064);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2065,
       500,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2065);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2066,
       501,
       '删除选中',
       2,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '删除选中权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2066);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2067,
       501,
       '清空日志',
       5,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '清空日志权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2067);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2068,
       501,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2068);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2069,
       2000,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2069);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2070,
       2001,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2070);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2071,
       2002,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2071);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2072,
       2003,
       '重置',
       3,
       '0',
       'system',
       '2026-08-12 10:35:19',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2072);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2085,
       2005,
       '查询',
       1,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2085);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2086,
       2005,
       '新增',
       2,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '新增租户权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2086);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2087,
       2005,
       '重置',
       3,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2087);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2088,
       2005,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '编辑权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2088);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2089,
       2005,
       '删除',
       5,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2089);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2090,
       2006,
       '查询',
       1,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '查询权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2090);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2091,
       2006,
       '新增',
       2,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '新增数据源权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2091);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2092,
       2006,
       '重置',
       3,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '重置权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2092);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2093,
       2006,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '编辑权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2093);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2094,
       2006,
       '删除',
       5,
       '0',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:59',
       '删除权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2094);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2100,
       101,
       '租户权限',
       9,
       '0',
       'system',
       '2026-08-13 14:39:59',
       'system',
       '2026-08-13 14:39:59',
       '租户权限权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2100);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2101,
       2007,
       '查询',
       1,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2101);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2102,
       2007,
       '新增',
       2,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2102);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2103,
       2007,
       '重置',
       3,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2103);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2104,
       2007,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2104);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2105,
       2007,
       '删除',
       5,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2105);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2108,
       2008,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2108);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2109,
       2008,
       '新增客户',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理新增客户按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2109);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2110,
       2008,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2110);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2111,
       2008,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2111);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2112,
       2008,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2112);






INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2118,
       2010,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2118);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2119,
       2010,
       '新增物料规格',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格新增物料规格按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2119);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2120,
       2010,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2120);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2121,
       2010,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2121);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2122,
       2010,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2122);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2123,
       2011,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2123);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2124,
       2011,
       '新增替代关系',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料新增替代关系按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2124);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2125,
       2011,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2125);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2126,
       2011,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2126);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2127,
       2011,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2127);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2128,
       2012,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2128);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2129,
       2012,
       '新增物料',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据新增物料按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2129);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2130,
       2012,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2130);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2131,
       2012,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2131);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2132,
       2012,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2132);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2133,
       2013,
       '删除',
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2133);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2134,
       2013,
       '新增子组织',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理新增子组织按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2134);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2135,
       2013,
       '新增组织',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理新增组织按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2135);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2136,
       2013,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2136);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2137,
       2013,
       '编辑',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2137);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2138,
       2013,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2138);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2139,
       2014,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2139);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2140,
       2014,
       '新增物料组规格',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格新增物料组规格按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2140);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2141,
       2014,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2141);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2142,
       2014,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2142);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2143,
       2014,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2143);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2144,
       2015,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2144);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2145,
       2015,
       '新增物料组',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理新增物料组按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2145);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2146,
       2015,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2146);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2147,
       2015,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2147);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2148,
       2015,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2148);











INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2159,
       2018,
       '删除',
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2159);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2160,
       2018,
       '新增仓库',
       1,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理新增仓库按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2160);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2161,
       2018,
       '查询',
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2161);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2162,
       2018,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2162);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2163,
       2018,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2163);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2171,
       2038,
       '查询',
       1,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2171);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2172,
       2038,
       '新增',
       2,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2172);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2173,
       2038,
       '重置',
       3,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2173);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2174,
       2038,
       '导出',
       4,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理导出按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2174);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2175,
       2038,
       '编辑',
       5,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2175);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2176,
       2038,
       '删除',
       6,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2176);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2178,
       2102,
       '查询',
       1,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2178);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2179,
       2102,
       '新增',
       2,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2179);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2180,
       2102,
       '重置',
       3,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2180);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2181,
       2102,
       '导出',
       4,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理导出按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2181);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2182,
       2102,
       '编辑',
       5,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2182);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2183,
       2102,
       '删除',
       6,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2183);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2185,
       2046,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2185);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2186,
       2046,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2186);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2187,
       2046,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2187);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2188,
       2046,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2188);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2189,
       2046,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2189);






INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2195,
       2059,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2195);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2196,
       2059,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2196);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2197,
       2059,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2197);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2198,
       2059,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2198);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2199,
       2059,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2199);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2200,
       2075,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2200);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2201,
       2075,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2201);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2202,
       2075,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2202);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2203,
       2075,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2203);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2204,
       2075,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2204);






INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2210,
       2077,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2210);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2211,
       2077,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2211);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2212,
       2077,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2212);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2213,
       2077,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2213);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2214,
       2077,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2214);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2215,
       2080,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2215);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2216,
       2080,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2216);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2217,
       2080,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2217);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2218,
       2080,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2218);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2219,
       2080,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2219);






INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2225,
       2088,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2225);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2226,
       2088,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2226);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2227,
       2088,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2227);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2228,
       2088,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2228);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2229,
       2088,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2229);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2230,
       2103,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2230);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2231,
       2103,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2231);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2232,
       2103,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2232);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2233,
       2103,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2233);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2234,
       2103,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2234);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2235,
       2104,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2235);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2236,
       2104,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2236);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2237,
       2104,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2237);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2238,
       2104,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2238);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2239,
       2104,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2239);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2248,
       2079,
       '新增',
       1,
       '0',
       'system',
       '2026-08-26 15:30:57',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据新增按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2248);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2249,
       2079,
       '查询',
       2,
       '0',
       'system',
       '2026-08-26 15:30:57',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据查询按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2249);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2250,
       2079,
       '重置',
       3,
       '0',
       'system',
       '2026-08-26 15:30:57',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据重置按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2250);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2251,
       2079,
       '编辑',
       4,
       '0',
       'system',
       '2026-08-26 15:30:57',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据编辑按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2251);

INSERT INTO `sys_btn` (`id`, `page_id`, `btn_name`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                       `update_time`, `remark`)
SELECT 2252,
       2079,
       '删除',
       5,
       '0',
       'system',
       '2026-08-26 15:30:57',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据删除按钮' WHERE NOT EXISTS (SELECT 1 FROM `sys_btn` WHERE `id` <=> 2252);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 228,
       2001,
       0,
       'id',
       '按钮编号',
       'API',
       '/system/btn/options',
       '[{"name":"pageId","source":"QUERY_FIELD","sourceField":"pageId","required":true}]',
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_btn.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 228);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 229,
       2001,
       0,
       'btnName',
       '按钮名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.btn_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 229);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 230,
       2001,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 230);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 231,
       2001,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 231);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 232,
       2001,
       0,
       'orderNum',
       '排序',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 232);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 233,
       2001,
       0,
       'pageId',
       '绑定页面',
       'API',
       '/system/page/options',
       '[{"name":"systemId","source":"CONTEXT","sourceField":"systemId","required":true}]',
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-21 09:11:43',
       '依据系统页面、接口返回对象及 sys_btn.page_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 233);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 234,
       2001,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 234);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 235,
       2001,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_btn.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 235);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 236,
       2001,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 236);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 237,
       2001,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_btn.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 237);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 238,
       2002,
       0,
       'columnCode',
       '列编码',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.column_code 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 238);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 239,
       2002,
       0,
       'id',
       '列编号',
       'API',
       '/system/column/options',
       '[{"name":"pageId","source":"QUERY_FIELD","sourceField":"pageId","required":true}]',
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_column.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 239);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 240,
       2002,
       0,
       'columnName',
       '列名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.column_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 240);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 241,
       2002,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 241);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 242,
       2002,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 242);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 243,
       2002,
       0,
       'orderNum',
       '排序',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 243);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 244,
       2002,
       0,
       'pageId',
       '绑定页面',
       'API',
       '/system/page/options',
       '[{"name":"systemId","source":"CONTEXT","sourceField":"systemId","required":true}]',
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-21 09:11:43',
       '依据系统页面、接口返回对象及 sys_column.page_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 244);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 245,
       2002,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 245);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 246,
       2002,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_column.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 246);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 247,
       2002,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 247);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 248,
       2002,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_column.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 248);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 249,
       2006,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 249);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 250,
       2006,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 250);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 251,
       2006,
       0,
       'dataSourceKey',
       '数据源键',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.data_source_key 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 251);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 252,
       2006,
       0,
       'driverClassName',
       '驱动类名',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.driver_class_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 252);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 253,
       2006,
       0,
       'id',
       '配置ID',
       'STRING',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_data_source_config.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 253);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 254,
       2006,
       0,
       'maxActive',
       '最大活动连接',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.max_active 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 254);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 255,
       2006,
       0,
       'maxWait',
       '最大等待时间',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.max_wait 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 255);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 256,
       2006,
       0,
       'minIdle',
       '最小空闲连接',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.min_idle 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 256);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 257,
       2006,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 257);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 258,
       2006,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_data_source_config.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 258);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 259,
       2006,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 259);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 260,
       2006,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 260);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 261,
       2006,
       0,
       'url',
       'JDBC连接地址',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.url 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 261);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 262,
       2006,
       0,
       'username',
       '用户名',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_data_source_config.username 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 262);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 263,
       103,
       0,
       'ancestors',
       '祖级列表',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.ancestors 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 263);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 264,
       103,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 264);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 265,
       103,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 265);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 266,
       103,
       0,
       'id',
       '部门编号',
       'API',
       '/system/dept/options',
       NULL,
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_dept.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 266);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 267,
       103,
       0,
       'deptName',
       '部门名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.dept_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 267);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 268,
       103,
       0,
       'email',
       '邮箱',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.email 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 268);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 269,
       103,
       0,
       'leader',
       '负责人',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.leader 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 269);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 270,
       103,
       0,
       'orderNum',
       '排序',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 270);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 271,
       103,
       0,
       'parentId',
       '上级部门',
       'STRING',
       NULL,
       NULL,
       12,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_dept.parent_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 271);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 272,
       103,
       0,
       'phone',
       '电话',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.phone 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 272);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 273,
       103,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_dept.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 273);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 274,
       2003,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 274);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 275,
       2003,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 275);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 276,
       2003,
       0,
       'cssClass',
       '样式属性',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.css_class 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 276);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 277,
       2003,
       0,
       'id',
       '字典编码',
       'STRING',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_dict_data.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 277);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 278,
       2003,
       0,
       'dictLabel',
       '数据标签',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.dict_label 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 278);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 279,
       2003,
       0,
       'dictSort',
       '排序',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.dict_sort 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 279);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 280,
       2003,
       0,
       'dictType',
       '字典类型',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.dict_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 280);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 281,
       2003,
       0,
       'dictValue',
       '数据键值',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.dict_value 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 281);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 282,
       2003,
       0,
       'isDefault',
       '默认值',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.is_default 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 282);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 283,
       2003,
       0,
       'listClass',
       '回显样式',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.list_class 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 283);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 284,
       2003,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_data.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 284);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 285,
       2003,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_dict_data.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 285);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 286,
       105,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_type.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 286);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 287,
       105,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_type.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 287);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 288,
       105,
       0,
       'id',
       '字典编号',
       'API',
       '/system/dict/type/options',
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_dict_type.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 288);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 289,
       105,
       0,
       'dictName',
       '字典名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_type.dict_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 289);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 290,
       105,
       0,
       'dictType',
       '字典类型',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_type.dict_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 290);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 291,
       105,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dict_type.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 291);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 292,
       105,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_dict_type.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 292);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 293,
       116,
       0,
       'apiCode',
       '接口编码',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.api_code 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 293);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 294,
       116,
       0,
       'apiName',
       '接口名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.api_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 294);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 295,
       116,
       0,
       'baseUrl',
       '基础地址',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.base_url 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 295);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 296,
       116,
       0,
       'batchEnabled',
       '分批',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_enabled 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 296);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 297,
       116,
       0,
       'batchNoParam',
       '批次序号参数',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_no_param 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 297);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 298,
       116,
       0,
       'batchParamPosition',
       '批次参数位置',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_param_position 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 298);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 299,
       116,
       0,
       'batchSize',
       '单批数量',
       'STRING',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_size 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 299);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 300,
       116,
       0,
       'batchSizeParam',
       '批次数量参数',
       'STRING',
       NULL,
       NULL,
       17,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_size_param 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 300);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 301,
       116,
       0,
       'batchStartNo',
       '起始批次',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.batch_start_no 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 301);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 302,
       116,
       0,
       'channelCode',
       '系统编码',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.channel_code 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 302);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 303,
       116,
       0,
       'channelName',
       '系统名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.channel_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 303);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 304,
       116,
       0,
       'connectTimeout',
       '连接超时',
       'STRING',
       NULL,
       NULL,
       21,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.connect_timeout 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 304);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 305,
       116,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       24,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 305);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 306,
       116,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       25,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 306);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 307,
       116,
       0,
       'direction',
       '方向',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.direction 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 307);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 308,
       116,
       0,
       'enabled',
       '状态',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.enabled 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 308);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 309,
       116,
       0,
       'id',
       '配置编号',
       'STRING',
       NULL,
       NULL,
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:54:53',
       '依据系统页面、接口返回对象及 sys_integration_api.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 309);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 310,
       116,
       0,
       'maxBatchCount',
       '最大批次数',
       'STRING',
       NULL,
       NULL,
       20,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.max_batch_count 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 310);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 311,
       116,
       0,
       'operationType',
       '类型',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.operation_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 311);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 312,
       116,
       0,
       'readTimeout',
       '读取超时',
       'STRING',
       NULL,
       NULL,
       22,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.read_timeout 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 312);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 313,
       116,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       28,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 313);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 314,
       116,
       0,
       'requestMethod',
       '方式',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.request_method 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 314);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 315,
       116,
       0,
       'requestPath',
       '请求路径',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.request_path 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 315);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 316,
       116,
       0,
       'sortOrder',
       '执行顺序',
       'STRING',
       NULL,
       NULL,
       23,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.sort_order 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 316);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 317,
       116,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       26,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 317);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 318,
       116,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       27,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_integration_api.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 318);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 332,
       501,
       0,
       'accessTime',
       '访问时间',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_logininfor.access_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 332);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 333,
       501,
       0,
       'id',
       '访问编号',
       'STRING',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_logininfor.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 333);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 334,
       501,
       0,
       'ipaddr',
       '地址',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_logininfor.ipaddr 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 334);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 335,
       501,
       0,
       'msg',
       '描述',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_logininfor.msg 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 335);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 336,
       501,
       0,
       'status',
       '登录状态',
       'ENUM',
       'BusinessStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_logininfor.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 336);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 337,
       501,
       0,
       'userName',
       '用户名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_logininfor.user_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 337);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 338,
       102,
       0,
       'component',
       '组件路径',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.component 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 338);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 339,
       102,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       21,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 339);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 340,
       102,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       22,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 340);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 341,
       102,
       0,
       'icon',
       '图标',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.icon 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 341);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 342,
       102,
       0,
       'isCache',
       '缓存',
       'STRING',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.is_cache 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 342);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 343,
       102,
       0,
       'isFrame',
       '外链',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.is_frame 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 343);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 344,
       102,
       0,
       'id',
       '菜单编号',
       'STRING',
       NULL,
       NULL,
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_menu.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 344);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 345,
       102,
       0,
       'menuName',
       '菜单名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.menu_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 345);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 346,
       102,
       0,
       'menuType',
       '菜单类型',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.menu_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 346);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 347,
       102,
       0,
       'orderNum',
       '排序',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 347);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 348,
       102,
       0,
       'parentId',
       '上级菜单',
       'API',
       '/system/menu/options',
       '',
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-21 09:11:43',
       '依据系统页面、接口返回对象及 sys_menu.parent_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 348);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 349,
       102,
       0,
       'path',
       '路由地址',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.path 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 349);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 350,
       102,
       0,
       'query',
       '路由参数',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.query 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 350);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 351,
       102,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       25,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 351);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 352,
       102,
       0,
       'routeName',
       '路由名称',
       'STRING',
       NULL,
       NULL,
       17,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.route_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 352);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 353,
       102,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_menu.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 353);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 354,
       102,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       23,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 354);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 355,
       102,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       24,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 355);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 356,
       102,
       0,
       'visible',
       '显示',
       'STRING',
       NULL,
       NULL,
       20,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_menu.visible 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 356);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 357,
       107,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 357);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 358,
       107,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 358);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 359,
       107,
       0,
       'noticeContent',
       '内容摘要',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.notice_content 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 359);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 360,
       107,
       0,
       'id',
       '公告编号',
       'API',
       '/system/notice/options',
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_notice.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 360);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 361,
       107,
       0,
       'noticeTitle',
       '公告标题',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.notice_title 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 361);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 362,
       107,
       0,
       'noticeType',
       '类型',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.notice_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 362);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 363,
       107,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 363);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 364,
       107,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_notice.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 364);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 365,
       107,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 365);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 366,
       107,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_notice.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 366);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 367,
       500,
       0,
       'businessType',
       '业务类型',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.business_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 367);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 368,
       500,
       0,
       'costTime',
       '耗时',
       'STRING',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.cost_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 368);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 369,
       500,
       0,
       'deptName',
       '部门名称',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.dept_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 369);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 370,
       500,
       0,
       'errorMsg',
       '错误消息',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.error_msg 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 370);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 371,
       500,
       0,
       'method',
       '方法名称',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.method 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 371);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 372,
       500,
       0,
       'operatorType',
       '操作类别',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.operator_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 372);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 373,
       500,
       0,
       'id',
       '日志编号',
       'STRING',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_oper_log.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 373);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 374,
       500,
       0,
       'operIp',
       '地址',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.oper_ip 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 374);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 375,
       500,
       0,
       'operName',
       '操作人员',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.oper_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 375);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 376,
       500,
       0,
       'operTime',
       '操作时间',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.oper_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 376);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 377,
       500,
       0,
       'operUrl',
       '请求地址',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.oper_url 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 377);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 378,
       500,
       0,
       'requestMethod',
       '请求方式',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.request_method 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 378);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 379,
       500,
       0,
       'status',
       '状态',
       'ENUM',
       'BusinessStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_oper_log.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 379);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 380,
       500,
       0,
       'title',
       '系统模块',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_oper_log.title 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 380);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 381,
       2000,
       0,
       'component',
       '组件路径',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.component 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 381);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 382,
       2000,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       21,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 382);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 383,
       2000,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       22,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 383);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 384,
       2000,
       0,
       'icon',
       '图标',
       'STRING',
       NULL,
       NULL,
       20,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.icon 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 384);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 385,
       2000,
       0,
       'isCache',
       '缓存',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.is_cache 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 385);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 386,
       2000,
       0,
       'isFrame',
       '外链',
       'STRING',
       NULL,
       NULL,
       17,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.is_frame 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 386);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 387,
       2000,
       0,
       'menuId',
       '菜单编号',
       'API',
       '/system/menu/options',
       '[{"name":"systemId","source":"CONTEXT","sourceField":"systemId","required":true}]',
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-21 09:11:43',
       '依据系统页面、接口返回对象及 sys_menu_page.menu_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 387);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 388,
       2000,
       0,
       'orderNum',
       '排序',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 388);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 389,
       2000,
       0,
       'id',
       '页面编号',
       'STRING',
       NULL,
       NULL,
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_page.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 389);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 390,
       2000,
       0,
       'pageName',
       '页面名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.page_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 390);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 391,
       2000,
       0,
       'parentId',
       '父页面',
       'API',
       '/system/page/options',
       '[{"name":"systemId","source":"CONTEXT","sourceField":"systemId","required":true}]',
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-21 09:11:43',
       '依据系统页面、接口返回对象及 sys_page.parent_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 391);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 392,
       2000,
       0,
       'path',
       '路由地址',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.path 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 392);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 393,
       2000,
       0,
       'query',
       '路由参数',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.query 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 393);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 394,
       2000,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       25,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 394);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 395,
       2000,
       0,
       'routeName',
       '路由名称',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.route_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 395);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 396,
       2000,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_page.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 396);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 397,
       2000,
       0,
       'systemId',
       '系统编号',
       'API',
       '/system/system/options',
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 16:11:17',
       '依据系统页面、接口返回对象及 sys_menu_page.system_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 397);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 398,
       2000,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       23,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 398);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 399,
       2000,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       24,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 399);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 400,
       2000,
       0,
       'visible',
       '显示',
       'STRING',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_page.visible 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 400);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 401,
       104,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 401);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 402,
       104,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 402);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 403,
       104,
       0,
       'postCode',
       '岗位编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.post_code 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 403);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 404,
       104,
       0,
       'id',
       '岗位编号',
       'API',
       '/system/post/options',
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_post.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 404);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 405,
       104,
       0,
       'postName',
       '岗位名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.post_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 405);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 406,
       104,
       0,
       'postSort',
       '岗位顺序',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.post_sort 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 406);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 407,
       104,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_post.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 407);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 408,
       104,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_post.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 408);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 409,
       101,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 409);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 410,
       101,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 410);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 411,
       101,
       0,
       'dataScope',
       '数据范围',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.data_scope 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 411);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 412,
       101,
       0,
       'deptCheckStrictly',
       '部门级联',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.dept_check_strictly 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 412);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 413,
       101,
       0,
       'menuCheckStrictly',
       '菜单级联',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.menu_check_strictly 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 413);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 414,
       101,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 414);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 415,
       101,
       0,
       'id',
       '角色编号',
       'API',
       '/system/role/options',
       NULL,
       11,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_role.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 415);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 416,
       101,
       0,
       'roleKey',
       '权限字符',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.role_key 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 416);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 417,
       101,
       0,
       'roleName',
       '角色名称',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.role_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 417);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 418,
       101,
       0,
       'roleSort',
       '显示顺序',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.role_sort 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 418);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 419,
       101,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_role.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 419);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 420,
       101,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       17,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 420);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 421,
       101,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_role.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 421);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 422,
       2005,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 422);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 423,
       2005,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 423);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 424,
       2005,
       0,
       'dataSourceKey',
       '数据源键',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.data_source_key 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 424);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 425,
       2005,
       0,
       'orderNum',
       '显示顺序',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.order_num 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 425);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 426,
       2005,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 426);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 427,
       2005,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_tenant.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 427);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 428,
       2005,
       0,
       'tenantCode',
       '租户编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.tenant_code 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 428);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 429,
       2005,
       0,
       'id',
       '租户ID',
       'STRING',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_tenant.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 429);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 430,
       2005,
       0,
       'tenantName',
       '租户名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.tenant_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 430);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 431,
       2005,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 431);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 432,
       2005,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_tenant.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 432);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 433,
       100,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.create_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 433);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 434,
       100,
       0,
       'createTime',
       '创建时间',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.create_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 434);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 435,
       100,
       0,
       'deptId',
       '部门编号',
       'API',
       '/system/dept/options',
       NULL,
       11,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 16:11:17',
       '依据系统页面、接口返回对象及 sys_user.dept_id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 435);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 436,
       100,
       0,
       'deptName',
       '部门',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_dept.dept_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 436);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 437,
       100,
       0,
       'email',
       '邮箱',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.email 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 437);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 438,
       100,
       0,
       'loginDate',
       '最后登录时间',
       'STRING',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.login_date 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 438);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 439,
       100,
       0,
       'loginIp',
       '最后登录IP',
       'STRING',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.login_ip 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 439);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 440,
       100,
       0,
       'nickName',
       '昵称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.nick_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 440);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 441,
       100,
       0,
       'phonenumber',
       '手机号码',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.phonenumber 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 441);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 442,
       100,
       0,
       'pwdUpdateDate',
       '密码更新时间',
       'STRING',
       NULL,
       NULL,
       17,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.pwd_update_date 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 442);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 443,
       100,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       21,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.remark 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 443);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 444,
       100,
       0,
       'sex',
       '性别',
       'ENUM',
       'UserSex',
       NULL,
       14,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_user.sex 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 444);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 445,
       100,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       6,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-20 14:43:18',
       '依据系统页面、接口返回对象及 sys_user.status 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 445);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 446,
       100,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.update_by 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 446);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 447,
       100,
       0,
       'updateTime',
       '更新时间',
       'STRING',
       NULL,
       NULL,
       20,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.update_time 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 447);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 448,
       100,
       0,
       'id',
       '用户编号',
       'API',
       '/system/user/options',
       NULL,
       1,
       '1',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-10-16 10:52:13',
       '依据系统页面、接口返回对象及 sys_user.id 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 448);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 449,
       100,
       0,
       'userName',
       '用户名',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.user_name 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 449);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 450,
       100,
       0,
       'userType',
       '用户类型',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-17 11:07:50',
       'system',
       '2026-08-17 11:07:50',
       '依据系统页面、接口返回对象及 sys_user.user_type 同步' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 450);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 483,
       2007,
       0,
       'ruleCode',
       '规则编码',
       'STRING',
       NULL,
       NULL,
       1,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 483);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 484,
       2007,
       0,
       'ruleName',
       '规则名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 484);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 485,
       2007,
       0,
       'expression',
       '公式',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 485);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 486,
       2007,
       0,
       'resultType',
       '返回类型',
       'ENUM',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 486);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 487,
       2007,
       0,
       'inputDefinitions',
       '参数数量',
       'NUMBER',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 487);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 488,
       2007,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-20 14:43:18',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 488);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 489,
       2007,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 489);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 490,
       2007,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 490);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 491,
       2007,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 491);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 492,
       2007,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 492);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 493,
       2007,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 493);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 498,
       2007,
       0,
       'decimalScale',
       '小数位数',
       'NUMBER',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-19 15:32:02',
       'system',
       '2026-08-19 15:44:05',
       '数字结果保留的小数位数' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 498);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 499,
       2008,
       0,
       'address',
       '地址',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 499);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 500,
       2008,
       0,
       'contactPhone',
       '联系方式',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 500);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 501,
       2008,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 501);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 502,
       2008,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 502);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 503,
       2008,
       0,
       'customerCode',
       '客户编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 503);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 504,
       2008,
       0,
       'customerLevel',
       '客户等级',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 504);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 505,
       2008,
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 505);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 506,
       2008,
       0,
       'id',
       '客户标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 506);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 507,
       2008,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 507);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 508,
       2008,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 508);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 509,
       2008,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 509);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 510,
       2008,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 510);











INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 521,
       2010,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 521);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 522,
       2010,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 522);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 523,
       2010,
       0,
       'id',
       '物料规格标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 523);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 524,
       2010,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 524);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 525,
       2010,
       0,
       'itemId',
       '物料标识',
       'API',
       '/basic-data/item/options/label-value',
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 525);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 526,
       2010,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 526);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 527,
       2010,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 527);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 528,
       2010,
       0,
       'specification',
       '规格',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 528);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 529,
       2010,
       0,
       'specificationData',
       '规格数据',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 529);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 530,
       2010,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 530);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 531,
       2010,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 531);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 532,
       2010,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 532);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 533,
       2011,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 533);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 534,
       2011,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 534);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 535,
       2011,
       0,
       'effectiveTime',
       '生效时间',
       'DATETIME',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 535);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 536,
       2011,
       0,
       'id',
       '替代关系标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 536);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 537,
       2011,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 537);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 538,
       2011,
       0,
       'itemId',
       '物料标识',
       'API',
       '/basic-data/item/options/label-value',
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 538);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 539,
       2011,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 539);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 540,
       2011,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 540);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 541,
       2011,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 541);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 542,
       2011,
       0,
       'substituteItemCode',
       '替代料代码',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 542);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 543,
       2011,
       0,
       'substituteItemId',
       '替代料标识',
       'API',
       '/basic-data/item/options/label-value',
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 543);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 544,
       2011,
       0,
       'substituteItemName',
       '替代料名称',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 544);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 545,
       2011,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 545);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 546,
       2011,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 546);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 547,
       2012,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       18,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 547);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 548,
       2012,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       19,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 548);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 549,
       2012,
       0,
       'customSpecEnabled',
       '自定义规格',
       'BOOLEAN',
       NULL,
       NULL,
       16,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 549);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 550,
       2012,
       0,
       'grade',
       '等级',
       'NUMBER',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 550);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 551,
       2012,
       0,
       'id',
       '物料标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 551);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 552,
       2012,
       0,
       'keyMaterial',
       '关键物料',
       'BOOLEAN',
       NULL,
       NULL,
       15,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 552);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 553,
       2012,
       0,
       'manufacturingCycle',
       '制造周期',
       'NUMBER',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 553);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 554,
       2012,
       0,
       'manufacturingEnabled',
       '制造属性',
       'BOOLEAN',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 554);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 555,
       2012,
       0,
       'materialCategory',
       '物料类别',
       'ENUM',
       'MaterialCategory',
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:32:11',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 555);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 556,
       2012,
       0,
       'materialCode',
       '物料代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 556);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 557,
       2012,
       0,
       'materialName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 557);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 558,
       2012,
       0,
       'packagingType',
       '包装类型',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 558);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 559,
       2012,
       0,
       'itemGroupCode',
       '物料组代码',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 559);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 560,
       2012,
       0,
       'itemGroupId',
       '物料组标识',
       'API',
       '/basic-data/itemGroup/options/label-value',
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 560);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 561,
       2012,
       0,
       'itemGroupName',
       '物料组名称',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 561);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 562,
       2012,
       0,
       'purchasingCycle',
       '采购周期',
       'NUMBER',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 562);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 563,
       2012,
       0,
       'purchasingEnabled',
       '采购属性',
       'BOOLEAN',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 563);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 564,
       2012,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       22,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 564);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 565,
       2012,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       17,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 565);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 566,
       2012,
       0,
       'unit',
       '计量单位',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 566);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 567,
       2012,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       20,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 567);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 568,
       2012,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       21,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 568);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 569,
       2013,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 569);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 570,
       2013,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 570);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 571,
       2013,
       0,
       'id',
       '组织标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 571);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 572,
       2013,
       0,
       'orgCode',
       '组织代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 572);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 573,
       2013,
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 573);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 574,
       2013,
       0,
       'parentId',
       '上级组织',
       'API',
       '/basic-data/organization/options/label-value',
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 574);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 575,
       2013,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 575);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 576,
       2013,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 576);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 577,
       2013,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 577);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 578,
       2013,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 578);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 579,
       2014,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 579);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 580,
       2014,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 580);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 581,
       2014,
       0,
       'id',
       '物料组规格标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 581);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 582,
       2014,
       0,
       'itemGroupCode',
       '物料组代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 582);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 583,
       2014,
       0,
       'itemGroupId',
       '物料组标识',
       'API',
       '/basic-data/itemGroup/options/label-value',
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 583);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 584,
       2014,
       0,
       'itemGroupName',
       '物料组名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 584);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 585,
       2014,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 585);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 586,
       2014,
       0,
       'specification',
       '规格',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 586);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 587,
       2014,
       0,
       'specificationData',
       '规格数据',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 587);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 588,
       2014,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 588);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 589,
       2014,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 589);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 590,
       2014,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 590);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 591,
       2015,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 591);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 592,
       2015,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 592);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 593,
       2015,
       0,
       'customSpecEnabled',
       '自定义规格',
       'BOOLEAN',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 593);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 594,
       2015,
       0,
       'id',
       '物料组标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 594);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 595,
       2015,
       0,
       'itemGroupCode',
       '物料组代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 595);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 596,
       2015,
       0,
       'itemGroupName',
       '物料组名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 596);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 597,
       2015,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 597);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 598,
       2015,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 598);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 599,
       2015,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 599);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 600,
       2015,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 600);






















INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 622,
       2018,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 622);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 623,
       2018,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 623);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 624,
       2018,
       0,
       'id',
       '仓库标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-10-16 10:54:53',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 624);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 625,
       2018,
       0,
       'orgCode',
       '组织代码',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 625);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 626,
       2018,
       0,
       'orgId',
       '组织标识',
       'API',
       '/basic-data/organization/options/label-value',
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 15:42:48',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 626);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 627,
       2018,
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 627);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 628,
       2018,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 628);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 629,
       2018,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 14:43:18',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 629);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 630,
       2018,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 630);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 631,
       2018,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 631);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 632,
       2018,
       0,
       'warehouseAddress',
       '仓库地址',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 632);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 633,
       2018,
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 633);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 634,
       2018,
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 13:20:41',
       'system',
       '2026-08-20 13:20:41',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 634);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 754,
       2038,
       0,
       'id',
       '系统编号',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-10-16 10:54:53',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 754);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 755,
       2038,
       0,
       'systemCode',
       '系统编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 755);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 756,
       2038,
       0,
       'systemName',
       '系统名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 756);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 757,
       2038,
       0,
       'systemType',
       '系统类型',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 757);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 758,
       2038,
       0,
       'icon',
       '图标',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 758);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 759,
       2038,
       0,
       'path',
       '路由路径',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 759);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 760,
       2038,
       0,
       'orderNum',
       '显示顺序',
       'NUMBER',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 760);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 761,
       2038,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       8,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 761);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 762,
       2038,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 762);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 763,
       2038,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 763);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 764,
       2038,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 764);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 765,
       2038,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 765);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 766,
       2038,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-20 17:22:48',
       'system',
       '2026-08-20 17:22:48',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 766);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 769,
       2102,
       0,
       'id',
       '系统编号',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-10-16 10:52:13',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 769);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 770,
       2102,
       0,
       'systemCode',
       '系统编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 770);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 771,
       2102,
       0,
       'systemName',
       '系统名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 771);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 772,
       2102,
       0,
       'systemType',
       '系统类型',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 772);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 773,
       2102,
       0,
       'icon',
       '图标',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 773);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 774,
       2102,
       0,
       'path',
       '路由路径',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 774);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 775,
       2102,
       0,
       'orderNum',
       '显示顺序',
       'NUMBER',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 775);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 776,
       2102,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       8,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 776);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 777,
       2102,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 777);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 778,
       2102,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 778);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 779,
       2102,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 779);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 780,
       2102,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 780);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 781,
       2102,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '系统模块管理页面字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 781);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 784,
       2046,
       0,
       'address',
       '地址',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 784);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 785,
       2046,
       0,
       'contactPhone',
       '联系方式',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 785);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 786,
       2046,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 786);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 787,
       2046,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 787);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 788,
       2046,
       0,
       'customerCode',
       '客户编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 788);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 789,
       2046,
       0,
       'customerLevel',
       '客户等级',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 789);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 790,
       2046,
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 790);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 791,
       2046,
       0,
       'id',
       '客户标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 791);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 792,
       2046,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 792);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 793,
       2046,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 793);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 794,
       2046,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 794);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 795,
       2046,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '客户管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 795);











INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 806,
       2059,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       91,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='createBy');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 807,
       2059,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       92,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='createTime');



INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 810,
       2059,
       0,
       'id',
       '物料标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料主数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 810);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 811,
       2059,
       0,
       'criticalItemFlag',
       '关键物料',
       'BOOLEAN',
       NULL,
       16,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='criticalItemFlag');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 812,
       2059,
       0,
       'mfgLeadTimeDays',
       '制造周期（天）',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='mfgLeadTimeDays');


INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 814,
       2059,
       0,
       'itemCategory',
       '物料类别',
       'ENUM',
       'MaterialCategory',
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='itemCategory');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 815,
       2059,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='itemCode');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 816,
       2059,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='itemName');



INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 819,
       2059,
       0,
       'itemFamilyId',
       '物料组',
       'API',
       '/basic-data/itemGroup/labelValueOptions',
       3,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='itemFamilyId');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 820,
       2059,
       0,
       'itemFamilyName',
       '物料组名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='itemFamilyName');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 821,
       2059,
       0,
       'purLeadTimeDays',
       '采购周期（天）',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='purLeadTimeDays');


INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 823,
       2059,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       95,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='remark');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 824,
       2059,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       90,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='status');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 825,
       2059,
       0,
       'uom',
       '计量单位',
       'API',
       '/system/dict/data/options/item_uom',
       5,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='uom');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 826,
       2059,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       93,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='updateBy');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 827,
       2059,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       94,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='updateTime');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 828,
       2075,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 828);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 829,
       2075,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 829);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 830,
       2075,
       0,
       'customSpecEnabled',
       '自定义规格',
       'BOOLEAN',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 830);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 831,
       2075,
       0,
       'id',
       '物料组标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 831);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 832,
       2075,
       0,
       'itemGroupCode',
       '物料组代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 832);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 833,
       2075,
       0,
       'itemGroupName',
       '物料组名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 833);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 834,
       2075,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 834);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 835,
       2075,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 835);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 836,
       2075,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 836);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 837,
       2075,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 837);












INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 849,
       2077,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 849);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 850,
       2077,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 850);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 851,
       2077,
       0,
       'id',
       '组织标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 851);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 852,
       2077,
       0,
       'orgCode',
       '组织代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 852);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 853,
       2077,
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 853);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 854,
       2077,
       0,
       'parentId',
       '上级组织',
       'NUMBER',
       NULL,
       NULL,
       4,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 854);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 855,
       2077,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 855);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 856,
       2077,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 856);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 857,
       2077,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 857);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 858,
       2077,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '组织管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 858);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 859,
       2080,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 859);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 860,
       2080,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 860);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 861,
       2080,
       0,
       'effectiveTime',
       '生效时间',
       'DATETIME',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 861);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 862,
       2080,
       0,
       'id',
       '替代关系标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 862);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 863,
       2080,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 863);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 864,
       2080,
       0,
       'itemId',
       '物料标识',
       'NUMBER',
       NULL,
       NULL,
       2,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 864);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 865,
       2080,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 865);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 866,
       2080,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 866);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 867,
       2080,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 867);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 868,
       2080,
       0,
       'substituteItemCode',
       '替代料代码',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 868);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 869,
       2080,
       0,
       'substituteItemId',
       '替代料标识',
       'NUMBER',
       NULL,
       NULL,
       5,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 869);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 870,
       2080,
       0,
       'substituteItemName',
       '替代料名称',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 870);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 871,
       2080,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 871);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 872,
       2080,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料替代料页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 872);











INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 883,
       2088,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 883);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 884,
       2088,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 884);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 885,
       2088,
       0,
       'id',
       '仓库标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 885);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 886,
       2088,
       0,
       'orgCode',
       '组织代码',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 886);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 887,
       2088,
       0,
       'orgId',
       '组织标识',
       'NUMBER',
       NULL,
       NULL,
       4,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 887);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 888,
       2088,
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 888);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 889,
       2088,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 889);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 890,
       2088,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 890);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 891,
       2088,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 891);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 892,
       2088,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 892);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 893,
       2088,
       0,
       'warehouseAddress',
       '仓库地址',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 893);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 894,
       2088,
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 894);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 895,
       2088,
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '仓库管理页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 895);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 896,
       2103,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 896);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 897,
       2103,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 897);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 898,
       2103,
       0,
       'id',
       '物料规格标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 898);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 899,
       2103,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 899);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 900,
       2103,
       0,
       'itemId',
       '物料标识',
       'NUMBER',
       NULL,
       NULL,
       2,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 900);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 901,
       2103,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 901);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 902,
       2103,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 902);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 903,
       2103,
       0,
       'specification',
       '规格',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 903);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 904,
       2103,
       0,
       'specificationData',
       '规格数据',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 904);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 905,
       2103,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 905);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 906,
       2103,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 906);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 907,
       2103,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 907);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 908,
       2104,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 908);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 909,
       2104,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 909);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 910,
       2104,
       0,
       'id',
       '物料组规格标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 910);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 911,
       2104,
       0,
       'itemGroupCode',
       '物料组代码',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 911);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 912,
       2104,
       0,
       'itemGroupId',
       '物料组标识',
       'NUMBER',
       NULL,
       NULL,
       2,
       '1',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-10-16 10:52:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 912);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 913,
       2104,
       0,
       'itemGroupName',
       '物料组名称',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 913);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 914,
       2104,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 914);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 915,
       2104,
       0,
       'specification',
       '规格',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 915);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 916,
       2104,
       0,
       'specificationData',
       '规格数据',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 916);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 917,
       2104,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       7,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 917);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 918,
       2104,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 918);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 919,
       2104,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 919);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1039,
       2103,
       0,
       'materialSource',
       '物料来源',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 14:43:23',
       '',
       NULL,
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1039);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1040,
       2103,
       0,
       'materialType',
       '物料类型',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 14:43:23',
       '',
       NULL,
       '物料规格页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1040);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1042,
       2059,
       0,
       'maintainValidTo',
       '维护有效期止',
       'DATE',
       NULL,
       10,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='maintainValidTo');

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `order_num`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1043,
       2059,
       0,
       'maintainValidFrom',
       '维护有效期起',
       'DATE',
       NULL,
       9,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `page_id`=2059 AND `column_code`='maintainValidFrom');


INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1045,
       2079,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1045);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1046,
       2079,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1046);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1047,
       2079,
       0,
       'id',
       'BOM标识',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-10-16 10:52:13',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1047);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1048,
       2079,
       0,
       'materialCode',
       '物料编码',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1048);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1049,
       2079,
       0,
       'materialName',
       '物料名称',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1049);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1050,
       2079,
       0,
       'parentMaterialCode',
       '父件编码',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1050);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1051,
       2079,
       0,
       'parentMaterialName',
       '父件名称',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1051);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1052,
       2079,
       0,
       'quantity',
       '数量',
       'NUMBER',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1052);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1053,
       2079,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1053);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1054,
       2079,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       NULL,
       9,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1054);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1055,
       2079,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1055);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1056,
       2079,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1056);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1057,
       2079,
       0,
       'version',
       '版本号',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-08-26 15:30:58',
       'system',
       '2026-08-26 15:30:58',
       '标准BOM数据页面列权限' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1057);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1060,
       2106,
       0,
       'id',
       '发件箱ID',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-09-03 15:48:43',
       'system',
       '2026-10-16 10:52:13',
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1060);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1061,
       2106,
       0,
       'messageId',
       '消息ID',
       'STRING',
       NULL,
       NULL,
       2,
       '1',
       'system',
       '2026-09-03 15:48:43',
       'system',
       '2026-10-16 10:52:13',
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1061);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1062,
       2106,
       0,
       'businessType',
       '业务类型',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1062);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1063,
       2106,
       0,
       'topic',
       '主题',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1063);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1064,
       2106,
       0,
       'channel',
       '通道',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1064);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1065,
       2106,
       0,
       'status',
       '状态',
       'ENUM',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1065);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1066,
       2106,
       0,
       'retryCount',
       '重发次数',
       'NUMBER',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1066);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1067,
       2106,
       0,
       'errorMessage',
       '错误信息',
       'STRING',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1067);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1068,
       2106,
       0,
       'consumedTime',
       '消费时间',
       'DATETIME',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1068);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1069,
       2106,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '消息日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1069);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1075,
       2107,
       0,
       'id',
       '日志编号',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-09-03 15:48:43',
       'system',
       '2026-10-16 10:52:13',
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1075);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1076,
       2107,
       0,
       'businessType',
       '业务类型',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1076);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1077,
       2107,
       0,
       'operationType',
       '操作类型',
       'ENUM',
       'FileOperationType',
       NULL,
       3,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1077);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1078,
       2107,
       0,
       'status',
       '状态',
       'ENUM',
       'FileOperationStatus',
       NULL,
       4,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1078);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1079,
       2107,
       0,
       'storageType',
       '存储方式',
       'STRING',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1079);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1080,
       2107,
       0,
       'fileName',
       '文件名称',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1080);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1081,
       2107,
       0,
       'fileKey',
       '文件标识',
       'STRING',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1081);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1082,
       2107,
       0,
       'fileSize',
       '文件大小',
       'NUMBER',
       NULL,
       NULL,
       8,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1082);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1083,
       2107,
       0,
       'totalCount',
       '总数量',
       'NUMBER',
       NULL,
       NULL,
       9,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1083);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1084,
       2107,
       0,
       'successCount',
       '成功数量',
       'NUMBER',
       NULL,
       NULL,
       10,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1084);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1085,
       2107,
       0,
       'errorCount',
       '失败数量',
       'NUMBER',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1085);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1086,
       2107,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1086);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1087,
       2107,
       0,
       'costTime',
       '耗时',
       'NUMBER',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1087);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1088,
       2107,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       14,
       '0',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '上传文件日志返回字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1088);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1090,
       102,
       0,
       'systemId',
       '所属系统',
       'API',
       '/system/system/options',
       NULL,
       26,
       '0',
       'system',
       '2026-09-11 14:33:03',
       'system',
       '2026-09-11 14:33:03',
       '菜单管理系统筛选字段' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1090);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1153,
       106,
       0,
       'id',
       '参数编号',
       'NUMBER',
       NULL,
       NULL,
       1,
       '1',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-10-16 10:52:13',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1153);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1154,
       106,
       0,
       'configName',
       '参数名称',
       'STRING',
       NULL,
       NULL,
       2,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1154);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1155,
       106,
       0,
       'configKey',
       '参数键名',
       'STRING',
       NULL,
       NULL,
       3,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1155);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1156,
       106,
       0,
       'configValue',
       '参数键值',
       'STRING',
       NULL,
       NULL,
       4,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1156);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1157,
       106,
       0,
       'configType',
       '系统内置',
       'ENUM',
       NULL,
       NULL,
       5,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1157);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1158,
       106,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       NULL,
       6,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1158);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1159,
       106,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       NULL,
       7,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1159);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1160,
       106,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       NULL,
       11,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1160);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1161,
       106,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       NULL,
       12,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1161);

INSERT INTO `sys_column` (`id`, `page_id`, `parent_id`, `column_code`, `column_name`, `data_type`, `data_source`,
                          `data_source_params`, `order_num`, `status`, `create_by`, `create_time`, `update_by`,
                          `update_time`, `remark`)
SELECT 1162,
       106,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       NULL,
       13,
       '0',
       'system',
       '2026-09-29 10:34:37',
       'system',
       '2026-09-29 10:58:20',
       '参数设置页面列权限元数据修复' WHERE NOT EXISTS (SELECT 1 FROM `sys_column` WHERE `id` <=> 1162);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       '系统管理',
       0,
       1,
       'system',
       1,
       0,
       '0',
       '0',
       '',
       'system',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '系统管理目录' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 1);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 3,
       '系统工具',
       0,
       3,
       'tool',
       1,
       0,
       '0',
       '0',
       '',
       'tool',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '系统工具目录' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 3);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 108,
       '日志管理',
       0,
       4,
       'log',
       1,
       0,
       '0',
       '0',
       '',
       'log',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '日志管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 108);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2071,
       '算法运算管理',
       0,
       4,
       'ibp-algorithm-operation',
       1,
       0,
       '0',
       '0',
       NULL,
       'calculator',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 算法运算管理一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2071);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2072,
       '基础数据管理',
       0,
       1,
       'ibp-basic-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'database',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 基础数据管理一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2072);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2073,
       '需求数据管理',
       0,
       2,
       'ibp-demand-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'clipboard-list',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 需求数据管理一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2073);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2074,
       '计划数据管理',
       0,
       5,
       'ibp-planning-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'chart-gantt',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 计划数据管理一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2074);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2075,
       '计划多版本对比',
       0,
       6,
       'ibp-planning-version',
       1,
       0,
       '0',
       '0',
       NULL,
       'git-compare',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 计划多版本对比一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2075);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2076,
       '计划数据预警',
       0,
       7,
       'ibp-planning-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'triangle-alert',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 计划数据预警一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2076);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2077,
       '供应数据管理',
       0,
       3,
       'ibp-supply-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'truck',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 供应数据管理一级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2077);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2078,
       '标准工艺数据',
       2072,
       6,
       'ibp-standard-process-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'workflow',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 标准工艺数据二级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2078);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2079,
       '物料/设备/工具关系',
       2072,
       10,
       'ibp-resource-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'share-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料/设备/工具关系二级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2079);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2080,
       '物料主数据',
       2072,
       4,
       'ibp-material-master-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'package',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料主数据二级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2080);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2081,
       '财务信息',
       2072,
       11,
       'ibp-financial-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'circle-dollar-sign',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 财务信息二级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2081);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `order_num`, `path`, `is_frame`, `is_cache`, `visible`,
                        `status`, `perms`, `icon`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 2082,
       '设备和工具信息',
       2072,
       9,
       'ibp-equipment-tool-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'wrench',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 设备和工具信息二级菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_menu` WHERE `id` <=> 2082);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       100 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 100);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       101 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 101);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       102 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 102);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       103 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 103);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       104 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 104);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       105 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 105);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       106 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 106);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       107 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 107);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2000 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2000);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2001 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2001);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2002 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2002);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2003 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2003);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2005 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2005);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2038 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2038);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 1,
       2102 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 1 AND `page_id` <=> 2102);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 3,
       116 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 3 AND `page_id` <=> 116);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 3,
       2006 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 3 AND `page_id` <=> 2006);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 3,
       2007 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 3 AND `page_id` <=> 2007);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 108,
       500 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 108 AND `page_id` <=> 500);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 108,
       501 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 108 AND `page_id` <=> 501);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 108,
       2106 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 108 AND `page_id` <=> 2106);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 108,
       2107 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 108 AND `page_id` <=> 2107);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2071,
       2039 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2071 AND `page_id` <=> 2039);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2071,
       2042 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2071 AND `page_id` <=> 2042);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2071,
       2071 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2071 AND `page_id` <=> 2071);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2046 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2046);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2063 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2063);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2066 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2066);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2077 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2077);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2079 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2079);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2072,
       2088 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2072 AND `page_id` <=> 2088);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2073,
       2048 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2073 AND `page_id` <=> 2048);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2073,
       2049 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2073 AND `page_id` <=> 2049);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2073,
       2055 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2073 AND `page_id` <=> 2055);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2073,
       2068 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2073 AND `page_id` <=> 2068);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2073,
       2070 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2073 AND `page_id` <=> 2070);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2041 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2041);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2044 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2044);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2051 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2051);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2056 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2056);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2057 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2057);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2060 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2060);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2067 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2067);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2069 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2069);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2083 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2083);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2074,
       2086 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2074 AND `page_id` <=> 2086);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2075,
       2072 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2075 AND `page_id` <=> 2072);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2075,
       2087 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2075 AND `page_id` <=> 2087);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2047 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2047);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2053 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2053);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2058 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2058);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2064 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2064);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2084 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2084);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2076,
       2089 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2076 AND `page_id` <=> 2089);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2077,
       2040 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2077 AND `page_id` <=> 2040);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2077,
       2050 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2077 AND `page_id` <=> 2050);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2077,
       2062 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2077 AND `page_id` <=> 2062);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2077,
       2081 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2077 AND `page_id` <=> 2081);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2077,
       2082 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2077 AND `page_id` <=> 2082);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2078,
       2073 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2078 AND `page_id` <=> 2073);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2078,
       2074 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2078 AND `page_id` <=> 2074);


INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2079,
       2054 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2079 AND `page_id` <=> 2054);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2079,
       2061 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2079 AND `page_id` <=> 2061);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2079,
       2065 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2079 AND `page_id` <=> 2065);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2080,
       2059 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2080 AND `page_id` <=> 2059);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2080,
       2075 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2080 AND `page_id` <=> 2075);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2080,
       2080 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2080 AND `page_id` <=> 2080);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2081,
       2043 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2081 AND `page_id` <=> 2043);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2081,
       2045 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2081 AND `page_id` <=> 2045);

INSERT INTO `sys_menu_page` (`menu_id`, `page_id`)
SELECT 2081,
       2078 WHERE NOT EXISTS (SELECT 1 FROM `sys_menu_page` WHERE `menu_id` <=> 2081 AND `page_id` <=> 2078);



INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 100,
       0,
       '用户管理',
       1,
       'user',
       'system/user/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:user:list',
       'user',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '用户管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 100);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 101,
       0,
       '角色管理',
       2,
       'role',
       'system/role/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:role:list',
       'peoples',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '角色管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 101);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 102,
       0,
       '菜单管理',
       3,
       'menu',
       'system/menu/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:menu:list',
       'tree-table',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '菜单管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 102);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 103,
       0,
       '部门管理',
       4,
       'dept',
       'system/dept/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:dept:list',
       'tree',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '部门管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 103);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 104,
       0,
       '岗位管理',
       5,
       'post',
       'system/post/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:post:list',
       'post',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '岗位管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 104);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 105,
       0,
       '字典管理',
       6,
       'dict',
       'system/dict/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:dict:list',
       'dict',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '字典管理菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 105);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 106,
       0,
       '参数设置',
       7,
       'config',
       'system/config/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:config:list',
       'edit',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '参数设置菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 106);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 107,
       0,
       '通知公告',
       8,
       'notice',
       'system/notice/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:notice:list',
       'message',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '通知公告菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 107);



INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 116,
       0,
       '系统接口',
       2,
       'http://localhost:8080/swagger-ui/index.html',
       '',
       '',
       '',
       0,
       0,
       '0',
       '0',
       'tool:swagger:list',
       'swagger',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '系统接口菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 116);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 500,
       0,
       '操作日志',
       1,
       'operlog',
       'system/operlog/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:operlog:list',
       'form',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '操作日志菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 500);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 501,
       0,
       '登录日志',
       2,
       'loginInfo',
       'system/loginInfo/index',
       '',
       '',
       1,
       0,
       '0',
       '0',
       'system:loginInfo:list',
       'loginInfo',
       'admin',
       '2026-07-09 15:34:49',
       '',
       NULL,
       '登录日志菜单' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 501);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2000,
       0,
       '页面管理',
       20,
       'pages',
       'system/page/index',
       NULL,
       'SystemPages',
       1,
       0,
       '0',
       '0',
       'system:page:list',
       'tree-table',
       'system',
       '2026-07-20 14:09:04',
       '',
       NULL,
       '页面管理' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2000);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2001,
       0,
       '按钮管理',
       21,
       'buttons',
       'system/btn/index',
       NULL,
       'SystemButtons',
       1,
       0,
       '0',
       '0',
       'system:btn:list',
       'button',
       'system',
       '2026-07-20 14:09:04',
       '',
       NULL,
       '按钮管理' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2001);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2002,
       0,
       '列管理',
       22,
       'columns',
       'system/column/index',
       NULL,
       'SystemColumns',
       1,
       0,
       '0',
       '0',
       'system:column:list',
       'list',
       'system',
       '2026-07-20 14:09:04',
       '',
       NULL,
       '列管理' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2002);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2003,
       105,
       '字典数据',
       1,
       'dict-data',
       'system/dict/data',
       NULL,
       'dict-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'fluent-mdl2:dictionary',
       'system',
       '2026-08-10 10:35:58',
       '',
       NULL,
       '字典管理下级数据项页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2003);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2004,
       0,
       '执行日志',
       0,
       'execute',
       'algorithm/index',
       NULL,
       'execute',
       1,
       0,
       '0',
       '0',
       NULL,
       '',
       'admin',
       '2026-08-10 16:38:27',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2004);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2005,
       0,
       '租户管理',
       6,
       'tenants',
       'system/tenants/index',
       '',
       'tenants',
       1,
       0,
       '0',
       '0',
       NULL,
       'tenant',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:49',
       '租户信息管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2005);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2006,
       0,
       '数据源配置',
       8,
       'data-source-configs',
       'system/data-source-configs/index',
       '',
       'data-source-configs',
       1,
       0,
       '0',
       '0',
       NULL,
       'database',
       'system',
       '2026-08-13 14:39:49',
       'system',
       '2026-08-13 14:39:49',
       '租户业务数据源配置页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2006);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2007,
       0,
       '计算规则',
       9,
       'calculation-rules',
       'system/calculation-rules/index',
       '',
       'calculation-rules',
       1,
       0,
       '0',
       '0',
       NULL,
       'calculator',
       'system',
       '2026-08-19 13:51:19',
       'system',
       '2026-08-19 15:44:05',
       '计算规则配置与在线测试页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2007);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2039,
       0,
       '算法运算监控',
       3,
       'ibp/algorithm-monitoring',
       'mps/ibp/algorithm-monitoring/index',
       '',
       'ibp-algorithm-monitoring',
       1,
       0,
       '0',
       '0',
       NULL,
       'activity',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 算法运算监控页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2039);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2040,
       0,
       '产能信息',
       2,
       'ibp/capacity-information',
       'mps/ibp/capacity-information/index',
       '',
       'ibp-capacity-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'gauge',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 产能信息页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2040);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2041,
       0,
       '产能计划报表',
       5,
       'ibp/capacity-plan-report',
       'mps/ibp/capacity-plan-report/index',
       '',
       'ibp-capacity-plan-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 产能计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2041);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2042,
       0,
       '约束与目标配置',
       2,
       'ibp/constraint-target',
       'mps/ibp/constraint-target/index',
       '',
       'ibp-constraint-target',
       1,
       0,
       '0',
       '0',
       NULL,
       'settings-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 约束与目标配置页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2042);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2043,
       0,
       '成本信息',
       3,
       'ibp/cost-information',
       'mps/ibp/cost-information/index',
       '',
       'ibp-cost-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'circle-dollar-sign',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 成本信息页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2043);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2044,
       0,
       '成本信息报表',
       10,
       'ibp/cost-information-report',
       'mps/ibp/cost-information-report/index',
       '',
       'ibp-cost-information-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 成本信息报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2044);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2045,
       0,
       '币种转换',
       2,
       'ibp/currency-conversion',
       'mps/ibp/currency-conversion/index',
       '',
       'ibp-currency-conversion',
       1,
       0,
       '0',
       '0',
       NULL,
       'arrow-left-right',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 币种转换页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2045);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2046,
       0,
       '客户管理',
       11,
       'customers',
       'basic-data/customers/index',
       '',
       'customers',
       1,
       0,
       '0',
       '0',
       NULL,
       'users',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '客户基础资料管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2046);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2047,
       0,
       '交付延期预警',
       5,
       'ibp/delivery-delay-warning',
       'mps/ibp/delivery-delay-warning/index',
       '',
       'ibp-delivery-delay-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'clock-alert',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 交付延期预警页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2047);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2048,
       0,
       '需求优先级管理',
       4,
       'ibp/demand-priority',
       'mps/ibp/demand-priority/index',
       '',
       'ibp-demand-priority',
       1,
       0,
       '0',
       '0',
       NULL,
       'list-ordered',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 需求优先级管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2048);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2049,
       0,
       '需求数据版本管理',
       5,
       'ibp/demand-version',
       'mps/ibp/demand-version/index',
       '',
       'ibp-demand-version',
       1,
       0,
       '0',
       '0',
       NULL,
       'history',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 需求数据版本管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2049);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2050,
       0,
       '设备日历',
       3,
       'ibp/equipment-calendar',
       'mps/ibp/equipment-calendar/index',
       '',
       'ibp-equipment-calendar',
       1,
       0,
       '0',
       '0',
       NULL,
       'calendar-days',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 设备日历页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2050);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2051,
       0,
       '设备需求计划报表',
       7,
       'ibp/equipment-demand-report',
       'mps/ibp/equipment-demand-report/index',
       '',
       'ibp-equipment-demand-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 设备需求计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2051);


INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2053,
       0,
       '设备短缺预警',
       3,
       'ibp/equipment-shortage-warning',
       'mps/ibp/equipment-shortage-warning/index',
       '',
       'ibp-equipment-shortage-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'monitor-x',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 设备短缺预警页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2053);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2054,
       0,
       '设备-工具关系',
       3,
       'ibp/equipment-tool-relation',
       'mps/ibp/equipment-tool-relation/index',
       '',
       'ibp-equipment-tool-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'link',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 设备-工具关系页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2054);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2055,
       0,
       '预测需求',
       1,
       'ibp/forecast-demand',
       'mps/ibp/forecast-demand/index',
       '',
       'ibp-forecast-demand',
       1,
       0,
       '0',
       '0',
       NULL,
       'chart-no-axes-combined',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 预测需求页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2055);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2056,
       0,
       '甘特图',
       1,
       'ibp/gantt-chart',
       'mps/ibp/gantt-chart/index',
       '',
       'ibp-gantt-chart',
       1,
       0,
       '0',
       '0',
       NULL,
       'chart-gantt',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 甘特图页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2056);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2057,
       0,
       '库存计划报表',
       9,
       'ibp/inventory-plan-report',
       'mps/ibp/inventory-plan-report/index',
       '',
       'ibp-inventory-plan-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 库存计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2057);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2058,
       0,
       '库存呆滞预警',
       6,
       'ibp/inventory-stagnation-warning',
       'mps/ibp/inventory-stagnation-warning/index',
       '',
       'ibp-inventory-stagnation-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'archive-x',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 库存呆滞预警页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2058);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2059,
       0,
       '物料主数据',
       5,
       'items',
       'basic-data/items/index',
       '',
       'items',
       1,
       0,
       '0',
       '0',
       NULL,
       'package',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '物料主数据管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2059);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2060,
       0,
       '物料需求计划报表',
       6,
       'ibp/material-demand-report',
       'mps/ibp/material-demand-report/index',
       '',
       'ibp-material-demand-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料需求计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2060);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2061,
       0,
       '物料-设备关系',
       1,
       'ibp/material-equipment-relation',
       'mps/ibp/material-equipment-relation/index',
       '',
       'ibp-material-equipment-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'link',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料-设备关系页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2061);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2062,
       0,
       '物料库存信息',
       1,
       'ibp/material-inventory',
       'mps/ibp/material-inventory/index',
       '',
       'ibp-material-inventory',
       1,
       0,
       '0',
       '0',
       NULL,
       'boxes',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料库存信息页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2062);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2063,
       0,
       '物料和工艺关系',
       7,
       'ibp/material-process-relation',
       'mps/ibp/material-process-relation/index',
       '',
       'ibp-material-process-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'git-merge',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料和工艺关系页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2063);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2064,
       0,
       '物料短缺预警',
       2,
       'ibp/material-shortage-warning',
       'mps/ibp/material-shortage-warning/index',
       '',
       'ibp-material-shortage-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'package-x',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料短缺预警页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2064);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2065,
       0,
       '物料-工具关系',
       2,
       'ibp/material-tool-relation',
       'mps/ibp/material-tool-relation/index',
       '',
       'ibp-material-tool-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'link',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料-工具关系页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2065);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2066,
       0,
       '物料仓库关系',
       3,
       'ibp/material-warehouse-relation',
       'mps/ibp/material-warehouse-relation/index',
       '',
       'ibp-material-warehouse-relation',
       1,
       0,
       '0',
       '0',
       NULL,
       'link',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 物料仓库关系页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2066);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2067,
       0,
       '主生产计划报表',
       2,
       'ibp/mps-report',
       'mps/ibp/mps-report/index',
       '',
       'ibp-mps-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 主生产计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2067);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2068,
       0,
       '净需求数据',
       3,
       'ibp/net-demand-data',
       'mps/ibp/net-demand-data/index',
       '',
       'ibp-net-demand-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'list-filter',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 净需求数据页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2068);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2069,
       0,
       '订单交期报表',
       3,
       'ibp/order-delivery-report',
       'mps/ibp/order-delivery-report/index',
       '',
       'ibp-order-delivery-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 订单交期报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2069);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2070,
       0,
       '订单信息',
       2,
       'ibp/order-information',
       'basic-data/ibp/order-information/index',
       '',
       'ibp-order-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'file-text',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 订单信息页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2070);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2071,
       0,
       '计划周期管理',
       1,
       'ibp/planning-cycle',
       'basic-data/ibp/planning-cycle/index',
       '',
       'ibp-planning-cycle',
       1,
       0,
       '0',
       '0',
       NULL,
       'calendar-range',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 计划周期管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2071);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2072,
       0,
       '计划数据版本管理',
       1,
       'ibp/planning-data-version',
       'mps/ibp/planning-data-version/index',
       '',
       'ibp-planning-data-version',
       1,
       0,
       '0',
       '0',
       NULL,
       'history',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 计划数据版本管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2072);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2073,
       0,
       '标准工序信息',
       3,
       'ibp/process-information',
       'mps/ibp/process-information/index',
       '',
       'ibp-process-information',
       1,
       0,
       '0',
       '0',
       NULL,
       'workflow',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 标准工序信息页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2073);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2074,
       0,
       '标准工艺路径',
       2,
       'ibp/process-route',
       'mps/ibp/process-route/index',
       '',
       'ibp-process-route',
       1,
       0,
       '0',
       '0',
       NULL,
       'route',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 标准工艺路径页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2074);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2075,
       0,
       '物料组管理',
       4,
       'item-groups',
       'basic-data/item-groups/index',
       '',
       'item-groups',
       1,
       0,
       '0',
       '0',
       NULL,
       'boxes',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '物料组基础资料管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2075);


INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2077,
       0,
       '组织管理',
       2,
       'organizations',
       'basic-data/organizations/index',
       '',
       'organizations',
       1,
       0,
       '0',
       '0',
       NULL,
       'network',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '组织层级管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2077);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2078,
       0,
       '销售单价',
       1,
       'ibp/sales-unit-price',
       'mps/ibp/sales-unit-price/index',
       '',
       'ibp-sales-unit-price',
       1,
       0,
       '0',
       '0',
       NULL,
       'badge-dollar-sign',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 销售单价页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2078);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2079,
       0,
       '标准BOM数据',
       5,
       'ibp/standard-bom-data',
       'basic-data/standard-bom-data/index',
       '',
       'ibp-standard-bom-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'list-tree',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 15:30:57',
       '标准BOM数据管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2079);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2080,
       0,
       '物料替代料',
       6,
       'item-substitutes',
       'basic-data/item-substitutes/index',
       '',
       'item-substitutes',
       1,
       0,
       '0',
       '0',
       NULL,
       'replace',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '物料替代关系管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2080);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2081,
       0,
       '供应数据版本管理',
       5,
       'ibp/supply-version',
       'mps/ibp/supply-version/index',
       '',
       'ibp-supply-version',
       1,
       0,
       '0',
       '0',
       NULL,
       'history',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 供应数据版本管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2081);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2082,
       0,
       '班组排班',
       4,
       'ibp/team-scheduling',
       'mps/ibp/team-scheduling/index',
       '',
       'ibp-team-scheduling',
       1,
       0,
       '0',
       '0',
       NULL,
       'calendar-clock',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 班组排班页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2082);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2083,
       0,
       '工/装/模具需求计划报表',
       8,
       'ibp/tool-demand-report',
       'mps/ibp/tool-demand-report/index',
       '',
       'ibp-tool-demand-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 工/装/模具需求计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2083);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2084,
       0,
       '工/装/模具短缺预警',
       4,
       'ibp/tool-shortage-warning',
       'mps/ibp/tool-shortage-warning/index',
       '',
       'ibp-tool-shortage-warning',
       1,
       0,
       '0',
       '0',
       NULL,
       'wrench',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 工/装/模具短缺预警页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2084);


INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2086,
       0,
       '转/发运计划报表',
       4,
       'ibp/transfer-shipping-report',
       'mps/ibp/transfer-shipping-report/index',
       '',
       'ibp-transfer-shipping-report',
       1,
       0,
       '0',
       '0',
       NULL,
       'table-2',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 转/发运计划报表页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2086);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2087,
       0,
       '版本差异对比',
       2,
       'ibp/version-difference',
       'mps/ibp/version-difference/index',
       '',
       'ibp-version-difference',
       1,
       0,
       '0',
       '0',
       NULL,
       'git-compare',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 版本差异对比页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2087);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2088,
       0,
       '仓库管理',
       3,
       'warehouses',
       'basic-data/warehouses/index',
       '',
       'warehouses',
       1,
       0,
       '0',
       '0',
       NULL,
       'warehouse',
       'system',
       '2026-08-20 17:41:37',
       'system',
       '2026-08-26 09:38:13',
       '仓库基础资料管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2088);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2089,
       0,
       '预警数据管理',
       1,
       'ibp/warning-data',
       'mps/ibp/warning-data/index',
       '',
       'ibp-warning-data',
       1,
       0,
       '0',
       '0',
       NULL,
       'triangle-alert',
       'system',
       '2026-08-20 17:41:37',
       '',
       NULL,
       'IBP 预警数据管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2089);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2102,
       0,
       '系统模块管理',
       23,
       'systems',
       'system/systems/index',
       '',
       'systems',
       1,
       0,
       '0',
       '0',
       NULL,
       'blocks',
       'system',
       '2026-08-21 12:07:32',
       'system',
       '2026-08-21 12:07:32',
       '维护 sys_system 系统模块数据' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2102);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2103,
       0,
       '物料规格',
       7,
       'item-specifications',
       'basic-data/item-specifications/index',
       '',
       'item-specifications',
       1,
       0,
       '0',
       '0',
       NULL,
       'list-tree',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料规格管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2103);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2104,
       0,
       '物料组规格',
       8,
       'item-group-specifications',
       'basic-data/item-group-specifications/index',
       '',
       'item-group-specifications',
       1,
       0,
       '0',
       '0',
       NULL,
       'list-checks',
       'system',
       '2026-08-26 09:37:27',
       'system',
       '2026-08-26 09:38:13',
       '物料组规格管理页面' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2104);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2106,
       0,
       '消息日志',
       3,
       'messages',
       'system/messages/index',
       '',
       'messages',
       1,
       0,
       '0',
       '0',
       NULL,
       'message',
       'system',
       '2026-09-03 15:48:43',
       'system',
       '2026-09-03 15:48:43',
       '消息发送与消费日志' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2106);

INSERT INTO `sys_page` (`id`, `parent_id`, `page_name`, `order_num`, `path`, `component`, `query`, `route_name`,
                        `is_frame`, `is_cache`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`,
                        `update_by`, `update_time`, `remark`)
SELECT 2107,
       0,
       '上传文件日志',
       4,
       'file-operation-logs',
       'system/file-operation-logs/index',
       '',
       'file-operation-logs',
       1,
       0,
       '0',
       '0',
       NULL,
       'upload',
       'system',
       '2026-09-03 15:48:43',
       '',
       NULL,
       '文件上传、下载及存储操作日志' WHERE NOT EXISTS (SELECT 1 FROM `sys_page` WHERE `id` <=> 2107);

















INSERT INTO `sys_system` (`id`, `system_code`, `system_name`, `system_type`, `icon`, `path`, `order_num`,
                          `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 100,
       'IBP',
       'IBP',
       '1',
       '',
       '',
       1,
       '0',
       'system',
       '2026-07-19 18:15:10',
       'admin',
       '2026-07-19 18:15:10',
       NULL WHERE NOT EXISTS (SELECT 1 FROM `sys_system` WHERE `id` <=> 100);

INSERT INTO `sys_system` (`id`, `system_code`, `system_name`, `system_type`, `icon`, `path`, `order_num`,
                          `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 101,
       'MP',
       'MP',
       '1',
       '',
       '',
       2,
       '0',
       'system',
       '2026-07-19 18:15:10',
       'system',
       '2026-07-19 18:15:10',
       NULL WHERE NOT EXISTS (SELECT 1 FROM `sys_system` WHERE `id` <=> 101);

INSERT INTO `sys_system` (`id`, `system_code`, `system_name`, `system_type`, `icon`, `path`, `order_num`,
                          `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 102,
       'MRP',
       'MRP',
       '1',
       '',
       '',
       3,
       '0',
       'system',
       '2026-07-19 18:15:10',
       'system',
       '2026-07-19 18:15:10',
       NULL WHERE NOT EXISTS (SELECT 1 FROM `sys_system` WHERE `id` <=> 102);

INSERT INTO `sys_system` (`id`, `system_code`, `system_name`, `system_type`, `icon`, `path`, `order_num`,
                          `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 103,
       'SC',
       'SC',
       '1',
       '',
       '',
       4,
       '0',
       'system',
       '2026-07-19 18:15:10',
       'system',
       '2026-07-19 18:15:10',
       NULL WHERE NOT EXISTS (SELECT 1 FROM `sys_system` WHERE `id` <=> 103);

INSERT INTO `sys_system` (`id`, `system_code`, `system_name`, `system_type`, `icon`, `path`, `order_num`,
                          `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 105,
       'system',
       '系统管理平台',
       '0',
       'system',
       '/system',
       0,
       '0',
       'system',
       '2026-07-23 22:54:19',
       'admin',
       '2026-07-23 22:54:19',
       '系统管理平台' WHERE NOT EXISTS (SELECT 1 FROM `sys_system` WHERE `id` <=> 105);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       108 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 108);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2071 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2071);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2072 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2072);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2073 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2073);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2074 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2074);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2075 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2075);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2076 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2076);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2077 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2077);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2078 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2078);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2079 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2079);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2080 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2080);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2081 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2081);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 100,
       2082 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 100 AND `menu_id` <=> 2082);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 105,
       1 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 105 AND `menu_id` <=> 1);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 105,
       3 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 105 AND `menu_id` <=> 3);

INSERT INTO `sys_system_menu` (`system_id`, `menu_id`)
SELECT 105,
       108 WHERE NOT EXISTS (SELECT 1 FROM `sys_system_menu` WHERE `system_id` <=> 105 AND `menu_id` <=> 108);

-- 2026-10-20：BOM 删除虚拟件字段，同步清理历史列配置、角色列授权与字段过滤规则。
DELETE
rule FROM sys_data_scope_column rule
INNER JOIN sys_page page ON page.id = rule.page_id
WHERE page.path = 'ibp/standard-bom-data' AND rule.field_code = 'virtualPart';

DELETE
relation FROM sys_role_column relation
INNER JOIN sys_column col ON col.id = relation.column_id
INNER JOIN sys_page page ON page.id = col.page_id
WHERE page.path = 'ibp/standard-bom-data' AND col.column_code = 'virtualPart';

DELETE
col FROM sys_column col
INNER JOIN sys_page page ON page.id = col.page_id
WHERE page.path = 'ibp/standard-bom-data' AND col.column_code = 'virtualPart';

COMMIT;

USE
`hk`;
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '库存余额',
       1,
       'inventory-balances',
       'basic-data/inventory-balances/index',
       'InventoryBalances',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/inventory-balances/index');
SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/inventory-balances/index' ORDER BY id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'warehouseCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'warehouseName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'orgCode',
       '所属组织编码',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orgCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'orgName',
       '所属组织名称',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orgName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'lotNo',
       '批次号',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'shelfLifeUntil',
       '保质期至',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'shelfLifeUntil');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'onHandQty',
       '库存数量',
       'NUMBER',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'onHandQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'allocatedQty',
       '已分配量',
       'NUMBER',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'allocatedQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'inventoryType',
       '库存类型',
       'ENUM',
       'InventoryType',
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'inventoryUpperLimit',
       '库存上限',
       'NUMBER',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryUpperLimit');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       18,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       19,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       20,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '库存余额',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       21,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
-- 兼容旧版在途供应页面，更新原页面而不重建权限关联。
USE
`hk`;
UPDATE sys_page
SET page_name  = '在途库存',
    path       = 'in-transit-inventories',
    component  = 'basic-data/in-transit-inventories/index',
    route_name = 'InTransitInventories'
WHERE component = 'basic-data/scheduled-receipts/index';
UPDATE sys_btn b JOIN sys_page p
ON b.page_id = p.id SET b.page_name = '在途库存'
WHERE p.component = 'basic-data/in-transit-inventories/index';
UPDATE sys_column co JOIN sys_page p
ON co.page_id = p.id SET co.page_name = '在途库存', co.data_source = CASE WHEN co.data_source = 'ReceiptDocType' THEN 'InTransitInventoryDocType' ELSE co.data_source END
WHERE p.component = 'basic-data/in-transit-inventories/index';
UPDATE sys_user_favorite_page f JOIN sys_page p
ON f.page_id = p.id SET f.page_name = '在途库存'
WHERE p.component = 'basic-data/in-transit-inventories/index';
UPDATE sys_data_scope_column d JOIN sys_page p
ON d.page_id = p.id SET d.page_name = '在途库存'
WHERE p.component = 'basic-data/in-transit-inventories/index';
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '在途库存',
       1,
       'in-transit-inventories',
       'basic-data/in-transit-inventories/index',
       'InTransitInventories',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/in-transit-inventories/index');
SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/in-transit-inventories/index' ORDER BY id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'docType',
       '单据类型',
       'ENUM',
       'InTransitInventoryDocType',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'docType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'docNo',
       '单据号',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'docNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'receiptQty',
       '供应数量',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'receiptQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'expectedDate',
       '预计到期日',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'expectedDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'receiptStatus',
       '供应状态',
       'ENUM',
       'InTransitInventoryReceiptStatus',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'receiptStatus');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在途库存',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '在制库存',
       1,
       'wip-inventories',
       'basic-data/wip-inventories/index',
       'WipInventories',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/wip-inventories/index');
SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/wip-inventories/index' ORDER BY id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'wipQty',
       '在制数量',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'wipQty');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'expectedCompletionDate',
       '预计完工日期',
       'DATA_INTERVAL',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'expectedCompletionDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'wipStatus',
       '在制状态',
       'ENUM',
       'WipStatus',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'wipStatus');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'sourceProdOrderNo',
       '来源生产订单号',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'sourceProdOrderNo');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '在制库存',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');

-- 2026-10-26：按物料主数据字段设计同步页面、按钮、列和历史权限字段快照。
-- 保留同义字段的列标识及既有授权，不为新字段自动授予角色。
START TRANSACTION;
SET
@item_page_id = (SELECT id FROM sys_page WHERE path = 'items' ORDER BY id LIMIT 1);
UPDATE sys_page
SET page_name='物料主数据',
    update_by='admin',
    update_time=NOW()
WHERE id = @item_page_id;
UPDATE sys_column
SET column_code='itemCode',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'materialCode';
UPDATE sys_column
SET column_code='itemName',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'materialName';
UPDATE sys_column
SET column_code='itemFamilyId',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemGroupId';
UPDATE sys_column
SET column_code='itemFamilyName',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemGroupName';
UPDATE sys_column
SET column_code='itemCategory',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'materialCategory';
UPDATE sys_column
SET column_code='uom',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'unit';
UPDATE sys_column
SET column_code='mfgLeadTimeDays',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'manufacturingCycle';
UPDATE sys_column
SET column_code='purLeadTimeDays',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'purchasingCycle';
UPDATE sys_column
SET column_code='criticalItemFlag',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'keyMaterial';
UPDATE sys_column
SET column_code='maintainValidFrom',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'validStartTime';
UPDATE sys_column
SET column_code='maintainValidTo',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'validEndTime';
DELETE
d FROM sys_data_scope_column d INNER JOIN sys_column c ON c.id=d.column_id
 WHERE c.page_id=@item_page_id AND c.column_code IN ('manufacturingEnabled','purchasingEnabled','packagingType','customSpecEnabled','grade','priority','itemGroupCode');
DELETE
r FROM sys_role_column r INNER JOIN sys_column c ON c.id=r.column_id
 WHERE c.page_id=@item_page_id AND c.column_code IN ('manufacturingEnabled','purchasingEnabled','packagingType','customSpecEnabled','grade','priority','itemGroupCode');
DELETE
FROM sys_column
WHERE page_id = @item_page_id
  AND column_code IN
      ('manufacturingEnabled', 'purchasingEnabled', 'packagingType', 'customSpecEnabled', 'grade', 'priority',
       'itemGroupCode');
UPDATE sys_column
SET column_name='物料代码',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=1,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemCode';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='itemCode');
UPDATE sys_column
SET column_name='物料名称',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=2,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemName';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='itemName');
UPDATE sys_column
SET column_name='物料组',
    data_type='API',
    data_source='/basic-data/itemGroup/labelValueOptions',
    data_source_params=NULL,
    order_num=3,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemFamilyId';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'itemFamilyId',
       '物料组',
       'API',
       '/basic-data/itemGroup/labelValueOptions',
       3,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='itemFamilyId');
UPDATE sys_column
SET column_name='物料类别',
    data_type='ENUM',
    data_source='MaterialCategory',
    data_source_params=NULL,
    order_num=4,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemCategory';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'itemCategory',
       '物料类别',
       'ENUM',
       'MaterialCategory',
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='itemCategory');
UPDATE sys_column
SET column_name='计量单位',
    data_type='API',
    data_source='/system/dict/data/options/item_uom',
    data_source_params=NULL,
    order_num=5,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'uom';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'uom',
       '计量单位',
       'API',
       '/system/dict/data/options/item_uom',
       5,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='uom');
UPDATE sys_column
SET column_name='获取方式',
    data_type='ENUM',
    data_source='ItemMakeOrBuy',
    data_source_params=NULL,
    order_num=6,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'makeOrBuy';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'makeOrBuy',
       '获取方式',
       'ENUM',
       'ItemMakeOrBuy',
       6,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='makeOrBuy');
UPDATE sys_column
SET column_name='制造周期（天）',
    data_type='NUMBER',
    data_source=NULL,
    data_source_params=NULL,
    order_num=7,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'mfgLeadTimeDays';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'mfgLeadTimeDays',
       '制造周期（天）',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='mfgLeadTimeDays');
UPDATE sys_column
SET column_name='采购周期（天）',
    data_type='NUMBER',
    data_source=NULL,
    data_source_params=NULL,
    order_num=8,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'purLeadTimeDays';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'purLeadTimeDays',
       '采购周期（天）',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='purLeadTimeDays');
UPDATE sys_column
SET column_name='维护有效期起',
    data_type='DATE',
    data_source=NULL,
    data_source_params=NULL,
    order_num=9,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'maintainValidFrom';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'maintainValidFrom',
       '维护有效期起',
       'DATE',
       NULL,
       9,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='maintainValidFrom');
UPDATE sys_column
SET column_name='维护有效期止',
    data_type='DATE',
    data_source=NULL,
    data_source_params=NULL,
    order_num=10,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'maintainValidTo';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'maintainValidTo',
       '维护有效期止',
       'DATE',
       NULL,
       10,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='maintainValidTo');
UPDATE sys_column
SET column_name='替代标识',
    data_type='ENUM',
    data_source='YesNo',
    data_source_params=NULL,
    order_num=11,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'substituteFlag';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'substituteFlag',
       '替代标识',
       'ENUM',
       'YesNo',
       11,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='substituteFlag');
UPDATE sys_column
SET column_name='保质期',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=12,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'shelfLife';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'shelfLife',
       '保质期',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='shelfLife');
UPDATE sys_column
SET column_name='虚拟件',
    data_type='BOOLEAN',
    data_source=NULL,
    data_source_params=NULL,
    order_num=14,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'phantomFlag';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'phantomFlag',
       '虚拟件',
       'BOOLEAN',
       NULL,
       14,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='phantomFlag');
UPDATE sys_column
SET column_name='包装类型标识',
    data_type='BOOLEAN',
    data_source=NULL,
    data_source_params=NULL,
    order_num=15,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'packagingFlag';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'packagingFlag',
       '包装类型标识',
       'BOOLEAN',
       NULL,
       15,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='packagingFlag');
UPDATE sys_column
SET column_name='关键物料',
    data_type='BOOLEAN',
    data_source=NULL,
    data_source_params=NULL,
    order_num=16,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'criticalItemFlag';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'criticalItemFlag',
       '关键物料',
       'BOOLEAN',
       NULL,
       16,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='criticalItemFlag');
UPDATE sys_column
SET column_name='过期成本率（元/件·天）',
    data_type='NUMBER',
    data_source=NULL,
    data_source_params=NULL,
    order_num=17,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'expiryCostRate';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'expiryCostRate',
       '过期成本率（元/件·天）',
       'NUMBER',
       NULL,
       17,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='expiryCostRate');
UPDATE sys_column
SET column_name='单位生产成本（元/件）',
    data_type='NUMBER',
    data_source=NULL,
    data_source_params=NULL,
    order_num=18,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'unitCost';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'unitCost',
       '单位生产成本（元/件）',
       'NUMBER',
       NULL,
       18,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='unitCost');
UPDATE sys_column
SET column_name='物料组名称',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=4,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'itemFamilyName';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'itemFamilyName',
       '物料组名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='itemFamilyName');
UPDATE sys_column
SET column_name='状态',
    data_type='ENUM',
    data_source='CommonStatus',
    data_source_params=NULL,
    order_num=90,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       90,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='status');
UPDATE sys_column
SET column_name='创建人',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=91,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       91,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='createBy');
UPDATE sys_column
SET column_name='创建时间',
    data_type='DATETIME',
    data_source=NULL,
    data_source_params=NULL,
    order_num=92,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       92,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='createTime');
UPDATE sys_column
SET column_name='更新人',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=93,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       93,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='updateBy');
UPDATE sys_column
SET column_name='更新时间',
    data_type='DATETIME',
    data_source=NULL,
    data_source_params=NULL,
    order_num=94,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       94,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='updateTime');
UPDATE sys_column
SET column_name='备注',
    data_type='STRING',
    data_source=NULL,
    data_source_params=NULL,
    order_num=95,
    status='0',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_page_id
  AND column_code = 'remark';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                        create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       95,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '2026-10-26物料字段调整' WHERE @item_page_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_page_id AND column_code='remark');
UPDATE sys_column
SET status='1'
WHERE page_id = @item_page_id
  AND column_code = 'id';
UPDATE sys_data_scope_column d INNER JOIN sys_column c
ON c.id=d.column_id
    SET d.field_code= c.column_code, d.column_label= c.column_name, d.data_type= c.data_type, d.data_source= c.data_source, d.update_by='admin', d.update_time=NOW()
WHERE c.page_id=@item_page_id;
UPDATE sys_data_scope_column
SET value_content=REPLACE(REPLACE(REPLACE(value_content, '"FINISHED"', '"成品"'), '"SEMI_FINISHED"', '"半成品"'),
                          '"RAW_MATERIAL"', '"原材料"')
WHERE page_id = @item_page_id
  AND field_code = 'itemCategory';
UPDATE sys_data_scope_column
SET value_content=REPLACE(REPLACE(value_content, '"1"', '"true"'), '"0"', '"false"')
WHERE page_id = @item_page_id
  AND field_code = 'criticalItemFlag';
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '查询',
       1,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '新增',
       2,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '编辑',
       3,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '删除',
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '导入',
       5,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '导出当前',
       6,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '导出全部',
       7,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT @item_page_id,
       '导出模板',
       8,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料主数据业务按钮' WHERE @item_page_id IS NOT NULL
 AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@item_page_id AND btn_name='导出模板');
COMMIT;

-- 2026-10-27：维护有效期字段统一命名，保留原列标识及角色授权关系。
START TRANSACTION;
UPDATE sys_column c
    INNER JOIN sys_page p
ON p.id= c.page_id
    SET c.column_code= CASE c.column_code
        WHEN 'maintValidFrom' THEN 'maintainValidFrom'
        WHEN 'maintValidTo' THEN 'maintainValidTo'
END
,c.update_by='admin',c.update_time=NOW()
WHERE p.path='items' AND c.column_code IN ('maintValidFrom','maintValidTo');
UPDATE sys_data_scope_column d
    INNER JOIN sys_page p
ON p.id=d.page_id
    SET d.field_code= CASE d.field_code
        WHEN 'maintValidFrom' THEN 'maintainValidFrom'
        WHEN 'maintValidTo' THEN 'maintainValidTo'
END
,d.update_by='admin',d.update_time=NOW()
WHERE p.path='items' AND d.field_code IN ('maintValidFrom','maintValidTo');
COMMIT;

-- 2026-10-27：补齐既有上传文件日志列的公共枚举数据源，保留原有列及授权关系。
START TRANSACTION;
UPDATE sys_column c
    INNER JOIN sys_page p
ON p.id = c.page_id
    SET c.data_type = 'ENUM', c.data_source = CASE c.column_code
        WHEN 'operationType' THEN 'FileOperationType'
        WHEN 'status' THEN 'FileOperationStatus'
END
,
    c.data_source_params = NULL,
    c.update_by = 'system',
    c.update_time = NOW()
WHERE (p.component = 'system/file-operation-logs/index' OR p.path = 'file-operation-logs')
  AND c.column_code IN ('operationType', 'status')
  AND (NOT (c.data_type <=> 'ENUM')
       OR NOT (c.data_source <=> CASE c.column_code
           WHEN 'operationType' THEN 'FileOperationType'
           WHEN 'status' THEN 'FileOperationStatus'
       END)
       OR c.data_source_params IS NOT NULL);
COMMIT;

-- 2026-10-27：物料类别统一使用基础数据业务枚举，保留列标识及既有授权。
UPDATE sys_column
SET data_source = 'MaterialCategory',
    update_by   = 'admin',
    update_time = NOW()
WHERE column_code = 'itemCategory'
  AND data_source = 'ItemCategory';

-- 2026-10-27 物料组字段、页面资源调整；保留原页面、按钮和列ID及授权关系。
SET
@item_family_page_id = (SELECT id FROM sys_page
    WHERE component IN ('basic-data/item-groups/index','basic-data/item-families/index')
    ORDER BY page_id LIMIT 1);
UPDATE sys_page
SET path='item-families',
    component='basic-data/item-families/index',
    route_name='item-families',
    update_by='admin',
    update_time=NOW()
WHERE id = @item_family_page_id;
UPDATE sys_column
SET column_code='itemFamilyCode',
    column_name='物料组编码',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_family_page_id
  AND column_code = 'itemGroupCode';
UPDATE sys_column
SET column_code='itemFamilyName',
    column_name='物料组名称',
    update_by='admin',
    update_time=NOW()
WHERE page_id = @item_family_page_id
  AND column_code = 'itemGroupName';
UPDATE sys_column
SET data_source='/basic-data/itemFamily/labelValueOptions',
    update_by='admin',
    update_time=NOW()
WHERE data_source LIKE '/basic-data/itemGroup/%';
INSERT INTO sys_column (page_id, parent_id, column_code, column_name, data_type, order_num, status, create_by,
                        create_time, update_by, update_time, remark)
SELECT @item_family_page_id,
       0,
       'aggLevel',
       '聚合层级',
       'NUMBER',
       4,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料组聚合层级' WHERE @item_family_page_id IS NOT NULL
      AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@item_family_page_id AND column_code='aggLevel');
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id=d.column_id
    SET d.field_code= c.column_code, d.column_label= c.column_name
WHERE d.page_id=@item_family_page_id AND d.field_code IN ('itemGroupCode', 'itemGroupName');
-- 原按钮资源及sys_role_btn、sys_role_column授权关系直接沿用，不重复生成。

-- 2026-10-27 补齐物料组现有Excel策略对应的按钮资源，不自动授予角色。
INSERT INTO sys_btn (page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time, remark)
SELECT p.id,
       b.btn_name,
       b.order_num,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW(),
       '物料组导入导出按钮'
FROM sys_page p
         CROSS JOIN (SELECT '导入' AS btn_name, 6 AS order_num
                     UNION ALL
                     SELECT '导出当前', 7
                     UNION ALL
                     SELECT '导出全部', 8
                     UNION ALL
                     SELECT '导出模板', 9) b
WHERE p.component = 'basic-data/item-families/index'
  AND NOT EXISTS (SELECT 1 FROM sys_btn t WHERE t.page_id = p.id AND t.btn_name = b.btn_name);

-- 2026-10-27 替代料字段和页面资源调整，保留已有页面和列授权。
SET
@sub_page_id=(SELECT id FROM sys_page WHERE component='basic-data/item-substitutes/index' LIMIT 1);
UPDATE sys_column
SET column_code='primaryItemCode',
    column_name='主物料代码',
    data_type='STRING',
    data_source=NULL
WHERE page_id = @sub_page_id
  AND column_code = 'itemCode';
UPDATE sys_column
SET column_code='primaryItemName',
    column_name='主物料名称'
WHERE page_id = @sub_page_id
  AND column_code = 'itemName';
UPDATE sys_column
SET column_code='effectiveFrom',
    column_name='生效日期',
    data_type='DATE'
WHERE page_id = @sub_page_id
  AND column_code = 'effectiveTime';
DELETE
r FROM sys_role_column r JOIN sys_column c ON c.id=r.column_id
 WHERE c.page_id=@sub_page_id AND c.column_code IN ('itemId','substituteItemId');
DELETE
d FROM sys_data_scope_column d JOIN sys_column c ON c.id=d.column_id
 WHERE c.page_id=@sub_page_id AND c.column_code IN ('itemId','substituteItemId');
DELETE
FROM sys_column
WHERE page_id = @sub_page_id
  AND column_code IN ('itemId', 'substituteItemId');
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id=d.column_id
    SET d.field_code= c.column_code, d.column_label= c.column_name
WHERE d.page_id=@sub_page_id AND d.field_code IN ('itemCode', 'itemName', 'effectiveTime');
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       0,
       'altPriority',
       '优先序',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW() WHERE @sub_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sub_page_id AND column_code='altPriority');
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       0,
       'drawQty',
       '用量比例',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW() WHERE @sub_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sub_page_id AND column_code='drawQty');
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       0,
       'dmdUsageRule',
       '需求用法编码',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW() WHERE @sub_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sub_page_id AND column_code='dmdUsageRule');
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       0,
       'effectiveTo',
       '失效日期',
       'DATE',
       NULL,
       9,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW() WHERE @sub_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sub_page_id AND column_code='effectiveTo');
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       0,
       'subExtraCost',
       '替代附加成本',
       'NUMBER',
       NULL,
       11,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW() WHERE @sub_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sub_page_id AND column_code='subExtraCost');
INSERT INTO sys_btn(page_id, btn_name, order_num, status, create_by, create_time, update_by, update_time)
SELECT @sub_page_id,
       b.n,
       b.o,
       '0',
       'admin',
       NOW(),
       'admin',
       NOW()
FROM (SELECT '导入' n, 6 o
      UNION ALL
      SELECT '导出当前', 7
      UNION ALL
      SELECT '导出全部', 8
      UNION ALL
      SELECT '导出模板', 9) b
WHERE @sub_page_id IS NOT NULL
  AND NOT EXISTS(SELECT 1 FROM sys_btn t WHERE t.page_id = @sub_page_id AND t.btn_name = b.n);

-- 2026-10-27 生产组织字段调整，保留页面、按钮及列授权关系。
SET
@org_page_id=(SELECT id FROM sys_page WHERE component='basic-data/organizations/index' LIMIT 1);
UPDATE sys_page
SET page_name='生产组织',
    update_by='system',
    update_time=NOW()
WHERE id = @org_page_id;
UPDATE sys_column
SET column_code='parentOrgCode',
    column_name='上级组织编码',
    data_type='STRING',
    data_source=NULL,
    status='0',
    update_time=NOW()
WHERE page_id = @org_page_id
  AND column_code = 'parentId';
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id=d.column_id SET d.field_code= c.column_code, d.column_label= c.column_name
WHERE d.page_id=@org_page_id AND d.field_code='parentId';
INSERT INTO sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, order_num, status,
                       create_by, create_time)
SELECT @org_page_id,
       0,
       'orgLevel',
       '层级',
       'NUMBER',
       NULL,
       5,
       '0',
       'system',
       NOW()
FROM DUAL
WHERE @org_page_id IS NOT NULL
  AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id = @org_page_id AND column_code = 'orgLevel');
-- 原有业务按钮保留，不新增菜单或角色授权。

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_btn` a JOIN `sys_page` b
ON a.`page_id`=b.`id` SET a.`page_name`=b.`page_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_column` a JOIN `sys_column` b
ON a.`parent_id`=b.`id` SET a.`parent_column_code`=b.`column_code`, a.`parent_column_name`=b.`column_name`;
UPDATE `sys_column` a JOIN `sys_page` b
ON a.`page_id`=b.`id` SET a.`page_name`=b.`page_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_menu` a JOIN `sys_menu` b
ON a.`parent_id`=b.`id` SET a.`parent_menu_name`=b.`menu_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_page` a JOIN `sys_page` b
ON a.`parent_id`=b.`id` SET a.`parent_page_name`=b.`page_name`;


-- 2026-10-28：物料仓库关系页面资源。
-- 物料仓库关系页面、按钮、列；不创建菜单或绑定关系，不自动授予角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '物料仓库关系',
       40,
       'item-warehouses',
       'basic-data/item-warehouses/index',
       'ItemWarehouses',
       '0',
       '0',
       'warehouse',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/item-warehouses/index');
SET
@iw_page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/item-warehouses/index' ORDER BY id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @iw_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'itemCode',
       '物料代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'warehouseCode',
       '仓库代码',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'warehouseCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'warehouseName',
       '仓库名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'warehouseName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'orgCode',
       '组织编码',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'orgName',
       '组织名称',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @iw_page_id,
       '物料仓库关系',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @iw_page_id AND column_code = 'remark');

COMMIT;

-- 计划地点页面、按钮、列；不绑定菜单，不默认授权角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划地点',
       41,
       'plan-locations',
       'basic-data/plan-locations/index',
       'PlanLocations',
       '0',
       '0',
       'location',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/plan-locations/index');
SET
@pl_page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/plan-locations/index' ORDER BY id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '重置');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @pl_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'planLocationCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'locationName',
       '地点名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'locationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'locationType',
       '地点类型',
       'ENUM',
       'PlanLocationType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'locationType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'orgCode',
       '所属组织编码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'orgName',
       '所属组织名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @pl_page_id,
       '计划地点',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @pl_page_id AND column_code = 'remark');

COMMIT;
-- 复用既有客户和订单页面身份，不默认授权角色、不新增菜单绑定。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

SET
@page_id = (SELECT id FROM sys_page WHERE component IN ('basic-data/customers/index', 'basic-data/ibp/customer-information/index', 'basic-data/customers/index') ORDER BY page_id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '客户信息',
       45,
       'customers',
       'basic-data/customers/index',
       'Customers',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '客户信息',
    component   = 'basic-data/customers/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '客户信息'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '客户信息'
WHERE page_id = @page_id;
UPDATE sys_column
SET column_code = 'customerGrade',
    column_name = '客户等级'
WHERE page_id = @page_id
  AND column_code = 'customerLevel'
  AND NOT EXISTS (SELECT 1
                  FROM (SELECT id
                        FROM sys_column
                        WHERE page_id = @page_id AND column_code = 'customerGrade') existing);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerCode',
       '客户编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerCode');
UPDATE sys_column
SET column_name = '客户编码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerName');
UPDATE sys_column
SET column_name = '客户名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'customerGrade',
       '客户等级',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerGrade');
UPDATE sys_column
SET column_name = '客户等级',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerGrade';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'contactPhone',
       '联系方式',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'contactPhone');
UPDATE sys_column
SET column_name = '联系方式',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'contactPhone';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'address',
       '客户地址',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'address');
UPDATE sys_column
SET column_name = '客户地址',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'address';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户信息',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

SET
@page_id = (SELECT id FROM sys_page WHERE component IN ('basic-data/ibp/order-information/index', 'basic-data/sales-orders/index') ORDER BY page_id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '客户订单行',
       45,
       'sales-orders',
       'basic-data/sales-orders/index',
       'SalesOrders',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '客户订单行',
    component   = 'basic-data/sales-orders/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '客户订单行'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '客户订单行'
WHERE page_id = @page_id;
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'orderCode',
       '订单编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code IN ('orderCode', 'orderLineId'));
UPDATE sys_column
SET column_name = '订单编码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'orderCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerCode',
       '客户编码',
       'API',
       '/basic-data/customer/labelValueOptions',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerCode');
UPDATE sys_column
SET column_name = '客户编码',
    data_type   = 'API',
    data_source = '/basic-data/customer/labelValueOptions',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerName',
       '客户名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerName');
UPDATE sys_column
SET column_name = '客户名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'orderQty',
       '订单数量',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'orderQty');
UPDATE sys_column
SET column_name = '订单数量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'orderQty';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'deliveryDate',
       '交付日期',
       'DATE',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'deliveryDate');
UPDATE sys_column
SET column_name = '交付日期',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'deliveryDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'priority',
       '优先级',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'priority');
UPDATE sys_column
SET column_name = '优先级',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'priority';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'acceptEarlyFlag',
       '是否接受提前',
       'BOOLEAN',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'acceptEarlyFlag');
UPDATE sys_column
SET column_name = '是否接受提前',
    data_type   = 'BOOLEAN',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'acceptEarlyFlag';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'earlyToleranceDays',
       '提前交付时长',
       'NUMBER',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'earlyToleranceDays');
UPDATE sys_column
SET column_name = '提前交付时长',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'earlyToleranceDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'lateToleranceDays',
       '延迟交付时长',
       'NUMBER',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lateToleranceDays');
UPDATE sys_column
SET column_name = '延迟交付时长',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lateToleranceDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'delayCostRate',
       '延迟成本率',
       'NUMBER',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'delayCostRate');
UPDATE sys_column
SET column_name = '延迟成本率',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'delayCostRate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'customerOrderNo',
       '客户订单号',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerOrderNo');
UPDATE sys_column
SET column_name = '客户订单号',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerOrderNo';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 13,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 14,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 15,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 16,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 17,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '客户订单行',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       18,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 18,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/demands/index' ORDER BY id LIMIT 1);
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '其他需求',
       45,
       'demands',
       'basic-data/demands/index',
       'Demands',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE @page_id IS NULL;
SET
@page_id = COALESCE(@page_id, LAST_INSERT_ID());
UPDATE sys_page
SET page_name   = '其他需求',
    component   = 'basic-data/demands/index',
    update_by   = 'admin',
    update_time = NOW()
WHERE id = @page_id;
UPDATE sys_btn
SET page_name = '其他需求'
WHERE page_id = @page_id;
UPDATE sys_column
SET page_name = '其他需求'
WHERE page_id = @page_id;
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导入',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出当前',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出全部',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       '导出模板',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandRowId',
       '需求行编号',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandRowId');
UPDATE sys_column
SET column_name = '需求行编号',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandRowId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandVersion',
       '需求版本',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandVersion');
UPDATE sys_column
SET column_name = '需求版本',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandVersion';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandStartDate',
       '需求开始时间',
       'DATE',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandStartDate');
UPDATE sys_column
SET column_name = '需求开始时间',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandStartDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandEndDate',
       '需求完成时间',
       'DATE',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandEndDate');
UPDATE sys_column
SET column_name = '需求完成时间',
    data_type   = 'DATE',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandEndDate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'demandQty',
       '需求数量',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'demandQty');
UPDATE sys_column
SET column_name = '需求数量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'demandQty';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'customerRef',
       '客户信息',
       'STRING',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'customerRef');
UPDATE sys_column
SET column_name = '客户信息',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'customerRef';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'priority',
       '优先级',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'priority');
UPDATE sys_column
SET column_name = '优先级',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'priority';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '数据状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'createTime',
       '创建时间',
       'DATETIME',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'updateTime',
       '更新时间',
       'DATETIME',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATETIME',
    data_source = NULL,
    order_num   = 13,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '其他需求',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 14,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id = d.column_id
    SET d.field_code = c.column_code, d.column_label = c.column_name, d.page_name = c.page_name, d.data_type = c.data_type, d.data_source = c.data_source
WHERE c.page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/customers/index' LIMIT 1)
  AND d.field_code = 'customerLevel';
COMMIT;

-- 计划单元、计划参数全局页面与权限资源，不默认授予角色。
SET NAMES utf8mb4;
USE
`hk`;
START TRANSACTION;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划单元',
       42,
       'plan-units',
       'basic-data/plan-units/index',
       'PlanUnits',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/plan-units/index');
SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/plan-units/index' ORDER BY id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'itemCode',
       '物料编码',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemCode');
UPDATE sys_column
SET column_name = '物料编码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'itemCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'itemName');
UPDATE sys_column
SET column_name = '物料名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'itemName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'planLocationCode',
       '计划地点代码',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationCode');
UPDATE sys_column
SET column_name = '计划地点代码',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planLocationCode';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planLocationName');
UPDATE sys_column
SET column_name = '计划地点名称',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planLocationName';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'growthRule',
       '建行规则',
       'ENUM',
       'PlanUnitGrowthRule',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'growthRule');
UPDATE sys_column
SET column_name = '建行规则',
    data_type   = 'ENUM',
    data_source = 'PlanUnitGrowthRule',
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'growthRule';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划单元',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '计划参数',
       43,
       'plan-parameters',
       'basic-data/plan-parameters/index',
       'PlanParameters',
       '0',
       '0',
       'list',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/plan-parameters/index');
SET
@page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/plan-parameters/index' ORDER BY id LIMIT 1);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @page_id AND btn_name = '导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'planUnitId',
       '计划单元',
       'API',
       '/basic-data/planUnit/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planUnitId');
UPDATE sys_column
SET column_name = '计划单元',
    data_type   = 'API',
    data_source = '/basic-data/planUnit/labelValueOptions',
    order_num   = 1,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planUnitId';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeRule',
       '批量规则',
       'ENUM',
       'LotSizeRule',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeRule');
UPDATE sys_column
SET column_name = '批量规则',
    data_type   = 'ENUM',
    data_source = 'LotSizeRule',
    order_num   = 2,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeRule';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeBase',
       '批量基数',
       'NUMBER',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeBase');
UPDATE sys_column
SET column_name = '批量基数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 3,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeBase';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'lotSizeMax',
       '最大批量',
       'NUMBER',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'lotSizeMax');
UPDATE sys_column
SET column_name = '最大批量',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 4,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'lotSizeMax';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'safetyStockLevel',
       '安全库存水位',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'safetyStockLevel');
UPDATE sys_column
SET column_name = '安全库存水位',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 5,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'safetyStockLevel';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'safetyCoverageDays',
       '安全覆盖天数',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'safetyCoverageDays');
UPDATE sys_column
SET column_name = '安全覆盖天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 6,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'safetyCoverageDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'frozenDays',
       '冻结天数',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'frozenDays');
UPDATE sys_column
SET column_name = '冻结天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 7,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'frozenDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'slushyDays',
       '协商期天数',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'slushyDays');
UPDATE sys_column
SET column_name = '协商期天数',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 8,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'slushyDays';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'planBucketGranularity',
       '计划时间粒度',
       'ENUM',
       'PlanBucketGranularity',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'planBucketGranularity');
UPDATE sys_column
SET column_name = '计划时间粒度',
    data_type   = 'ENUM',
    data_source = 'PlanBucketGranularity',
    order_num   = 9,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'planBucketGranularity';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'inventoryTarget',
       '目标库存',
       'NUMBER',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'inventoryTarget');
UPDATE sys_column
SET column_name = '目标库存',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 10,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'inventoryTarget';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'holdingCostRate',
       '持有成本费率',
       'NUMBER',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'holdingCostRate');
UPDATE sys_column
SET column_name = '持有成本费率',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 11,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'holdingCostRate';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'maxInventory',
       '最大库存',
       'NUMBER',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'maxInventory');
UPDATE sys_column
SET column_name = '最大库存',
    data_type   = 'NUMBER',
    data_source = NULL,
    order_num   = 12,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'maxInventory';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'status');
UPDATE sys_column
SET column_name = '状态',
    data_type   = 'ENUM',
    data_source = 'CommonStatus',
    order_num   = 13,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'status';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createBy');
UPDATE sys_column
SET column_name = '创建人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 14,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       15,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'createTime');
UPDATE sys_column
SET column_name = '创建时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 15,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'createTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       16,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateBy');
UPDATE sys_column
SET column_name = '更新人',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 16,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateBy';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       17,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'updateTime');
UPDATE sys_column
SET column_name = '更新时间',
    data_type   = 'DATA_INTERVAL',
    data_source = NULL,
    order_num   = 17,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'updateTime';
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '计划参数',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       18,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @page_id AND column_code = 'remark');
UPDATE sys_column
SET column_name = '备注',
    data_type   = 'STRING',
    data_source = NULL,
    order_num   = 18,
    update_by   = 'admin',
    update_time = NOW()
WHERE page_id = @page_id
  AND column_code = 'remark';

COMMIT;
-- 在途库存名称同步，兼容已初始化的页面及资源。
USE
`hk`;
UPDATE sys_page
SET page_name='在途库存'
WHERE component = 'basic-data/in-transit-inventories/index';
UPDATE sys_btn b JOIN sys_page p
ON p.id=b.page_id SET b.page_name='在途库存'
WHERE p.component='basic-data/in-transit-inventories/index';
UPDATE sys_column co JOIN sys_page p
ON p.id=co.page_id SET co.page_name='在途库存'
WHERE p.component='basic-data/in-transit-inventories/index';

-- 2026-10-28 资源池及资源页面，不默认授权角色
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '资源池',
       1,
       'resource-pools',
       'basic-data/resource-pools/index',
       'ResourcePools',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='basic-data/resource-pools/index');
SET
@page_id=(SELECT id FROM sys_page WHERE component='basic-data/resource-pools/index' ORDER BY id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源池',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolCode',
       '资源池编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'poolType',
       '资源池类型',
       'ENUM',
       'ResourcePoolType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'planLocationCode',
       '计划地点编码',
       'API',
       '/basic-data/planLocation/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='planLocationCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'planLocationName',
       '计划地点名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='planLocationName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'criticalResourceFlag',
       '是否关键资源',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='criticalResourceFlag');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源池',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '资源',
       1,
       'resources',
       'basic-data/resources/index',
       'Resources',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='basic-data/resources/index');
SET
@page_id=(SELECT id FROM sys_page WHERE component='basic-data/resources/index' ORDER BY id LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出当前',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出全部',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '资源',
       '导出模板',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceCode',
       '资源编码',
       'STRING',
       NULL,
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceName',
       '资源名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'resourceType',
       '资源类型',
       'ENUM',
       'ResourceType',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='resourceType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'status',
       '数据状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '资源',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');


-- 2026-10-30：历史业务对象主键统一为 id，同步已有权限配置。
-- 页面主键属性同步；外键列、权限树节点和 systemId:menuId:pageId 上下文不变。
UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (228) AND rule.field_code = 'btnId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (228) AND column_code = 'btnId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (266) AND rule.field_code = 'deptId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (266) AND column_code = 'deptId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (277) AND rule.field_code = 'dictCode';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (277) AND column_code = 'dictCode';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (288) AND rule.field_code = 'dictId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (288) AND column_code = 'dictId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (333) AND rule.field_code = 'infoId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (333) AND column_code = 'infoId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (344) AND rule.field_code = 'menuId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (344) AND column_code = 'menuId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (360) AND rule.field_code = 'noticeId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (360) AND column_code = 'noticeId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (373) AND rule.field_code = 'operId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (373) AND column_code = 'operId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (389) AND rule.field_code = 'pageId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (389) AND column_code = 'pageId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (404) AND rule.field_code = 'postId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (404) AND column_code = 'postId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (415) AND rule.field_code = 'roleId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (415) AND column_code = 'roleId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (429) AND rule.field_code = 'tenantId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (429) AND column_code = 'tenantId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (448) AND rule.field_code = 'userId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (448) AND column_code = 'userId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id IN (239) AND rule.field_code = 'columnId';
UPDATE sys_column SET column_code = 'id'
WHERE id IN (239) AND column_code = 'columnId';
-- 2026-10-28 旧启用列权限及历史过滤条件迁移到状态列

USE
`hk`;
UPDATE sys_column legacy_column
    JOIN sys_page legacy_page
ON legacy_page.id=legacy_column.page_id
    LEFT JOIN sys_column enabled_column ON enabled_column.page_id=legacy_column.page_id AND enabled_column.column_code='enabledFlag'
    SET legacy_column.column_code='enabledFlag'
WHERE legacy_column.column_code='customSpecEnabled'
  AND enabled_column.id IS NULL
  AND (legacy_page.component='basic-data/item-families/index'
   OR legacy_page.path='item-families');
-- 保留旧列拥有的显示权限，合并到同页状态列，不向其他角色增加权限。
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT old.page_id,
       old.page_name,
       0,
       'status',
       '状态',
       'ENUM',
       'CommonStatus',
       old.order_num,
       '0',
       'admin',
       NOW()
FROM sys_column old
WHERE old.column_code = 'enabledFlag'
  AND NOT EXISTS (SELECT 1
                  FROM sys_column current_column
                  WHERE current_column.page_id = old.page_id
                    AND current_column.column_code = 'status');
UPDATE sys_column current_column JOIN sys_column old
ON old.page_id=current_column.page_id AND old.column_code='enabledFlag'
    SET current_column.data_type='ENUM', current_column.data_source='CommonStatus', current_column.column_name='状态'
WHERE current_column.column_code='status';
INSERT
IGNORE INTO sys_role_column (role_id,system_id,menu_id,page_id,column_id)
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, current_column.id
FROM sys_role_column r
         JOIN sys_column old ON old.id = r.column_id AND old.column_code = 'enabledFlag'
         JOIN sys_column current_column
              ON current_column.page_id = old.page_id AND current_column.column_code = 'status';
UPDATE sys_data_scope_column rule_row
    JOIN sys_column old
ON old.page_id=rule_row.page_id AND old.column_code='enabledFlag'
    JOIN sys_column current_column ON current_column.page_id= old.page_id AND current_column.column_code='status'
    SET rule_row.column_id=current_column.id, rule_row.field_code='status', rule_row.column_label='状态', rule_row.data_type='ENUM', rule_row.data_source='CommonStatus', rule_row.value_content=REPLACE(REPLACE(REPLACE(REPLACE(rule_row.value_content, '是', '0'), '否', '1'), 'YES', '0'), 'NO', '1'), rule_row.value_labels=REPLACE(REPLACE(rule_row.value_labels, '是', '启用'), '否', '停用')
WHERE rule_row.column_id= old.id OR rule_row.field_code IN ('enabledFlag', 'enabled_flag');
UPDATE sys_column child JOIN sys_column old
ON child.parent_id= old.id AND old.column_code='enabledFlag'
    JOIN sys_column current_column ON current_column.page_id= old.page_id AND current_column.column_code='status'
    SET child.parent_id=current_column.id, child.parent_column_code='status', child.parent_column_name='状态';
DELETE
r FROM sys_role_column r JOIN sys_column old ON old.id=r.column_id WHERE old.column_code='enabledFlag';
DELETE
FROM sys_column
WHERE column_code = 'enabledFlag';

-- 2026-10-28：在途库存供应状态改用业务枚举，保留原列标识和授权。
UPDATE sys_column c JOIN sys_page p
ON p.id = c.page_id
    SET c.data_type = 'ENUM', c.data_source = 'InTransitInventoryReceiptStatus', c.update_by = 'admin', c.update_time = NOW()
WHERE p.component = 'basic-data/in-transit-inventories/index' AND c.column_code = 'receiptStatus';
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id = d.column_id
    JOIN sys_page p ON p.id = c.page_id
    SET d.data_type = c.data_type, d.data_source = c.data_source
WHERE p.component = 'basic-data/in-transit-inventories/index' AND c.column_code = 'receiptStatus';
DELETE
FROM sys_dict_data
WHERE dict_type = 'receipt_status';
DELETE
FROM sys_dict_type
WHERE dict_type = 'receipt_status';

-- 2026-10-28：计划单元仅保留默认主键，关联字段改为名称选择。
DELETE
r FROM sys_role_column r JOIN sys_column c ON c.id=r.column_id
JOIN sys_page p ON p.id=c.page_id
WHERE p.component='basic-data/plan-units/index' AND c.column_code='planUnitId';
DELETE
d FROM sys_data_scope_column d JOIN sys_column c ON c.id=d.column_id
JOIN sys_page p ON p.id=c.page_id
WHERE p.component='basic-data/plan-units/index' AND c.column_code='planUnitId';
DELETE
c FROM sys_column c JOIN sys_page p ON p.id=c.page_id
WHERE p.component='basic-data/plan-units/index' AND c.column_code='planUnitId';
UPDATE sys_column c JOIN sys_page p
ON p.id= c.page_id
    SET c.column_name='计划单元', c.data_type='API', c.data_source='/basic-data/planUnit/labelValueOptions', c.update_by='admin', c.update_time=NOW()
WHERE c.column_code='planUnitId'
  AND p.component IN (
    'basic-data/plan-parameters/index'
    , 'basic-data/inventory-balances/index'
    , 'basic-data/in-transit-inventories/index'
    , 'basic-data/wip-inventories/index'
    , 'basic-data/sales-orders/index'
    , 'basic-data/demands/index');
UPDATE sys_data_scope_column d JOIN sys_column c
ON c.id=d.column_id
    SET d.column_label= c.column_name, d.data_type= c.data_type, d.data_source= c.data_source
WHERE c.column_code='planUnitId' AND c.data_source='/basic-data/planUnit/labelValueOptions';

-- 2026-10-29：消耗矩阵与池产能桶。
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '消耗矩阵',
       1,
       'pool-item-matrices',
       'basic-data/pool-item-matrices/index',
       'PoolItemMatrices',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='basic-data/pool-item-matrices/index');
SET
@page_id=(SELECT id FROM sys_page WHERE component='basic-data/pool-item-matrices/index' LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出当前',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出全部',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       '导出模板',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'itemCode',
       '物料编码',
       'API',
       '/basic-data/planUnit/itemOptions',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='itemCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'itemName',
       '物料名称',
       'STRING',
       NULL,
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='itemName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'stdHoursPerUnit',
       '单件标准工时',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='stdHoursPerUnit');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'setupTime',
       '准备时间',
       'NUMBER',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='setupTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'yieldRate',
       '良率',
       'NUMBER',
       NULL,
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='yieldRate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'changeoverCost',
       '换型成本',
       'NUMBER',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='changeoverCost');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       13,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '消耗矩阵',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       14,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by,
                      create_time)
SELECT 0,
       '池产能桶',
       1,
       'pool-capacity-buckets',
       'basic-data/pool-capacity-buckets/index',
       'PoolCapacityBuckets',
       '0',
       '0',
       'database',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='basic-data/pool-capacity-buckets/index');
SET
@page_id=(SELECT id FROM sys_page WHERE component='basic-data/pool-capacity-buckets/index' LIMIT 1);
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '查询',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='查询');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '新增',
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='新增');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '编辑',
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='编辑');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '删除',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='删除');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '重置',
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='重置');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导入',
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导入');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出当前',
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出当前');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出全部',
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出全部');
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       '导出模板',
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id=@page_id AND btn_name='导出模板');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'poolCode',
       '资源池编码',
       'API',
       '/basic-data/resourcePool/labelValueOptions',
       1,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolCode');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'poolName',
       '资源池名称',
       'STRING',
       NULL,
       2,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='poolName');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'bucketStartDate',
       '时桶起始日期',
       'DATA_INTERVAL',
       NULL,
       3,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='bucketStartDate');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'bucketGranularity',
       '时桶粒度',
       'ENUM',
       'PlanBucketGranularity',
       4,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='bucketGranularity');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'availableHours',
       '可用量（小时）',
       'NUMBER',
       NULL,
       5,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='availableHours');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'sourceType',
       '来源',
       'STRING',
       NULL,
       6,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='sourceType');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'status',
       '启停状态',
       'ENUM',
       'CommonStatus',
       7,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='status');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'createBy',
       '创建人',
       'STRING',
       NULL,
       8,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'createTime',
       '创建时间',
       'DATA_INTERVAL',
       NULL,
       9,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='createTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'updateBy',
       '更新人',
       'STRING',
       NULL,
       10,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateBy');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'updateTime',
       '更新时间',
       'DATA_INTERVAL',
       NULL,
       11,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='updateTime');
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num,
                        status, create_by, create_time)
SELECT @page_id,
       '池产能桶',
       0,
       'remark',
       '备注',
       'STRING',
       NULL,
       12,
       '0',
       'admin',
       NOW() WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@page_id AND column_code='remark');

-- 同步系统、消息、文件日志和参数设置的历史主键列。
UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id = 754 AND rule.field_code = 'systemId';
UPDATE sys_column SET column_code = 'id'
WHERE id = 754 AND column_code = 'systemId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id = 769 AND rule.field_code = 'systemId';
UPDATE sys_column SET column_code = 'id'
WHERE id = 769 AND column_code = 'systemId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id = 1060 AND rule.field_code = 'outboxId';
UPDATE sys_column SET column_code = 'id'
WHERE id = 1060 AND column_code = 'outboxId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id = 1075 AND rule.field_code = 'fileLogId';
UPDATE sys_column SET column_code = 'id'
WHERE id = 1075 AND column_code = 'fileLogId';

UPDATE sys_data_scope_column rule INNER JOIN sys_column col ON col.id = rule.column_id
SET rule.field_code = 'id'
WHERE col.id = 1153 AND rule.field_code = 'configId';
UPDATE sys_column SET column_code = 'id'
WHERE id = 1153 AND column_code = 'configId';


-- 2026-10-30：客户等级改为普通文本，库存类型改为业务枚举，并同步数据权限字段快照。
UPDATE sys_column c JOIN sys_page p ON p.id = c.page_id
SET c.data_type = 'STRING', c.data_source = NULL, c.update_by = 'admin', c.update_time = NOW()
WHERE p.component = 'basic-data/customers/index' AND c.column_code = 'customerGrade';

UPDATE sys_column c JOIN sys_page p ON p.id = c.page_id
SET c.data_type = 'ENUM', c.data_source = 'InventoryType', c.update_by = 'admin', c.update_time = NOW()
WHERE p.component = 'basic-data/inventory-balances/index' AND c.column_code = 'inventoryType';

UPDATE sys_data_scope_column d
JOIN sys_column c ON c.id = d.column_id
JOIN sys_page p ON p.id = c.page_id
SET d.data_type = c.data_type, d.data_source = c.data_source
WHERE (p.component = 'basic-data/customers/index' AND c.column_code = 'customerGrade')
   OR (p.component = 'basic-data/inventory-balances/index' AND c.column_code = 'inventoryType');

-- 2026-10-30：将文件日志操作人统一为创建人。
-- 在 hk 数据库执行，可重复执行；保留既有角色授权，不新增默认授权。
START TRANSACTION;



-- 尚无创建人列时沿用原列记录，保留其已有角色授权。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
LEFT JOIN sys_column current_column
    ON current_column.page_id = c.page_id AND current_column.column_code = 'createBy'
SET c.column_code = 'createBy', c.column_name = '创建人',
    c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'system/file-operation-logs/index'
  AND c.column_code = 'operName'
  AND current_column.id IS NULL;

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type,
                        order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createBy', '创建人', 'STRING', 12, '0', 'system', NOW()
FROM sys_page p
WHERE p.component = 'system/file-operation-logs/index'
  AND NOT EXISTS (
    SELECT 1 FROM sys_column c
    WHERE c.page_id = p.id AND c.column_code = 'createBy'
);

-- 同步已改名列的数据权限字段快照。
UPDATE sys_data_scope_column d
JOIN sys_column c ON c.id = d.column_id
JOIN sys_page p ON p.id = c.page_id
SET d.field_code = 'createBy', d.column_label = '创建人',
    d.update_by = 'system', d.update_time = NOW()
WHERE p.component = 'system/file-operation-logs/index'
  AND c.column_code = 'createBy' AND d.field_code = 'operName';

-- 已同时存在新旧列时停用旧列，避免动态查询继续使用已删除的属性。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.status = '1', c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'system/file-operation-logs/index'
  AND c.column_code = 'operName' AND c.status <> '1';

COMMIT;

-- 2026-10-30：班次规则、假日规则、异常日历页面资源；幂等执行，不默认授予角色。
START TRANSACTION;

-- 兼容尚未完成统一主键迁移的数据库，仅识别已知主键名称。
SET @calendar_page_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_page'
      AND column_name IN ('id', 'page_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_menu'
      AND column_name IN ('id', 'menu_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_menu_pk,
    '` INTO @calendar_menu_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '班次规则', 21, 'shift-rules', 'basic-data/shift-rules/index', 'ShiftRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/shift-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/shift-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'startDate', '起始日期', 'DATE', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'startDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'endDate', '截止日期', 'DATE', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'endDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'shiftHoursPerDay', '每天班次时长（小时）', 'NUMBER', NULL, 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'shiftHoursPerDay');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班次规则', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '假日规则', 22, 'holiday-rules', 'basic-data/holiday-rules/index', 'HolidayRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/holiday-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/holiday-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgCode', '组织编码', 'API', '/basic-data/organization/codeLabelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgName', '组织名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'holidayRule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'holidayRule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'isHolidayFlag', '是否假日', 'ENUM', 'YesNoFlag', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'isHolidayFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createBy', '创建人', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createTime', '创建时间', 'DATETIME', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateBy', '更新人', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'remark', '备注', 'STRING', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '异常日历', 23, 'exception-calendars', 'basic-data/exception-calendars/index', 'ExceptionCalendars', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/exception-calendars/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/exception-calendars/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceCode', '资源编码', 'API', '/basic-data/resource/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceName', '资源名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'rule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'rule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'maintenanceHours', '维护保养时长（小时）', 'NUMBER', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'maintenanceHours');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'sourceType', '来源', 'ENUM', 'ExceptionCalendarSourceType', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'sourceType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

COMMIT;

-- 物料供应方法页面资源，按HTML“工艺与供应”分类；不默认授予角色。
-- 通过元数据兼容主键 id 与历史 page_id/menu_id；使用当前数据库的实际主键。
START TRANSACTION;
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @supply_parent_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '工艺与供应', @supply_parent_id, '基础数据管理', 11, 'ibp-process-supply', '0', '0', 'layers', 'system', NOW()
WHERE @supply_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-process-supply');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_menu_id FROM sys_menu WHERE path = ''ibp-process-supply'' LIMIT 1');
SET @supply_menu_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @supply_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @supply_parent_id
AND @supply_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @supply_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '物料供应方法', 28, 'supply-methods', 'basic-data/supply-methods/index', 'SupplyMethods', '0', '0', 'git-branch', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/supply-methods/index');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_page_id FROM sys_page WHERE component = ''basic-data/supply-methods/index'' LIMIT 1');
SET @supply_page_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @supply_menu_id, @supply_page_id
WHERE @supply_menu_id IS NOT NULL AND @supply_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @supply_menu_id AND page_id = @supply_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemName', '物料名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'bomVersion', 'BOM版本', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'bomVersion');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'standardRoutingId', '标准工艺路线编码', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'standardRoutingId');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationCode', '计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationName', '计划地点名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodType', '方法类型', 'ENUM', 'SupplyMethodType', 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'sourceCode', '来源编码', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'sourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMin', '批量下限', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMin');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeInc', '批量增量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeInc');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMax', '批量上限', 'NUMBER', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMax');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'fixedLeadTimeDays', '固定提前期（天）', 'NUMBER', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'fixedLeadTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'yieldRate', '产出率', 'NUMBER', NULL, 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'yieldRate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodPriority', '优先级', 'NUMBER', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodPriority');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'defaultFlag', '是否默认', 'ENUM', 'YesNoFlag', 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'defaultFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createBy', '创建人', 'STRING', NULL, 19, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createTime', '创建时间', 'DATETIME', NULL, 20, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateBy', '更新人', 'STRING', NULL, 21, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 22, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'remark', '备注', 'STRING', NULL, 23, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'remark');

COMMIT;

-- 转运路径按HTML“转运与补货”分类登记；不默认授予角色。
-- 通过元数据兼容当前 id 及历史 menu_id/page_id 主键。
START TRANSACTION;
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @transfer_parent_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '转运与补货', @transfer_parent_id, '基础数据管理', 12, 'ibp-transfer-replenishment', '0', '0', 'truck', 'system', NOW()
WHERE @transfer_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-transfer-replenishment');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_menu_id FROM sys_menu WHERE path = ''ibp-transfer-replenishment'' LIMIT 1');
SET @transfer_menu_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @transfer_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @transfer_parent_id
AND @transfer_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @transfer_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '转运路径', 29, 'transfer-paths', 'basic-data/transfer-paths/index', 'TransferPaths', '0', '0', 'truck', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/transfer-paths/index');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_page_id FROM sys_page WHERE component = ''basic-data/transfer-paths/index'' LIMIT 1');
SET @transfer_page_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @transfer_menu_id, @transfer_page_id
WHERE @transfer_menu_id IS NOT NULL AND @transfer_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @transfer_menu_id AND page_id = @transfer_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocation', '来源计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocationName', '来源计划地点名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocation', '终点计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocationName', '终点计划地点名称', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemName', '物料名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'transitTimeDays', '转运时长（天）', 'NUMBER', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'transitTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'unitTransferCost', '单位转运成本（元/件）', 'NUMBER', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'unitTransferCost');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'minTransferQty', '最小转运批量', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'minTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'maxTransferQty', '最大转运批量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'maxTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createBy', '创建人', 'STRING', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createTime', '创建时间', 'DATETIME', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateBy', '更新人', 'STRING', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'remark', '备注', 'STRING', NULL, 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'remark');

COMMIT;

-- 2026-10-30：历史 demand 服务资源更名为 mps，随后继续迁移基础业务至 basic-data。
UPDATE sys_page
SET component = CONCAT('mps/', SUBSTRING(component, CHAR_LENGTH('hk-demand/') + 1))
WHERE component LIKE 'hk-demand/%';

UPDATE sys_column
SET data_source = CONCAT('/mps/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/%';

UPDATE sys_menu
SET path = 'mps'
WHERE path = 'demand';

UPDATE sys_system
SET system_code = 'mps', path = REPLACE(path, '/demand', '/mps')
WHERE system_code = 'demand';

-- 客户、客户订单行、其他需求迁移至 basic-data，只修改页面组件与关联接口地址。
-- 保留原页面、按钮、列、菜单关系及角色授权，不重建业务表、不移动或删除业务数据。
USE `hk`;
START TRANSACTION;

UPDATE sys_page
SET component = 'basic-data/customers/index'
WHERE component IN ('mps/customers/index', 'hk-demand/customers/index', 'mps/ibp/customer-information/index', 'hk-demand/ibp/customer-information/index', 'basic-data/ibp/customer-information/index');

UPDATE sys_page
SET component = 'basic-data/sales-orders/index'
WHERE component IN ('mps/sales-orders/index', 'hk-demand/sales-orders/index', 'mps/ibp/order-information/index', 'hk-demand/ibp/order-information/index', 'basic-data/ibp/order-information/index');

UPDATE sys_page
SET component = 'basic-data/demands/index'
WHERE component IN ('mps/demands/index', 'hk-demand/demands/index');

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

COMMIT;

-- 2026-10-30：新增资源池耗材消耗页面、按钮与列；沿用基础数据菜单，不默认授予角色。

INSERT INTO sys_menu (parent_id, menu_name, path, order_num, visible, status, icon, create_by, create_time)
SELECT parent.id, '资源池耗材消耗', 'pool-consumables', 30, '0', '0', 'box', 'system', NOW()
FROM sys_menu parent WHERE parent.path = 'ibp-basic-data'
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'pool-consumables');

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, child.id FROM sys_menu child
JOIN sys_menu parent ON parent.id = child.parent_id
JOIN sys_system_menu sm ON sm.menu_id = parent.id
WHERE child.path = 'pool-consumables' AND parent.path = 'ibp-basic-data'
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = child.id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '资源池耗材消耗', 30, 'pool-consumables', 'basic-data/pool-consumables/index', 'PoolConsumables', '0', '0', 'box', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/pool-consumables/index');

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT m.id, p.id FROM sys_menu m JOIN sys_page p ON p.component = 'basic-data/pool-consumables/index'
WHERE m.path = 'pool-consumables'
AND NOT EXISTS (SELECT 1 FROM sys_menu_page target WHERE target.menu_id = m.id AND target.page_id = p.id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '查询', 1, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '新增', 2, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '编辑', 3, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '删除', 4, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '导入', 5, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '导出', 6, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'poolCode', '资源池编码', 'API', '/basic-data/resourcePool/labelValueOptions', 1, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'poolCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'poolName', '资源池名称', 'STRING', NULL, 2, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'poolName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'outputItemCode', '产出物料编码', 'API', '/basic-data/item/codeOptions', 3, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'outputItemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'outputItemName', '产出物料名称', 'STRING', NULL, 4, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'outputItemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumableItemCode', '耗材备件编码', 'API', '/basic-data/item/codeOptions', 5, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumableItemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumableItemName', '耗材备件名称', 'STRING', NULL, 6, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumableItemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumptionBaseType', '消耗基数类型', 'ENUM', 'ConsumptionBaseType', 7, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumptionBaseType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumptionRate', '消耗系数', 'NUMBER', NULL, 8, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumptionRate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 9, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 10, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 11, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createBy', '创建人', 'STRING', NULL, 12, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createTime', '创建时间', 'DATETIME', NULL, 13, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'updateBy', '更新人', 'STRING', NULL, 14, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'updateTime', '更新时间', 'DATETIME', NULL, 15, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'remark', '备注', 'STRING', NULL, 16, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'remark');

-- 2026-11-02：shugen/main 移除任务调度、工作流页面及依赖的权限配置。
-- 仅清理页面资源，不删除系统平台、部门范围主规则或历史业务表。
START TRANSACTION;

DELETE scope_column FROM sys_data_scope_column scope_column
JOIN sys_page p ON p.id = scope_column.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE grant_row FROM sys_role_btn grant_row
JOIN sys_page p ON p.id = grant_row.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE grant_row FROM sys_role_column grant_row
JOIN sys_page p ON p.id = grant_row.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE grant_row FROM sys_role_page grant_row
JOIN sys_page p ON p.id = grant_row.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE favorite FROM sys_user_favorite_page favorite
JOIN sys_page p ON p.id = favorite.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE relation_row FROM sys_menu_page relation_row
JOIN sys_page p ON p.id = relation_row.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE btn FROM sys_btn btn
JOIN sys_page p ON p.id = btn.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE col FROM sys_column col
JOIN sys_page p ON p.id = col.page_id
WHERE p.component LIKE 'hk-job/%' OR p.component LIKE 'hk-workflow/%'
   OR p.path LIKE 'job/%' OR p.path LIKE 'workflow/%';

DELETE FROM sys_page
WHERE component LIKE 'hk-job/%' OR component LIKE 'hk-workflow/%'
   OR path LIKE 'job/%' OR path LIKE 'workflow/%';

DELETE grant_row FROM sys_role_menu grant_row
JOIN sys_menu menu_row ON menu_row.id = grant_row.menu_id
WHERE menu_row.path IN ('job-management', 'workflow-management');

DELETE relation_row FROM sys_system_menu relation_row
JOIN sys_menu menu_row ON menu_row.id = relation_row.menu_id
WHERE menu_row.path IN ('job-management', 'workflow-management');

DELETE relation_row FROM sys_menu_page relation_row
JOIN sys_menu menu_row ON menu_row.id = relation_row.menu_id
WHERE menu_row.path IN ('job-management', 'workflow-management');

DELETE FROM sys_menu WHERE path IN ('job-management', 'workflow-management');

COMMIT;

-- 2026-11-02：新增导入日志页面，绑定系统日志菜单，登记查询、重置、详情及日志字段，不默认授予角色。
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time, remark)
SELECT 0, '导入日志', 5, 'import-logs', 'system/import-logs/index', 'import-logs', '0', '0', 'upload', 'system', NOW(), '数据导入记录与错误明细'
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE path = 'import-logs' OR component = 'system/import-logs/index');

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT m.id, p.id FROM sys_menu m JOIN sys_page p ON p.path = 'import-logs'
WHERE m.path = 'log'
AND NOT EXISTS (SELECT 1 FROM sys_menu_page target WHERE target.menu_id = m.id AND target.page_id = p.id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, actions.btn_name, actions.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (SELECT '查询' AS btn_name, 1 AS order_num UNION ALL SELECT '重置', 2 UNION ALL SELECT '详情', 3) actions
WHERE p.path = 'import-logs'
AND NOT EXISTS (SELECT 1 FROM sys_btn b WHERE b.page_id = p.id AND b.btn_name = actions.btn_name);

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type, NULL, fields.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (
    SELECT 'businessType' AS column_code, '业务类型' AS column_name, 'STRING' AS data_type, 1 AS order_num
    UNION ALL SELECT 'totalCount', '总条数', 'NUMBER', 2
    UNION ALL SELECT 'successCount', '成功条数', 'NUMBER', 3
    UNION ALL SELECT 'errorCount', '失败条数', 'NUMBER', 4
    UNION ALL SELECT 'errorLog', '错误明细', 'STRING', 5
    UNION ALL SELECT 'createBy', '创建人', 'STRING', 6
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 7
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 8
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 9
    UNION ALL SELECT 'remark', '备注', 'STRING', 10
) fields
WHERE p.path = 'import-logs'
AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = fields.column_code);

-- 2026-11-02：规范登录日志代码及页面命名为 loginInfo，保留页面标识与既有授权，补齐基础列资源。
UPDATE sys_page
SET path = 'loginInfo', component = 'system/loginInfo/index', icon = 'loginInfo',
    route_name = CASE WHEN route_name IN ('logininfor', 'logininfors', 'login-infor') THEN 'loginInfo' ELSE route_name END,
    perms = REPLACE(perms, 'system:logininfor:', 'system:loginInfo:'), update_by = 'system', update_time = NOW()
WHERE path IN ('logininfor', 'logininfors', 'login-infor')
   OR component IN ('system/logininfor/index', 'system/logininfor');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type, NULL, fields.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (
    SELECT 'createBy' AS column_code, '创建人' AS column_name, 'STRING' AS data_type, 6 AS order_num
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 7
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 8
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 9
    UNION ALL SELECT 'remark', '备注', 'STRING', 10
) fields
WHERE p.component = 'system/loginInfo/index'
AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = fields.column_code);

-- 2026-11-02：用户技术编号退出可见列与查询配置，部门排序只通过新增/编辑维护。
UPDATE sys_column c
INNER JOIN sys_page p ON p.id = c.page_id
SET c.status = '1', c.update_by = 'system', c.update_time = NOW()
WHERE (p.component = 'system/user/index' OR p.path IN ('user', 'users'))
  AND c.column_code IN ('id', 'userId')
  AND c.status <> '1';

UPDATE sys_btn b
INNER JOIN sys_page p ON p.id = b.page_id
SET b.status = '1', b.update_by = 'system', b.update_time = NOW()
WHERE (p.component = 'system/dept/index' OR p.path IN ('dept', 'depts'))
  AND b.btn_name = '保存排序'
  AND b.status <> '1';

-- 2026-11-02：补齐生产组织及同类列表的基础展示列，保留既有列标识、启停状态与角色授权。
-- 页面共用 SystemAuditTableColumns；仅补齐缺失资源，不为普通角色自动授予新增列。
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type,
                        data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type,
       NULL, COALESCE((SELECT MAX(current_column.order_num)
                       FROM sys_column current_column WHERE current_column.page_id = p.id), 0) + fields.field_order,
       '0', 'system', NOW()
FROM sys_page p
CROSS JOIN (
    SELECT 'createBy' AS column_code, '创建人' AS column_name, 'STRING' AS data_type, 1 AS field_order
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 2
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 3
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 4
    UNION ALL SELECT 'remark', '备注', 'STRING', 5
) fields
WHERE (p.component IN (
           'basic-data/organizations/index',
           'basic-data/items/index', 'basic-data/item-specifications/index',
           'basic-data/item-substitutes/index', 'basic-data/item-families/index',
           'basic-data/item-groups/index', 'basic-data/item-group-specifications/index',
           'basic-data/standard-bom-data/index',
           'basic-data/warehouses/index')
       OR p.path IN (
           'organizations', 'items', 'item-specifications', 'item-substitutes',
           'item-families', 'item-group-specifications',
           'ibp/standard-bom-data', 'warehouses'))
  AND NOT EXISTS (
      SELECT 1 FROM sys_column existing
      WHERE existing.page_id = p.id
        AND existing.column_code COLLATE utf8mb4_unicode_ci = fields.column_code COLLATE utf8mb4_unicode_ci
  );

-- 2026-11-03：仓库、BOM、物料替代料关联查询使用编码分页下拉
-- 查询字段保留业务编码，选项展示名称与编码；不使用返回技术主键的下拉接口。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.data_type = 'API',
    c.order_num = CASE c.column_code
        WHEN 'orgCode' THEN 1
        WHEN 'primaryItemCode' THEN 0
        WHEN 'substituteItemCode' THEN 1
        ELSE c.order_num
    END,
    c.data_source = CASE
        WHEN p.component = 'basic-data/warehouses/index'
            THEN '/basic-data/organization/codeLabelValueOptions'
        ELSE '/basic-data/item/codeOptions'
    END,
    c.data_source_params = NULL,
    c.update_by = 'system',
    c.update_time = NOW()
WHERE (p.component = 'basic-data/warehouses/index' AND c.column_code = 'orgCode')
   OR (p.component = 'basic-data/standard-bom-data/index'
       AND c.column_code IN ('materialCode', 'parentMaterialCode'))
   OR (p.component = 'basic-data/item-substitutes/index'
       AND c.column_code IN ('primaryItemCode', 'substituteItemCode'));

-- 2026-11-03：事件投递标准查询及枚举数据源修正



-- 2026-11-04：销售订单编号更名为订单编码，保留列标识及既有角色列权限关联。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.column_code = 'orderCode',
    c.column_name = '订单编码',
    c.update_by = 'system',
    c.update_time = NOW()
WHERE p.component = 'basic-data/sales-orders/index'
  AND c.column_code = 'orderLineId';

-- 2026-11-04：销售订单增加订单行号，按订单编码与订单行号区分业务记录。
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source,
                        order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'orderLineNo', '订单行号', 'STRING', NULL, 2, '0', 'system', NOW()
FROM sys_page p
WHERE p.component = 'basic-data/sales-orders/index'
  AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = 'orderLineNo');

UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.order_num = FIELD(c.column_code, 'orderCode', 'orderLineNo', 'customerCode', 'customerName',
                       'planUnitId', 'orderQty', 'deliveryDate', 'priority', 'acceptEarlyFlag',
                       'earlyToleranceDays', 'lateToleranceDays', 'delayCostRate', 'customerOrderNo',
                       'status', 'createBy', 'createTime', 'updateBy', 'updateTime', 'remark')
WHERE p.component = 'basic-data/sales-orders/index'
  AND c.column_code IN ('orderCode', 'orderLineNo', 'customerCode', 'customerName', 'planUnitId',
                        'orderQty', 'deliveryDate', 'priority', 'acceptEarlyFlag', 'earlyToleranceDays',
                        'lateToleranceDays', 'delayCostRate', 'customerOrderNo', 'status', 'createBy',
                        'createTime', 'updateBy', 'updateTime', 'remark');

-- 已有订单编码展示权限的角色同步获得订单行号展示权限，保留原系统、菜单、页面范围。
INSERT INTO sys_role_column (role_id, system_id, menu_id, page_id, column_id)
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, n.id
FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id AND c.column_code = 'orderCode'
JOIN sys_page p ON p.id = c.page_id AND p.component = 'basic-data/sales-orders/index'
JOIN sys_column n ON n.page_id = p.id AND n.column_code = 'orderLineNo'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_column existing
    WHERE existing.role_id = r.role_id AND existing.system_id = r.system_id
      AND existing.menu_id = r.menu_id AND existing.page_id = r.page_id AND existing.column_id = n.id
);


-- 2026-11-09：订单行执行关联字段更名，保留原列资源ID及既有角色列授权。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.column_code = 'orderLineId', c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'mps/order-executions/index'
  AND c.column_code = 'customerOrderLineId';

-- 2026-11-09：订单行执行页面、按钮、列及MPS菜单关系；不自动授予角色。
USE `hk`;
START TRANSACTION;
INSERT INTO sys_page (parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'订单行执行',30,'order-executions','mps/order-executions/index','OrderExecutions',1,0,'0','0','mps:orderExecution:list','list','system',NOW(),'订单行执行当前态管理'
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='mps/order-executions/index' OR path='order-executions');
SET @order_execution_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/order-executions/index' OR path='order-executions');
UPDATE sys_page SET page_name='订单行执行',path='order-executions',component='mps/order-executions/index',route_name='OrderExecutions',update_by='system',update_time=NOW()
WHERE id=@order_execution_page_id;
INSERT INTO sys_btn (page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @order_execution_page_id,'订单行执行',b.btn_name,b.order_num,'0','system',NOW()
FROM (
SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num
) b WHERE @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_btn x WHERE x.page_id=@order_execution_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column (page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @order_execution_page_id,'订单行执行',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (
SELECT 'orderLineId' AS column_code,'客户订单行' AS column_name,'API' AS data_type,'/basic-data/salesOrder/lineOptions' AS data_source,1 AS order_num
UNION ALL
SELECT 'orderCode' AS column_code,'订单编码' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'orderLineNo' AS column_code,'订单行号' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'status' AS column_code,'执行状态' AS column_name,'ENUM' AS data_type,'OrderExecutionStatus' AS data_source,4 AS order_num
UNION ALL
SELECT 'expectedFinishDate' AS column_code,'预计完工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,5 AS order_num
UNION ALL
SELECT 'actualCompletedQty' AS column_code,'实际完成数量' AS column_name,'NUMBER' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'actualStartDate' AS column_code,'实际开工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'actualFinishDate' AS column_code,'实际完工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'dataSource' AS column_code,'数据来源' AS column_name,'ENUM' AS data_type,'OrderExecutionDataSource' AS data_source,11 AS order_num
UNION ALL
SELECT 'itemCode' AS column_code,'物料编码' AS column_name,'STRING' AS data_type,NULL AS data_source,12 AS order_num
UNION ALL
SELECT 'itemName' AS column_code,'物料名称' AS column_name,'STRING' AS data_type,NULL AS data_source,13 AS order_num
UNION ALL
SELECT 'planLocationCode' AS column_code,'计划地点编码' AS column_name,'STRING' AS data_type,NULL AS data_source,14 AS order_num
UNION ALL
SELECT 'planLocationName' AS column_code,'计划地点名称' AS column_name,'STRING' AS data_type,NULL AS data_source,15 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,16 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,17 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,18 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,19 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,20 AS order_num
) c WHERE @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_column x WHERE x.page_id=@order_execution_page_id AND x.column_code=c.column_code);
INSERT INTO sys_system_menu (system_id,menu_id)
SELECT s.id,m.id FROM sys_system s CROSS JOIN sys_menu m
WHERE s.system_code='MPS' AND m.path='ibp-demand-data'
AND NOT EXISTS (SELECT 1 FROM sys_system_menu sm WHERE sm.system_id=s.id AND sm.menu_id=m.id);
INSERT INTO sys_menu_page (menu_id,page_id)
SELECT m.id,@order_execution_page_id FROM sys_menu m
WHERE m.path='ibp-demand-data' AND @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id=m.id AND mp.page_id=@order_execution_page_id);
COMMIT;

-- 2026-11-09：订单行执行沿用默认更新时间，将原状态日期列授权合并至更新时间。
START TRANSACTION;
INSERT INTO sys_role_column (role_id, system_id, menu_id, page_id, column_id)
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, n.id
FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id AND c.column_code = 'statusUpdateTime'
JOIN sys_page p ON p.id = c.page_id AND p.component = 'mps/order-executions/index'
JOIN sys_column n ON n.page_id = p.id AND n.column_code = 'updateTime'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_column existing
    WHERE existing.role_id = r.role_id AND existing.system_id = r.system_id
      AND existing.menu_id = r.menu_id AND existing.page_id = r.page_id AND existing.column_id = n.id
);
DELETE r FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id
JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'statusUpdateTime';
DELETE c FROM sys_column c JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'statusUpdateTime';
COMMIT;

-- 2026-11-09：删除订单行执行当前标准工序字段及对应列授权。
START TRANSACTION;
DELETE r FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id
JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'currentStage';
DELETE c FROM sys_column c JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'currentStage';
COMMIT;

-- 2026-11-11 班组日历实例页面、按钮与列资源；不默认授予角色。
-- 兼容尚未完成统一主键迁移的数据库，仅识别已知主键名称。
SET @calendar_page_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_page'
      AND column_name IN ('id', 'page_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_menu'
      AND column_name IN ('id', 'menu_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_menu_pk,
    '` INTO @calendar_menu_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '班组日历实例', 24, 'shift-group-calendar-instances', 'basic-data/shift-group-calendar-instances/index', 'ShiftGroupCalendarInstances', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/shift-group-calendar-instances/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/shift-group-calendar-instances/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'calDate', '日期', 'DATE', NULL, 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'calDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'effectiveAvailableHours', '有效可用小时数', 'NUMBER', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'effectiveAvailableHours');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'shiftRuleId', '班次规则', 'API', '/basic-data/shiftRule/labelValueOptions', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'shiftRuleId');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'generatedAt', '日期内可用时间', 'STRING', NULL, 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'generatedAt');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '班组日历实例', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');


-- 2026-11-11 移除本次生成的假日规则关联字段，保留可能已有授权关系。
UPDATE sys_column SET status = '1', update_by = 'system', update_time = NOW()
WHERE page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/shift-group-calendar-instances/index' LIMIT 1)
  AND column_code = 'hitHolidayRuleId';

-- 2026-11-11 班次规则移除资源池字段，禁用旧列但保留授权记录。
UPDATE sys_column SET status = '1', update_by = 'system', update_time = NOW()
WHERE page_id = (SELECT id FROM sys_page WHERE component = 'basic-data/shift-rules/index' LIMIT 1)
  AND column_code IN ('poolId', 'poolCode', 'poolName');

-- 2026-11-11 班次规则新增编码、名称，编码唯一。
SET @shift_rule_page = (SELECT id FROM sys_page WHERE component IN ('basic-data/shift-rules/index', 'hk-basic-data/shift-rules/index') ORDER BY (component = 'basic-data/shift-rules/index') DESC LIMIT 1);
INSERT INTO sys_column (page_id,page_name,parent_id,column_code,column_name,data_type,order_num,status,create_by,create_time)
SELECT @shift_rule_page,'班次规则',0,'shiftCode','班次编码','STRING',1,'0','system',NOW()
WHERE @shift_rule_page IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@shift_rule_page AND column_code='shiftCode');
INSERT INTO sys_column (page_id,page_name,parent_id,column_code,column_name,data_type,order_num,status,create_by,create_time)
SELECT @shift_rule_page,'班次规则',0,'shiftName','班次名称','STRING',2,'0','system',NOW()
WHERE @shift_rule_page IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id=@shift_rule_page AND column_code='shiftName');

-- 兼容现存带历史服务前缀的班次规则页面，保持原页面及授权关系。
UPDATE sys_column SET status='1',update_by='system',update_time=NOW() WHERE page_id=@shift_rule_page AND column_code IN ('poolId','poolCode','poolName');

-- 2026-11-11 班组日历实例关联字段改名并补充班次规则快照。
SET @sgci_page = (SELECT id FROM sys_page WHERE component='basic-data/shift-group-calendar-instances/index' LIMIT 1);
UPDATE sys_column SET column_code='shiftRuleId',column_name='班次规则',update_by='system',update_time=NOW()
WHERE page_id=@sgci_page AND column_code='hitShiftRuleId';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,order_num,status,create_by,create_time)
SELECT @sgci_page,'班组日历实例',0,'shiftRuleCode','班次规则编码','STRING',4,'0','system',NOW() WHERE @sgci_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sgci_page AND column_code='shiftRuleCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,order_num,status,create_by,create_time)
SELECT @sgci_page,'班组日历实例',0,'shiftRuleName','班次规则名称','STRING',5,'0','system',NOW() WHERE @sgci_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@sgci_page AND column_code='shiftRuleName');

-- 2026-11-11 资源日历实例页面与权限资源，不默认授予角色。
SET @calendar_page_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_page'
      AND column_name IN ('id', 'page_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_menu'
      AND column_name IN ('id', 'menu_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_menu_pk,
    '` INTO @calendar_menu_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '对象', 21, 'shift-rules', 'basic-data/shift-rules/index', 'ShiftRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/shift-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/shift-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'startDate', '起始日期', 'DATE', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'startDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'endDate', '截止日期', 'DATE', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'endDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'shiftHoursPerDay', '每天班次时长（小时）', 'NUMBER', NULL, 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'shiftHoursPerDay');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '对象', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '假日规则', 22, 'holiday-rules', 'basic-data/holiday-rules/index', 'HolidayRules', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/holiday-rules/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/holiday-rules/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgCode', '组织编码', 'API', '/basic-data/organization/codeLabelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'orgName', '组织名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'orgName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'holidayRule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'holidayRule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'isHolidayFlag', '是否假日', 'ENUM', 'YesNoFlag', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'isHolidayFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createBy', '创建人', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'createTime', '创建时间', 'DATETIME', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateBy', '更新人', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '假日规则', 0, 'remark', '备注', 'STRING', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '异常日历', 23, 'exception-calendars', 'basic-data/exception-calendars/index', 'ExceptionCalendars', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/exception-calendars/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/exception-calendars/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceCode', '资源编码', 'API', '/basic-data/resource/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'resourceName', '资源名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'resourceName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'rule', '规则', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'rule');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'maintenanceHours', '维护保养时长（小时）', 'NUMBER', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'maintenanceHours');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'sourceType', '来源', 'ENUM', 'ExceptionCalendarSourceType', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'sourceType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '异常日历', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');

COMMIT;

-- 物料供应方法页面资源，按HTML“工艺与供应”分类；不默认授予角色。
-- 通过元数据兼容主键 id 与历史 page_id/menu_id；使用当前数据库的实际主键。
START TRANSACTION;
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @supply_parent_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '工艺与供应', @supply_parent_id, '基础数据管理', 11, 'ibp-process-supply', '0', '0', 'layers', 'system', NOW()
WHERE @supply_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-process-supply');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_menu_id FROM sys_menu WHERE path = ''ibp-process-supply'' LIMIT 1');
SET @supply_menu_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @supply_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @supply_parent_id
AND @supply_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @supply_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '物料供应方法', 28, 'supply-methods', 'basic-data/supply-methods/index', 'SupplyMethods', '0', '0', 'git-branch', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/supply-methods/index');
SET @supply_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @supply_lookup_sql = CONCAT('SELECT `', @supply_pk, '` INTO @supply_page_id FROM sys_page WHERE component = ''basic-data/supply-methods/index'' LIMIT 1');
SET @supply_page_id = NULL;
PREPARE supply_lookup FROM @supply_lookup_sql;
EXECUTE supply_lookup;
DEALLOCATE PREPARE supply_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @supply_menu_id, @supply_page_id
WHERE @supply_menu_id IS NOT NULL AND @supply_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @supply_menu_id AND page_id = @supply_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @supply_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'itemName', '物料名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'bomVersion', 'BOM版本', 'STRING', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'bomVersion');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'standardRoutingId', '标准工艺路线编码', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'standardRoutingId');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationCode', '计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'planLocationName', '计划地点名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'planLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodType', '方法类型', 'ENUM', 'SupplyMethodType', 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'sourceCode', '来源编码', 'STRING', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'sourceCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMin', '批量下限', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMin');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeInc', '批量增量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeInc');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'lotSizeMax', '批量上限', 'NUMBER', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'lotSizeMax');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'fixedLeadTimeDays', '固定提前期（天）', 'NUMBER', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'fixedLeadTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'yieldRate', '产出率', 'NUMBER', NULL, 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'yieldRate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'methodPriority', '优先级', 'NUMBER', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'methodPriority');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'defaultFlag', '是否默认', 'ENUM', 'YesNoFlag', 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'defaultFlag');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createBy', '创建人', 'STRING', NULL, 19, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'createTime', '创建时间', 'DATETIME', NULL, 20, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateBy', '更新人', 'STRING', NULL, 21, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 22, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @supply_page_id, '物料供应方法', 0, 'remark', '备注', 'STRING', NULL, 23, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @supply_page_id AND column_code = 'remark');

COMMIT;

-- 转运路径按HTML“转运与补货”分类登记；不默认授予角色。
-- 通过元数据兼容当前 id 及历史 menu_id/page_id 主键。
START TRANSACTION;
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_parent_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
SET @transfer_parent_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu (menu_name, parent_id, parent_menu_name, order_num, path, visible, status, icon, create_by, create_time)
SELECT '转运与补货', @transfer_parent_id, '基础数据管理', 12, 'ibp-transfer-replenishment', '0', '0', 'truck', 'system', NOW()
WHERE @transfer_parent_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'ibp-transfer-replenishment');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_menu' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_menu_id FROM sys_menu WHERE path = ''ibp-transfer-replenishment'' LIMIT 1');
SET @transfer_menu_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, @transfer_menu_id FROM sys_system_menu sm WHERE sm.menu_id = @transfer_parent_id
AND @transfer_menu_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = @transfer_menu_id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '转运路径', 29, 'transfer-paths', 'basic-data/transfer-paths/index', 'TransferPaths', '0', '0', 'truck', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/transfer-paths/index');
SET @transfer_pk = (SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_page' AND CONSTRAINT_NAME = 'PRIMARY' LIMIT 1);
SET @transfer_lookup_sql = CONCAT('SELECT `', @transfer_pk, '` INTO @transfer_page_id FROM sys_page WHERE component = ''basic-data/transfer-paths/index'' LIMIT 1');
SET @transfer_page_id = NULL;
PREPARE transfer_lookup FROM @transfer_lookup_sql;
EXECUTE transfer_lookup;
DEALLOCATE PREPARE transfer_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @transfer_menu_id, @transfer_page_id
WHERE @transfer_menu_id IS NOT NULL AND @transfer_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page WHERE menu_id = @transfer_menu_id AND page_id = @transfer_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @transfer_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocation', '来源计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'fromPlanLocationName', '来源计划地点名称', 'STRING', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'fromPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocation', '终点计划地点编码', 'API', '/basic-data/planLocation/labelValueOptions', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocation');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'toPlanLocationName', '终点计划地点名称', 'STRING', NULL, 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'toPlanLocationName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemCode', '物料编码', 'API', '/basic-data/item/codeOptions', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'itemName', '物料名称', 'STRING', NULL, 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'itemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'transitTimeDays', '转运时长（天）', 'NUMBER', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'transitTimeDays');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'unitTransferCost', '单位转运成本（元/件）', 'NUMBER', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'unitTransferCost');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'minTransferQty', '最小转运批量', 'NUMBER', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'minTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'maxTransferQty', '最大转运批量', 'NUMBER', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'maxTransferQty');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 12, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 13, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createBy', '创建人', 'STRING', NULL, 14, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'createTime', '创建时间', 'DATETIME', NULL, 15, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateBy', '更新人', 'STRING', NULL, 16, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 17, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @transfer_page_id, '转运路径', 0, 'remark', '备注', 'STRING', NULL, 18, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @transfer_page_id AND column_code = 'remark');

COMMIT;

-- 2026-10-30：历史 demand 服务资源更名为 mps，随后继续迁移基础业务至 basic-data。
UPDATE sys_page
SET component = CONCAT('mps/', SUBSTRING(component, CHAR_LENGTH('hk-demand/') + 1))
WHERE component LIKE 'hk-demand/%';

UPDATE sys_column
SET data_source = CONCAT('/mps/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/%';

UPDATE sys_menu
SET path = 'mps'
WHERE path = 'demand';

UPDATE sys_system
SET system_code = 'mps', path = REPLACE(path, '/demand', '/mps')
WHERE system_code = 'demand';

-- 客户、客户订单行、其他需求迁移至 basic-data，只修改页面组件与关联接口地址。
-- 保留原页面、按钮、列、菜单关系及角色授权，不重建业务表、不移动或删除业务数据。
USE `hk`;
START TRANSACTION;

UPDATE sys_page
SET component = 'basic-data/customers/index'
WHERE component IN ('mps/customers/index', 'hk-demand/customers/index', 'mps/ibp/customer-information/index', 'hk-demand/ibp/customer-information/index', 'basic-data/ibp/customer-information/index');

UPDATE sys_page
SET component = 'basic-data/sales-orders/index'
WHERE component IN ('mps/sales-orders/index', 'hk-demand/sales-orders/index', 'mps/ibp/order-information/index', 'hk-demand/ibp/order-information/index', 'basic-data/ibp/order-information/index');

UPDATE sys_page
SET component = 'basic-data/demands/index'
WHERE component IN ('mps/demands/index', 'hk-demand/demands/index');

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/mps/') + 1))
WHERE data_source LIKE '/mps/customer/%'
   OR data_source LIKE '/mps/salesOrder/%'
   OR data_source LIKE '/mps/demand/%';

UPDATE sys_data_scope_column
SET data_source = CONCAT('/basic-data/', SUBSTRING(data_source, CHAR_LENGTH('/demand/') + 1))
WHERE data_source LIKE '/demand/customer/%'
   OR data_source LIKE '/demand/salesOrder/%'
   OR data_source LIKE '/demand/demand/%';

COMMIT;

-- 2026-10-30：新增资源池耗材消耗页面、按钮与列；沿用基础数据菜单，不默认授予角色。

INSERT INTO sys_menu (parent_id, menu_name, path, order_num, visible, status, icon, create_by, create_time)
SELECT parent.id, '资源池耗材消耗', 'pool-consumables', 30, '0', '0', 'box', 'system', NOW()
FROM sys_menu parent WHERE parent.path = 'ibp-basic-data'
AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE path = 'pool-consumables');

INSERT INTO sys_system_menu (system_id, menu_id)
SELECT sm.system_id, child.id FROM sys_menu child
JOIN sys_menu parent ON parent.id = child.parent_id
JOIN sys_system_menu sm ON sm.menu_id = parent.id
WHERE child.path = 'pool-consumables' AND parent.path = 'ibp-basic-data'
AND NOT EXISTS (SELECT 1 FROM sys_system_menu target WHERE target.system_id = sm.system_id AND target.menu_id = child.id);

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '资源池耗材消耗', 30, 'pool-consumables', 'basic-data/pool-consumables/index', 'PoolConsumables', '0', '0', 'box', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/pool-consumables/index');

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT m.id, p.id FROM sys_menu m JOIN sys_page p ON p.component = 'basic-data/pool-consumables/index'
WHERE m.path = 'pool-consumables'
AND NOT EXISTS (SELECT 1 FROM sys_menu_page target WHERE target.menu_id = m.id AND target.page_id = p.id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '查询', 1, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '新增', 2, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '编辑', 3, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '删除', 4, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '导入', 5, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '导出', 6, '0', 'system', NOW() FROM sys_page p
WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = p.id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'poolCode', '资源池编码', 'API', '/basic-data/resourcePool/labelValueOptions', 1, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'poolCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'poolName', '资源池名称', 'STRING', NULL, 2, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'poolName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'outputItemCode', '产出物料编码', 'API', '/basic-data/item/codeOptions', 3, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'outputItemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'outputItemName', '产出物料名称', 'STRING', NULL, 4, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'outputItemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumableItemCode', '耗材备件编码', 'API', '/basic-data/item/codeOptions', 5, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumableItemCode');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumableItemName', '耗材备件名称', 'STRING', NULL, 6, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumableItemName');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumptionBaseType', '消耗基数类型', 'ENUM', 'ConsumptionBaseType', 7, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumptionBaseType');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'consumptionRate', '消耗系数', 'NUMBER', NULL, 8, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'consumptionRate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'effectiveFrom', '生效日期起', 'DATE', NULL, 9, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'effectiveFrom');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'effectiveTo', '生效日期止', 'DATE', NULL, 10, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'effectiveTo');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 11, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createBy', '创建人', 'STRING', NULL, 12, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createTime', '创建时间', 'DATETIME', NULL, 13, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'updateBy', '更新人', 'STRING', NULL, 14, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'updateTime', '更新时间', 'DATETIME', NULL, 15, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'remark', '备注', 'STRING', NULL, 16, '0', 'system', NOW()
FROM sys_page p WHERE p.component = 'basic-data/pool-consumables/index'
AND NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = p.id AND column_code = 'remark');

-- 2026-11-02：新增导入日志页面，绑定系统日志菜单，登记查询、重置、详情及日志字段，不默认授予角色。
INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time, remark)
SELECT 0, '导入日志', 5, 'import-logs', 'system/import-logs/index', 'import-logs', '0', '0', 'upload', 'system', NOW(), '数据导入记录与错误明细'
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE path = 'import-logs' OR component = 'system/import-logs/index');

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT m.id, p.id FROM sys_menu m JOIN sys_page p ON p.path = 'import-logs'
WHERE m.path = 'log'
AND NOT EXISTS (SELECT 1 FROM sys_menu_page target WHERE target.menu_id = m.id AND target.page_id = p.id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, actions.btn_name, actions.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (SELECT '查询' AS btn_name, 1 AS order_num UNION ALL SELECT '重置', 2 UNION ALL SELECT '详情', 3) actions
WHERE p.path = 'import-logs'
AND NOT EXISTS (SELECT 1 FROM sys_btn b WHERE b.page_id = p.id AND b.btn_name = actions.btn_name);

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type, NULL, fields.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (
    SELECT 'businessType' AS column_code, '业务类型' AS column_name, 'STRING' AS data_type, 1 AS order_num
    UNION ALL SELECT 'totalCount', '总条数', 'NUMBER', 2
    UNION ALL SELECT 'successCount', '成功条数', 'NUMBER', 3
    UNION ALL SELECT 'errorCount', '失败条数', 'NUMBER', 4
    UNION ALL SELECT 'errorLog', '错误明细', 'STRING', 5
    UNION ALL SELECT 'createBy', '创建人', 'STRING', 6
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 7
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 8
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 9
    UNION ALL SELECT 'remark', '备注', 'STRING', 10
) fields
WHERE p.path = 'import-logs'
AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = fields.column_code);

-- 2026-11-02：规范登录日志代码及页面命名为 loginInfo，保留页面标识与既有授权，补齐基础列资源。
UPDATE sys_page
SET path = 'loginInfo', component = 'system/loginInfo/index', icon = 'loginInfo',
    route_name = CASE WHEN route_name IN ('logininfor', 'logininfors', 'login-infor') THEN 'loginInfo' ELSE route_name END,
    perms = REPLACE(perms, 'system:logininfor:', 'system:loginInfo:'), update_by = 'system', update_time = NOW()
WHERE path IN ('logininfor', 'logininfors', 'login-infor')
   OR component IN ('system/logininfor/index', 'system/logininfor');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type, NULL, fields.order_num, '0', 'system', NOW()
FROM sys_page p
JOIN (
    SELECT 'createBy' AS column_code, '创建人' AS column_name, 'STRING' AS data_type, 6 AS order_num
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 7
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 8
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 9
    UNION ALL SELECT 'remark', '备注', 'STRING', 10
) fields
WHERE p.component = 'system/loginInfo/index'
AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = fields.column_code);

-- 2026-11-02：用户技术编号退出可见列与查询配置，部门排序只通过新增/编辑维护。
UPDATE sys_column c
INNER JOIN sys_page p ON p.id = c.page_id
SET c.status = '1', c.update_by = 'system', c.update_time = NOW()
WHERE (p.component = 'system/user/index' OR p.path IN ('user', 'users'))
  AND c.column_code IN ('id', 'userId')
  AND c.status <> '1';

UPDATE sys_btn b
INNER JOIN sys_page p ON p.id = b.page_id
SET b.status = '1', b.update_by = 'system', b.update_time = NOW()
WHERE (p.component = 'system/dept/index' OR p.path IN ('dept', 'depts'))
  AND b.btn_name = '保存排序'
  AND b.status <> '1';

-- 2026-11-02：补齐生产组织及同类列表的基础展示列，保留既有列标识、启停状态与角色授权。
-- 页面共用 SystemAuditTableColumns；仅补齐缺失资源，不为普通角色自动授予新增列。
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type,
                        data_source, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type,
       NULL, COALESCE((SELECT MAX(current_column.order_num)
                       FROM sys_column current_column WHERE current_column.page_id = p.id), 0) + fields.field_order,
       '0', 'system', NOW()
FROM sys_page p
CROSS JOIN (
    SELECT 'createBy' AS column_code, '创建人' AS column_name, 'STRING' AS data_type, 1 AS field_order
    UNION ALL SELECT 'createTime', '创建时间', 'DATETIME', 2
    UNION ALL SELECT 'updateBy', '更新人', 'STRING', 3
    UNION ALL SELECT 'updateTime', '更新时间', 'DATETIME', 4
    UNION ALL SELECT 'remark', '备注', 'STRING', 5
) fields
WHERE (p.component IN (
           'basic-data/organizations/index',
           'basic-data/items/index', 'basic-data/item-specifications/index',
           'basic-data/item-substitutes/index', 'basic-data/item-families/index',
           'basic-data/item-groups/index', 'basic-data/item-group-specifications/index',
           'basic-data/standard-bom-data/index',
           'basic-data/warehouses/index')
       OR p.path IN (
           'organizations', 'items', 'item-specifications', 'item-substitutes',
           'item-families', 'item-group-specifications',
           'ibp/standard-bom-data', 'warehouses'))
  AND NOT EXISTS (
      SELECT 1 FROM sys_column existing
      WHERE existing.page_id = p.id
        AND existing.column_code COLLATE utf8mb4_unicode_ci = fields.column_code COLLATE utf8mb4_unicode_ci
  );

-- 2026-11-03：仓库、BOM、物料替代料关联查询使用编码分页下拉
-- 查询字段保留业务编码，选项展示名称与编码；不使用返回技术主键的下拉接口。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.data_type = 'API',
    c.order_num = CASE c.column_code
        WHEN 'orgCode' THEN 1
        WHEN 'primaryItemCode' THEN 0
        WHEN 'substituteItemCode' THEN 1
        ELSE c.order_num
    END,
    c.data_source = CASE
        WHEN p.component = 'basic-data/warehouses/index'
            THEN '/basic-data/organization/codeLabelValueOptions'
        ELSE '/basic-data/item/codeOptions'
    END,
    c.data_source_params = NULL,
    c.update_by = 'system',
    c.update_time = NOW()
WHERE (p.component = 'basic-data/warehouses/index' AND c.column_code = 'orgCode')
   OR (p.component = 'basic-data/standard-bom-data/index'
       AND c.column_code IN ('materialCode', 'parentMaterialCode'))
   OR (p.component = 'basic-data/item-substitutes/index'
       AND c.column_code IN ('primaryItemCode', 'substituteItemCode'));

-- 2026-11-03：事件投递标准查询及枚举数据源修正



-- 2026-11-04：销售订单编号更名为订单编码，保留列标识及既有角色列权限关联。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.column_code = 'orderCode',
    c.column_name = '订单编码',
    c.update_by = 'system',
    c.update_time = NOW()
WHERE p.component = 'basic-data/sales-orders/index'
  AND c.column_code = 'orderLineId';

-- 2026-11-04：销售订单增加订单行号，按订单编码与订单行号区分业务记录。
INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source,
                        order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'orderLineNo', '订单行号', 'STRING', NULL, 2, '0', 'system', NOW()
FROM sys_page p
WHERE p.component = 'basic-data/sales-orders/index'
  AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id = p.id AND c.column_code = 'orderLineNo');

UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.order_num = FIELD(c.column_code, 'orderCode', 'orderLineNo', 'customerCode', 'customerName',
                       'planUnitId', 'orderQty', 'deliveryDate', 'priority', 'acceptEarlyFlag',
                       'earlyToleranceDays', 'lateToleranceDays', 'delayCostRate', 'customerOrderNo',
                       'status', 'createBy', 'createTime', 'updateBy', 'updateTime', 'remark')
WHERE p.component = 'basic-data/sales-orders/index'
  AND c.column_code IN ('orderCode', 'orderLineNo', 'customerCode', 'customerName', 'planUnitId',
                        'orderQty', 'deliveryDate', 'priority', 'acceptEarlyFlag', 'earlyToleranceDays',
                        'lateToleranceDays', 'delayCostRate', 'customerOrderNo', 'status', 'createBy',
                        'createTime', 'updateBy', 'updateTime', 'remark');

-- 已有订单编码展示权限的角色同步获得订单行号展示权限，保留原系统、菜单、页面范围。
INSERT INTO sys_role_column (role_id, system_id, menu_id, page_id, column_id)
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, n.id
FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id AND c.column_code = 'orderCode'
JOIN sys_page p ON p.id = c.page_id AND p.component = 'basic-data/sales-orders/index'
JOIN sys_column n ON n.page_id = p.id AND n.column_code = 'orderLineNo'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_column existing
    WHERE existing.role_id = r.role_id AND existing.system_id = r.system_id
      AND existing.menu_id = r.menu_id AND existing.page_id = r.page_id AND existing.column_id = n.id
);


-- 2026-11-09：订单行执行关联字段更名，保留原列资源ID及既有角色列授权。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.column_code = 'orderLineId', c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'mps/order-executions/index'
  AND c.column_code = 'customerOrderLineId';

-- 2026-11-09：订单行执行页面、按钮、列及MPS菜单关系；不自动授予角色。
USE `hk`;
START TRANSACTION;
INSERT INTO sys_page (parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'订单行执行',30,'order-executions','mps/order-executions/index','OrderExecutions',1,0,'0','0','mps:orderExecution:list','list','system',NOW(),'订单行执行当前态管理'
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component='mps/order-executions/index' OR path='order-executions');
SET @order_execution_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/order-executions/index' OR path='order-executions');
UPDATE sys_page SET page_name='订单行执行',path='order-executions',component='mps/order-executions/index',route_name='OrderExecutions',update_by='system',update_time=NOW()
WHERE id=@order_execution_page_id;
INSERT INTO sys_btn (page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @order_execution_page_id,'订单行执行',b.btn_name,b.order_num,'0','system',NOW()
FROM (
SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num
) b WHERE @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_btn x WHERE x.page_id=@order_execution_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column (page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @order_execution_page_id,'订单行执行',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (
SELECT 'orderLineId' AS column_code,'客户订单行' AS column_name,'API' AS data_type,'/basic-data/salesOrder/lineOptions' AS data_source,1 AS order_num
UNION ALL
SELECT 'orderCode' AS column_code,'订单编码' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'orderLineNo' AS column_code,'订单行号' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'status' AS column_code,'执行状态' AS column_name,'ENUM' AS data_type,'OrderExecutionStatus' AS data_source,4 AS order_num
UNION ALL
SELECT 'expectedFinishDate' AS column_code,'预计完工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,5 AS order_num
UNION ALL
SELECT 'actualCompletedQty' AS column_code,'实际完成数量' AS column_name,'NUMBER' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'actualStartDate' AS column_code,'实际开工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'actualFinishDate' AS column_code,'实际完工日期' AS column_name,'DATE' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'dataSource' AS column_code,'数据来源' AS column_name,'ENUM' AS data_type,'OrderExecutionDataSource' AS data_source,11 AS order_num
UNION ALL
SELECT 'itemCode' AS column_code,'物料编码' AS column_name,'STRING' AS data_type,NULL AS data_source,12 AS order_num
UNION ALL
SELECT 'itemName' AS column_code,'物料名称' AS column_name,'STRING' AS data_type,NULL AS data_source,13 AS order_num
UNION ALL
SELECT 'planLocationCode' AS column_code,'计划地点编码' AS column_name,'STRING' AS data_type,NULL AS data_source,14 AS order_num
UNION ALL
SELECT 'planLocationName' AS column_code,'计划地点名称' AS column_name,'STRING' AS data_type,NULL AS data_source,15 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,16 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,17 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,18 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,19 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,20 AS order_num
) c WHERE @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_column x WHERE x.page_id=@order_execution_page_id AND x.column_code=c.column_code);
INSERT INTO sys_system_menu (system_id,menu_id)
SELECT s.id,m.id FROM sys_system s CROSS JOIN sys_menu m
WHERE s.system_code='MPS' AND m.path='ibp-demand-data'
AND NOT EXISTS (SELECT 1 FROM sys_system_menu sm WHERE sm.system_id=s.id AND sm.menu_id=m.id);
INSERT INTO sys_menu_page (menu_id,page_id)
SELECT m.id,@order_execution_page_id FROM sys_menu m
WHERE m.path='ibp-demand-data' AND @order_execution_page_id IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id=m.id AND mp.page_id=@order_execution_page_id);
COMMIT;

-- 2026-11-09：订单行执行沿用默认更新时间，将原状态日期列授权合并至更新时间。
START TRANSACTION;
INSERT INTO sys_role_column (role_id, system_id, menu_id, page_id, column_id)
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, n.id
FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id AND c.column_code = 'statusUpdateTime'
JOIN sys_page p ON p.id = c.page_id AND p.component = 'mps/order-executions/index'
JOIN sys_column n ON n.page_id = p.id AND n.column_code = 'updateTime'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_column existing
    WHERE existing.role_id = r.role_id AND existing.system_id = r.system_id
      AND existing.menu_id = r.menu_id AND existing.page_id = r.page_id AND existing.column_id = n.id
);
DELETE r FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id
JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'statusUpdateTime';
DELETE c FROM sys_column c JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'statusUpdateTime';
COMMIT;

-- 2026-11-09：删除订单行执行当前标准工序字段及对应列授权。
START TRANSACTION;
DELETE r FROM sys_role_column r
JOIN sys_column c ON c.id = r.column_id
JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'currentStage';
DELETE c FROM sys_column c JOIN sys_page p ON p.id = c.page_id
WHERE p.component = 'mps/order-executions/index' AND c.column_code = 'currentStage';
COMMIT;

-- 2026-11-11 资源日历实例页面、按钮与列资源；不默认授予角色。
-- 兼容尚未完成统一主键迁移的数据库，仅识别已知主键名称。
SET @calendar_page_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_page'
      AND column_name IN ('id', 'page_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_pk = (
    SELECT column_name FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'sys_menu'
      AND column_name IN ('id', 'menu_id') AND column_key = 'PRI'
    ORDER BY (column_name = 'id') DESC LIMIT 1
);
SET @calendar_menu_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_menu_pk,
    '` INTO @calendar_menu_id FROM sys_menu WHERE path = ''ibp-basic-data'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_page (parent_id, page_name, order_num, path, component, route_name, visible, status, icon, create_by, create_time)
SELECT 0, '资源日历实例', 24, 'resource-calendar-instances', 'basic-data/resource-calendar-instances/index', 'ResourceCalendarInstances', '0', '0', 'calendar', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_page WHERE component = 'basic-data/resource-calendar-instances/index');
SET @calendar_page_id = NULL;
SET @calendar_lookup_sql = CONCAT('SELECT `', @calendar_page_pk,
    '` INTO @calendar_page_id FROM sys_page WHERE component = ''basic-data/resource-calendar-instances/index'' LIMIT 1');
PREPARE calendar_lookup FROM @calendar_lookup_sql;
EXECUTE calendar_lookup;
DEALLOCATE PREPARE calendar_lookup;

INSERT INTO sys_menu_page (menu_id, page_id)
SELECT @calendar_menu_id, @calendar_page_id
WHERE @calendar_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM sys_menu_page mp WHERE mp.menu_id = @calendar_menu_id AND mp.page_id = @calendar_page_id);

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '查询', 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '查询');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '新增', 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '新增');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '编辑', 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '编辑');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '删除', 4, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '删除');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '导入', 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导入');

INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', '导出', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_btn WHERE page_id = @calendar_page_id AND btn_name = '导出');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'calDate', '日期', 'DATE', NULL, 1, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'calDate');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'effectiveAvailableHours', '有效可用小时数', 'NUMBER', NULL, 2, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'effectiveAvailableHours');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'objectId', '对象标识', 'NUMBER', NULL, 3, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'objectId');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'generatedAt', '日期内可用时间', 'STRING', NULL, 5, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'generatedAt');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'status', '启停状态', 'ENUM', 'CommonStatus', 6, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'status');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'createBy', '创建人', 'STRING', NULL, 7, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'createTime', '创建时间', 'DATETIME', NULL, 8, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'createTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'updateBy', '更新人', 'STRING', NULL, 9, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateBy');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'updateTime', '更新时间', 'DATETIME', NULL, 10, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'updateTime');

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type, data_source, order_num, status, create_by, create_time)
SELECT @calendar_page_id, '资源日历实例', 0, 'remark', '备注', 'STRING', NULL, 11, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_column WHERE page_id = @calendar_page_id AND column_code = 'remark');



UPDATE sys_column SET status='1' WHERE page_id=@calendar_page_id AND column_code='objectId';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @calendar_page_id,'资源日历实例',0,'objectType','对象类型','ENUM','CalendarObjectType',1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@calendar_page_id AND column_code='objectType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @calendar_page_id,'资源日历实例',0,'objectCode','对象编码','STRING',NULL,2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@calendar_page_id AND column_code='objectCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @calendar_page_id,'资源日历实例',0,'objectName','对象名称','STRING',NULL,3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@calendar_page_id AND column_code='objectName');

-- 2026-11-11 资源日历时间戳改为同日可用时间段。
UPDATE sys_column SET column_name='日期内可用时间', data_type='STRING', data_source=NULL
WHERE page_id=(SELECT id FROM sys_page WHERE component='basic-data/resource-calendar-instances/index' LIMIT 1) AND column_code='generatedAt';

-- 2026-11-11 异常日历改为结构化日期规则和异常时间段，保留页面与授权上下文。
SET @exception_page = (SELECT id FROM sys_page WHERE component IN ('basic-data/exception-calendars/index','hk-basic-data/exception-calendars/index') ORDER BY (component='basic-data/exception-calendars/index') DESC LIMIT 1);
UPDATE sys_column SET status='1',update_by='system',update_time=NOW() WHERE page_id=@exception_page AND column_code IN ('resourceId','resourceCode','resourceName','rule','maintenanceHours','sourceType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'ruleCode','规则编码','STRING',NULL,1,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='ruleCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'ruleName','规则名称','STRING',NULL,2,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='ruleName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'objectType','对象类型','ENUM','CalendarObjectType',3,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='objectType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'objectId','对象标识','NUMBER',NULL,4,'1','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='objectId');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'objectCode','对象编码','STRING',NULL,5,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='objectCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'objectName','对象名称','STRING',NULL,6,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='objectName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'recurrenceType','日期模式','ENUM','ExceptionCalendarRecurrenceType',7,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='recurrenceType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'specificDate','指定日期','DATE',NULL,8,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='specificDate');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'weekDay','星期几','NUMBER',NULL,9,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='weekDay');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'monthDay','每月几号','NUMBER',NULL,10,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='monthDay');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'effectiveFrom','生效开始日期','DATE',NULL,11,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='effectiveFrom');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'effectiveTo','生效结束日期','DATE',NULL,12,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='effectiveTo');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @exception_page,'异常日历',0,'timeRanges','异常时间段','STRING',NULL,13,'0','system',NOW() WHERE @exception_page IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@exception_page AND column_code='timeRanges');

-- 2026-11-11：异常日历对象类型统一复用 CalendarObjectType，保留既有页面与授权。
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id
SET c.data_type='ENUM',c.data_source='CalendarObjectType',c.update_by='system',c.update_time=NOW()
WHERE p.component IN ('basic-data/exception-calendars/index','hk-basic-data/exception-calendars/index') AND c.column_code='objectType';

-- 2026-11-11：假日规则改为组织放假时间段，支持指定日期、每周、每月；保留页面及既有授权。
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.status='1',c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code IN ('orgId','holidayRule','isHolidayFlag');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'ruleCode','规则编码','STRING',NULL,1,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='ruleCode');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='规则编码',c.data_type='STRING',c.data_source=NULL,c.order_num=1,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='ruleCode';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'ruleName','规则名称','STRING',NULL,2,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='ruleName');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='规则名称',c.data_type='STRING',c.data_source=NULL,c.order_num=2,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='ruleName';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'orgCode','组织编码','API','/basic-data/organization/codeLabelValueOptions',3,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='orgCode');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='组织编码',c.data_type='API',c.data_source='/basic-data/organization/codeLabelValueOptions',c.order_num=3,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='orgCode';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'orgName','组织名称','STRING',NULL,4,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='orgName');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='组织名称',c.data_type='STRING',c.data_source=NULL,c.order_num=4,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='orgName';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'recurrenceType','日期模式','ENUM','ExceptionCalendarRecurrenceType',5,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='recurrenceType');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='日期模式',c.data_type='ENUM',c.data_source='ExceptionCalendarRecurrenceType',c.order_num=5,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='recurrenceType';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'specificDate','指定日期','DATE',NULL,6,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='specificDate');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='指定日期',c.data_type='DATE',c.data_source=NULL,c.order_num=6,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='specificDate';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'weekDay','星期几','NUMBER',NULL,7,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='weekDay');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='星期几',c.data_type='NUMBER',c.data_source=NULL,c.order_num=7,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='weekDay';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'monthDay','每月几号','NUMBER',NULL,8,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='monthDay');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='每月几号',c.data_type='NUMBER',c.data_source=NULL,c.order_num=8,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='monthDay';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'effectiveFrom','生效开始日期','DATE',NULL,9,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='effectiveFrom');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='生效开始日期',c.data_type='DATE',c.data_source=NULL,c.order_num=9,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='effectiveFrom';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'effectiveTo','生效结束日期','DATE',NULL,10,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='effectiveTo');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='生效结束日期',c.data_type='DATE',c.data_source=NULL,c.order_num=10,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='effectiveTo';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'timeRanges','放假时间段','STRING',NULL,11,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='timeRanges');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='放假时间段',c.data_type='STRING',c.data_source=NULL,c.order_num=11,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='timeRanges';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'status','启停状态','ENUM','CommonStatus',12,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='status');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='启停状态',c.data_type='ENUM',c.data_source='CommonStatus',c.order_num=12,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='status';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'createBy','创建人','STRING',NULL,13,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='createBy');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='创建人',c.data_type='STRING',c.data_source=NULL,c.order_num=13,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='createBy';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'createTime','创建时间','DATETIME',NULL,14,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='createTime');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='创建时间',c.data_type='DATETIME',c.data_source=NULL,c.order_num=14,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='createTime';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'updateBy','更新人','STRING',NULL,15,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='updateBy');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='更新人',c.data_type='STRING',c.data_source=NULL,c.order_num=15,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='updateBy';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'updateTime','更新时间','DATETIME',NULL,16,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='updateTime');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='更新时间',c.data_type='DATETIME',c.data_source=NULL,c.order_num=16,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='updateTime';
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,'假日规则',0,'remark','备注','STRING',NULL,17,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='remark');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='备注',c.data_type='STRING',c.data_source=NULL,c.order_num=17,c.update_by='system',c.update_time=NOW() WHERE p.component IN ('basic-data/holiday-rules/index','hk-basic-data/holiday-rules/index') AND c.column_code='remark';

-- 2026-11-13：供应商页面、菜单绑定、按钮与列资源；不默认授予角色。
START TRANSACTION;
SET @supplier_parent_id=(SELECT id FROM sys_menu WHERE path='ibp-basic-data' LIMIT 1);
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time) SELECT '工艺与供应',@supplier_parent_id,'基础数据管理',11,'ibp-process-supply','0','0','layers','system',NOW() WHERE @supplier_parent_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='ibp-process-supply');
SET @supplier_menu_id=(SELECT id FROM sys_menu WHERE path='ibp-process-supply' LIMIT 1);
INSERT INTO sys_system_menu(system_id,menu_id) SELECT sm.system_id,@supplier_menu_id FROM sys_system_menu sm WHERE sm.menu_id=@supplier_parent_id AND @supplier_menu_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=sm.system_id AND x.menu_id=@supplier_menu_id);
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,visible,status,icon,create_by,create_time) SELECT 0,'供应商',35,'suppliers','basic-data/suppliers/index','Suppliers','0','0','truck','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/suppliers/index');
SET @supplier_page_id=(SELECT id FROM sys_page WHERE component='basic-data/suppliers/index' LIMIT 1);
INSERT INTO sys_menu_page(menu_id,page_id) SELECT @supplier_menu_id,@supplier_page_id WHERE @supplier_menu_id IS NOT NULL AND @supplier_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@supplier_menu_id AND page_id=@supplier_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','查询',1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='查询');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','新增',2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='新增');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','编辑',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='编辑');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','删除',4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='删除');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','导入',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='导入');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商','导出',6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@supplier_page_id AND btn_name='导出');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'supplierCode','供应商编码','STRING',NULL,1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='supplierCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'supplierName','供应商名称','STRING',NULL,2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='supplierName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'supplierType','供应商类别','ENUM','SupplierType',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='supplierType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'supplierGrade','供应商等级','STRING',NULL,4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='supplierGrade');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'orgCode','所属组织编码','API','/basic-data/organization/codeLabelValueOptions',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='orgCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'orgName','所属组织名称','STRING',NULL,6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='orgName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'status','数据状态','ENUM','CommonStatus',7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='status');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'createBy','创建人','STRING',NULL,8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='createBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'createTime','创建时间','DATETIME',NULL,9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='createTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'updateBy','更新人','STRING',NULL,10,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='updateBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'updateTime','更新时间','DATETIME',NULL,11,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='updateTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @supplier_page_id,'供应商',0,'remark','备注','STRING',NULL,12,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@supplier_page_id AND column_code='remark');
COMMIT;

-- 2026-11-16：计划周期工作台，复用既有页面身份及菜单关系，不默认授予角色。
START TRANSACTION;
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,icon,create_by,create_time)
SELECT 0,'计划周期管理',1,'ibp/planning-cycle','basic-data/ibp/planning-cycle/index','ibp-planning-cycle',1,0,'0','0','calendar-range','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/ibp/planning-cycle/index' OR path='ibp/planning-cycle');
SET @plan_period_page_id=(SELECT id FROM sys_page WHERE component='basic-data/ibp/planning-cycle/index' OR path='ibp/planning-cycle' ORDER BY id LIMIT 1);
UPDATE sys_page SET page_name='计划周期管理',component='basic-data/ibp/planning-cycle/index',path='ibp/planning-cycle',route_name='ibp-planning-cycle',status='0',update_by='system',update_time=NOW()
WHERE id=@plan_period_page_id;
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @plan_period_page_id,'计划周期管理','保存调整',1,'0','system',NOW()
WHERE @plan_period_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@plan_period_page_id AND btn_name='保存调整');
UPDATE sys_btn SET status=IF(btn_name='保存调整','0','1'),update_by='system',update_time=NOW() WHERE page_id=@plan_period_page_id;
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @plan_period_page_id,'计划周期管理',0,c.code,c.label,c.kind,c.source,c.seq,'0','system',NOW()
FROM (
 SELECT 'startDate' code,'周期开始日期' label,'DATE' kind,NULL source,1 seq
 UNION ALL SELECT 'frozenDuration','冻结期时长','NUMBER',NULL,2
 UNION ALL SELECT 'frozenUnit','冻结期单位','ENUM','PlanPeriodUnit',3
 UNION ALL SELECT 'outlookDuration','展望期时长','NUMBER',NULL,4
 UNION ALL SELECT 'outlookUnit','展望期单位','ENUM','PlanPeriodUnit',5
 UNION ALL SELECT 'frozenStartDate','冻结区开始日期','DATE',NULL,6
 UNION ALL SELECT 'frozenEndDate','冻结区结束日期','DATE',NULL,7
 UNION ALL SELECT 'outlookStartDate','展望区开始日期','DATE',NULL,8
 UNION ALL SELECT 'endDate','周期结束日期','DATE',NULL,9
 UNION ALL SELECT 'frozenDays','冻结区自然日数','NUMBER',NULL,10
 UNION ALL SELECT 'outlookDays','展望区自然日数','NUMBER',NULL,11
 UNION ALL SELECT 'totalDays','周期总自然日数','NUMBER',NULL,12
 UNION ALL SELECT 'updateBy','最近修改人','STRING',NULL,13
) c
WHERE @plan_period_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@plan_period_page_id AND column_code=c.code);
UPDATE sys_column SET status='1',update_by='system',update_time=NOW()
WHERE page_id=@plan_period_page_id AND column_code NOT IN ('startDate','frozenDuration','frozenUnit','outlookDuration','outlookUnit','frozenStartDate','frozenEndDate','outlookStartDate','endDate','frozenDays','outlookDays','totalDays','updateBy');
COMMIT;

-- 2026-11-16：移除 equipment 设备管理页面及其授权、收藏和菜单关系，保留设备业务表及数据。
-- 只匹配设备基础资料页面，不影响资源类型枚举及 MPS 设备日历、报表等独立页面。
DROP TEMPORARY TABLE IF EXISTS retired_equipment_page_ids;
CREATE TEMPORARY TABLE retired_equipment_page_ids AS
SELECT id FROM sys_page
WHERE TRIM(BOTH '/' FROM path) IN ('equipments', 'equipment-information', 'ibp/equipment-information')
   OR component IN ('basic-data/equipments/index', 'hk-basic-data/equipments/index',
                    'mps/ibp/equipment-information/index', 'hk-mps/ibp/equipment-information/index')
   OR route_name IN ('equipments', 'equipment-information', 'ibp-equipment-information');
START TRANSACTION;
DELETE r FROM sys_data_scope_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_equipment_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_btn r
LEFT JOIN sys_btn b ON b.id = r.btn_id
JOIN retired_equipment_page_ids p ON p.id = r.page_id OR p.id = b.page_id;
DELETE r FROM sys_role_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_equipment_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_page r JOIN retired_equipment_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_user_favorite_page r JOIN retired_equipment_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_menu_page r JOIN retired_equipment_page_ids p ON p.id = r.page_id;
DELETE c FROM sys_column c JOIN retired_equipment_page_ids p ON p.id = c.page_id;
DELETE b FROM sys_btn b JOIN retired_equipment_page_ids p ON p.id = b.page_id;
DELETE page FROM sys_page page JOIN retired_equipment_page_ids p ON p.id = page.id;
COMMIT;
DROP TEMPORARY TABLE retired_equipment_page_ids;

-- 2026-11-16：productFamily／productGroupSpecification 改为 itemFamily／itemGroupSpecification。
-- 原位更新页面及列编码、数据源、权限条件和名称快照，保留页面主键和授权、菜单、收藏关系；重复执行更新零行。
START TRANSACTION;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'ProductGroupSpecification','ItemGroupSpecification'), `parent_page_name`=REPLACE(`parent_page_name`,'ProductGroupSpecification','ItemGroupSpecification'), `path`=REPLACE(`path`,'ProductGroupSpecification','ItemGroupSpecification'), `component`=REPLACE(`component`,'ProductGroupSpecification','ItemGroupSpecification'), `route_name`=REPLACE(`route_name`,'ProductGroupSpecification','ItemGroupSpecification'), `perms`=REPLACE(`perms`,'ProductGroupSpecification','ItemGroupSpecification'), `remark`=REPLACE(`remark`,'ProductGroupSpecification','ItemGroupSpecification')
WHERE LOCATE('ProductGroupSpecification',`page_name`)>0 OR LOCATE('ProductGroupSpecification',`parent_page_name`)>0 OR LOCATE('ProductGroupSpecification',`path`)>0 OR LOCATE('ProductGroupSpecification',`component`)>0 OR LOCATE('ProductGroupSpecification',`route_name`)>0 OR LOCATE('ProductGroupSpecification',`perms`)>0 OR LOCATE('ProductGroupSpecification',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'productGroupSpecification','itemGroupSpecification'), `parent_page_name`=REPLACE(`parent_page_name`,'productGroupSpecification','itemGroupSpecification'), `path`=REPLACE(`path`,'productGroupSpecification','itemGroupSpecification'), `component`=REPLACE(`component`,'productGroupSpecification','itemGroupSpecification'), `route_name`=REPLACE(`route_name`,'productGroupSpecification','itemGroupSpecification'), `perms`=REPLACE(`perms`,'productGroupSpecification','itemGroupSpecification'), `remark`=REPLACE(`remark`,'productGroupSpecification','itemGroupSpecification')
WHERE LOCATE('productGroupSpecification',`page_name`)>0 OR LOCATE('productGroupSpecification',`parent_page_name`)>0 OR LOCATE('productGroupSpecification',`path`)>0 OR LOCATE('productGroupSpecification',`component`)>0 OR LOCATE('productGroupSpecification',`route_name`)>0 OR LOCATE('productGroupSpecification',`perms`)>0 OR LOCATE('productGroupSpecification',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product_group_specification','item_group_specification'), `parent_page_name`=REPLACE(`parent_page_name`,'product_group_specification','item_group_specification'), `path`=REPLACE(`path`,'product_group_specification','item_group_specification'), `component`=REPLACE(`component`,'product_group_specification','item_group_specification'), `route_name`=REPLACE(`route_name`,'product_group_specification','item_group_specification'), `perms`=REPLACE(`perms`,'product_group_specification','item_group_specification'), `remark`=REPLACE(`remark`,'product_group_specification','item_group_specification')
WHERE LOCATE('product_group_specification',`page_name`)>0 OR LOCATE('product_group_specification',`parent_page_name`)>0 OR LOCATE('product_group_specification',`path`)>0 OR LOCATE('product_group_specification',`component`)>0 OR LOCATE('product_group_specification',`route_name`)>0 OR LOCATE('product_group_specification',`perms`)>0 OR LOCATE('product_group_specification',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product-group-specification','item-group-specification'), `parent_page_name`=REPLACE(`parent_page_name`,'product-group-specification','item-group-specification'), `path`=REPLACE(`path`,'product-group-specification','item-group-specification'), `component`=REPLACE(`component`,'product-group-specification','item-group-specification'), `route_name`=REPLACE(`route_name`,'product-group-specification','item-group-specification'), `perms`=REPLACE(`perms`,'product-group-specification','item-group-specification'), `remark`=REPLACE(`remark`,'product-group-specification','item-group-specification')
WHERE LOCATE('product-group-specification',`page_name`)>0 OR LOCATE('product-group-specification',`parent_page_name`)>0 OR LOCATE('product-group-specification',`path`)>0 OR LOCATE('product-group-specification',`component`)>0 OR LOCATE('product-group-specification',`route_name`)>0 OR LOCATE('product-group-specification',`perms`)>0 OR LOCATE('product-group-specification',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'ProductFamilies','ItemFamilies'), `parent_page_name`=REPLACE(`parent_page_name`,'ProductFamilies','ItemFamilies'), `path`=REPLACE(`path`,'ProductFamilies','ItemFamilies'), `component`=REPLACE(`component`,'ProductFamilies','ItemFamilies'), `route_name`=REPLACE(`route_name`,'ProductFamilies','ItemFamilies'), `perms`=REPLACE(`perms`,'ProductFamilies','ItemFamilies'), `remark`=REPLACE(`remark`,'ProductFamilies','ItemFamilies')
WHERE LOCATE('ProductFamilies',`page_name`)>0 OR LOCATE('ProductFamilies',`parent_page_name`)>0 OR LOCATE('ProductFamilies',`path`)>0 OR LOCATE('ProductFamilies',`component`)>0 OR LOCATE('ProductFamilies',`route_name`)>0 OR LOCATE('ProductFamilies',`perms`)>0 OR LOCATE('ProductFamilies',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'productFamilies','itemFamilies'), `parent_page_name`=REPLACE(`parent_page_name`,'productFamilies','itemFamilies'), `path`=REPLACE(`path`,'productFamilies','itemFamilies'), `component`=REPLACE(`component`,'productFamilies','itemFamilies'), `route_name`=REPLACE(`route_name`,'productFamilies','itemFamilies'), `perms`=REPLACE(`perms`,'productFamilies','itemFamilies'), `remark`=REPLACE(`remark`,'productFamilies','itemFamilies')
WHERE LOCATE('productFamilies',`page_name`)>0 OR LOCATE('productFamilies',`parent_page_name`)>0 OR LOCATE('productFamilies',`path`)>0 OR LOCATE('productFamilies',`component`)>0 OR LOCATE('productFamilies',`route_name`)>0 OR LOCATE('productFamilies',`perms`)>0 OR LOCATE('productFamilies',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product-families','item-families'), `parent_page_name`=REPLACE(`parent_page_name`,'product-families','item-families'), `path`=REPLACE(`path`,'product-families','item-families'), `component`=REPLACE(`component`,'product-families','item-families'), `route_name`=REPLACE(`route_name`,'product-families','item-families'), `perms`=REPLACE(`perms`,'product-families','item-families'), `remark`=REPLACE(`remark`,'product-families','item-families')
WHERE LOCATE('product-families',`page_name`)>0 OR LOCATE('product-families',`parent_page_name`)>0 OR LOCATE('product-families',`path`)>0 OR LOCATE('product-families',`component`)>0 OR LOCATE('product-families',`route_name`)>0 OR LOCATE('product-families',`perms`)>0 OR LOCATE('product-families',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'ProductFamily','ItemFamily'), `parent_page_name`=REPLACE(`parent_page_name`,'ProductFamily','ItemFamily'), `path`=REPLACE(`path`,'ProductFamily','ItemFamily'), `component`=REPLACE(`component`,'ProductFamily','ItemFamily'), `route_name`=REPLACE(`route_name`,'ProductFamily','ItemFamily'), `perms`=REPLACE(`perms`,'ProductFamily','ItemFamily'), `remark`=REPLACE(`remark`,'ProductFamily','ItemFamily')
WHERE LOCATE('ProductFamily',`page_name`)>0 OR LOCATE('ProductFamily',`parent_page_name`)>0 OR LOCATE('ProductFamily',`path`)>0 OR LOCATE('ProductFamily',`component`)>0 OR LOCATE('ProductFamily',`route_name`)>0 OR LOCATE('ProductFamily',`perms`)>0 OR LOCATE('ProductFamily',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'productFamily','itemFamily'), `parent_page_name`=REPLACE(`parent_page_name`,'productFamily','itemFamily'), `path`=REPLACE(`path`,'productFamily','itemFamily'), `component`=REPLACE(`component`,'productFamily','itemFamily'), `route_name`=REPLACE(`route_name`,'productFamily','itemFamily'), `perms`=REPLACE(`perms`,'productFamily','itemFamily'), `remark`=REPLACE(`remark`,'productFamily','itemFamily')
WHERE LOCATE('productFamily',`page_name`)>0 OR LOCATE('productFamily',`parent_page_name`)>0 OR LOCATE('productFamily',`path`)>0 OR LOCATE('productFamily',`component`)>0 OR LOCATE('productFamily',`route_name`)>0 OR LOCATE('productFamily',`perms`)>0 OR LOCATE('productFamily',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product_family','item_family'), `parent_page_name`=REPLACE(`parent_page_name`,'product_family','item_family'), `path`=REPLACE(`path`,'product_family','item_family'), `component`=REPLACE(`component`,'product_family','item_family'), `route_name`=REPLACE(`route_name`,'product_family','item_family'), `perms`=REPLACE(`perms`,'product_family','item_family'), `remark`=REPLACE(`remark`,'product_family','item_family')
WHERE LOCATE('product_family',`page_name`)>0 OR LOCATE('product_family',`parent_page_name`)>0 OR LOCATE('product_family',`path`)>0 OR LOCATE('product_family',`component`)>0 OR LOCATE('product_family',`route_name`)>0 OR LOCATE('product_family',`perms`)>0 OR LOCATE('product_family',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product-family','item-family'), `parent_page_name`=REPLACE(`parent_page_name`,'product-family','item-family'), `path`=REPLACE(`path`,'product-family','item-family'), `component`=REPLACE(`component`,'product-family','item-family'), `route_name`=REPLACE(`route_name`,'product-family','item-family'), `perms`=REPLACE(`perms`,'product-family','item-family'), `remark`=REPLACE(`remark`,'product-family','item-family')
WHERE LOCATE('product-family',`page_name`)>0 OR LOCATE('product-family',`parent_page_name`)>0 OR LOCATE('product-family',`path`)>0 OR LOCATE('product-family',`component`)>0 OR LOCATE('product-family',`route_name`)>0 OR LOCATE('product-family',`perms`)>0 OR LOCATE('product-family',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'ProductGroup','ItemGroup'), `parent_page_name`=REPLACE(`parent_page_name`,'ProductGroup','ItemGroup'), `path`=REPLACE(`path`,'ProductGroup','ItemGroup'), `component`=REPLACE(`component`,'ProductGroup','ItemGroup'), `route_name`=REPLACE(`route_name`,'ProductGroup','ItemGroup'), `perms`=REPLACE(`perms`,'ProductGroup','ItemGroup'), `remark`=REPLACE(`remark`,'ProductGroup','ItemGroup')
WHERE LOCATE('ProductGroup',`page_name`)>0 OR LOCATE('ProductGroup',`parent_page_name`)>0 OR LOCATE('ProductGroup',`path`)>0 OR LOCATE('ProductGroup',`component`)>0 OR LOCATE('ProductGroup',`route_name`)>0 OR LOCATE('ProductGroup',`perms`)>0 OR LOCATE('ProductGroup',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'productGroup','itemGroup'), `parent_page_name`=REPLACE(`parent_page_name`,'productGroup','itemGroup'), `path`=REPLACE(`path`,'productGroup','itemGroup'), `component`=REPLACE(`component`,'productGroup','itemGroup'), `route_name`=REPLACE(`route_name`,'productGroup','itemGroup'), `perms`=REPLACE(`perms`,'productGroup','itemGroup'), `remark`=REPLACE(`remark`,'productGroup','itemGroup')
WHERE LOCATE('productGroup',`page_name`)>0 OR LOCATE('productGroup',`parent_page_name`)>0 OR LOCATE('productGroup',`path`)>0 OR LOCATE('productGroup',`component`)>0 OR LOCATE('productGroup',`route_name`)>0 OR LOCATE('productGroup',`perms`)>0 OR LOCATE('productGroup',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product_group','item_group'), `parent_page_name`=REPLACE(`parent_page_name`,'product_group','item_group'), `path`=REPLACE(`path`,'product_group','item_group'), `component`=REPLACE(`component`,'product_group','item_group'), `route_name`=REPLACE(`route_name`,'product_group','item_group'), `perms`=REPLACE(`perms`,'product_group','item_group'), `remark`=REPLACE(`remark`,'product_group','item_group')
WHERE LOCATE('product_group',`page_name`)>0 OR LOCATE('product_group',`parent_page_name`)>0 OR LOCATE('product_group',`path`)>0 OR LOCATE('product_group',`component`)>0 OR LOCATE('product_group',`route_name`)>0 OR LOCATE('product_group',`perms`)>0 OR LOCATE('product_group',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'product-group','item-group'), `parent_page_name`=REPLACE(`parent_page_name`,'product-group','item-group'), `path`=REPLACE(`path`,'product-group','item-group'), `component`=REPLACE(`component`,'product-group','item-group'), `route_name`=REPLACE(`route_name`,'product-group','item-group'), `perms`=REPLACE(`perms`,'product-group','item-group'), `remark`=REPLACE(`remark`,'product-group','item-group')
WHERE LOCATE('product-group',`page_name`)>0 OR LOCATE('product-group',`parent_page_name`)>0 OR LOCATE('product-group',`path`)>0 OR LOCATE('product-group',`component`)>0 OR LOCATE('product-group',`route_name`)>0 OR LOCATE('product-group',`perms`)>0 OR LOCATE('product-group',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'产品组','物料组'), `parent_page_name`=REPLACE(`parent_page_name`,'产品组','物料组'), `path`=REPLACE(`path`,'产品组','物料组'), `component`=REPLACE(`component`,'产品组','物料组'), `route_name`=REPLACE(`route_name`,'产品组','物料组'), `perms`=REPLACE(`perms`,'产品组','物料组'), `remark`=REPLACE(`remark`,'产品组','物料组')
WHERE LOCATE('产品组',`page_name`)>0 OR LOCATE('产品组',`parent_page_name`)>0 OR LOCATE('产品组',`path`)>0 OR LOCATE('产品组',`component`)>0 OR LOCATE('产品组',`route_name`)>0 OR LOCATE('产品组',`perms`)>0 OR LOCATE('产品组',`remark`)>0;
UPDATE `sys_page` SET `page_name`=REPLACE(`page_name`,'hk-basic-data/item-','basic-data/item-'), `parent_page_name`=REPLACE(`parent_page_name`,'hk-basic-data/item-','basic-data/item-'), `path`=REPLACE(`path`,'hk-basic-data/item-','basic-data/item-'), `component`=REPLACE(`component`,'hk-basic-data/item-','basic-data/item-'), `route_name`=REPLACE(`route_name`,'hk-basic-data/item-','basic-data/item-'), `perms`=REPLACE(`perms`,'hk-basic-data/item-','basic-data/item-'), `remark`=REPLACE(`remark`,'hk-basic-data/item-','basic-data/item-')
WHERE LOCATE('hk-basic-data/item-',`page_name`)>0 OR LOCATE('hk-basic-data/item-',`parent_page_name`)>0 OR LOCATE('hk-basic-data/item-',`path`)>0 OR LOCATE('hk-basic-data/item-',`component`)>0 OR LOCATE('hk-basic-data/item-',`route_name`)>0 OR LOCATE('hk-basic-data/item-',`perms`)>0 OR LOCATE('hk-basic-data/item-',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'ProductGroupSpecification','ItemGroupSpecification'), `column_code`=REPLACE(`column_code`,'ProductGroupSpecification','ItemGroupSpecification'), `column_name`=REPLACE(`column_name`,'ProductGroupSpecification','ItemGroupSpecification'), `parent_column_code`=REPLACE(`parent_column_code`,'ProductGroupSpecification','ItemGroupSpecification'), `parent_column_name`=REPLACE(`parent_column_name`,'ProductGroupSpecification','ItemGroupSpecification'), `data_source`=REPLACE(`data_source`,'ProductGroupSpecification','ItemGroupSpecification'), `data_source_params`=REPLACE(`data_source_params`,'ProductGroupSpecification','ItemGroupSpecification'), `remark`=REPLACE(`remark`,'ProductGroupSpecification','ItemGroupSpecification')
WHERE LOCATE('ProductGroupSpecification',`page_name`)>0 OR LOCATE('ProductGroupSpecification',`column_code`)>0 OR LOCATE('ProductGroupSpecification',`column_name`)>0 OR LOCATE('ProductGroupSpecification',`parent_column_code`)>0 OR LOCATE('ProductGroupSpecification',`parent_column_name`)>0 OR LOCATE('ProductGroupSpecification',`data_source`)>0 OR LOCATE('ProductGroupSpecification',`data_source_params`)>0 OR LOCATE('ProductGroupSpecification',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'productGroupSpecification','itemGroupSpecification'), `column_code`=REPLACE(`column_code`,'productGroupSpecification','itemGroupSpecification'), `column_name`=REPLACE(`column_name`,'productGroupSpecification','itemGroupSpecification'), `parent_column_code`=REPLACE(`parent_column_code`,'productGroupSpecification','itemGroupSpecification'), `parent_column_name`=REPLACE(`parent_column_name`,'productGroupSpecification','itemGroupSpecification'), `data_source`=REPLACE(`data_source`,'productGroupSpecification','itemGroupSpecification'), `data_source_params`=REPLACE(`data_source_params`,'productGroupSpecification','itemGroupSpecification'), `remark`=REPLACE(`remark`,'productGroupSpecification','itemGroupSpecification')
WHERE LOCATE('productGroupSpecification',`page_name`)>0 OR LOCATE('productGroupSpecification',`column_code`)>0 OR LOCATE('productGroupSpecification',`column_name`)>0 OR LOCATE('productGroupSpecification',`parent_column_code`)>0 OR LOCATE('productGroupSpecification',`parent_column_name`)>0 OR LOCATE('productGroupSpecification',`data_source`)>0 OR LOCATE('productGroupSpecification',`data_source_params`)>0 OR LOCATE('productGroupSpecification',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product_group_specification','item_group_specification'), `column_code`=REPLACE(`column_code`,'product_group_specification','item_group_specification'), `column_name`=REPLACE(`column_name`,'product_group_specification','item_group_specification'), `parent_column_code`=REPLACE(`parent_column_code`,'product_group_specification','item_group_specification'), `parent_column_name`=REPLACE(`parent_column_name`,'product_group_specification','item_group_specification'), `data_source`=REPLACE(`data_source`,'product_group_specification','item_group_specification'), `data_source_params`=REPLACE(`data_source_params`,'product_group_specification','item_group_specification'), `remark`=REPLACE(`remark`,'product_group_specification','item_group_specification')
WHERE LOCATE('product_group_specification',`page_name`)>0 OR LOCATE('product_group_specification',`column_code`)>0 OR LOCATE('product_group_specification',`column_name`)>0 OR LOCATE('product_group_specification',`parent_column_code`)>0 OR LOCATE('product_group_specification',`parent_column_name`)>0 OR LOCATE('product_group_specification',`data_source`)>0 OR LOCATE('product_group_specification',`data_source_params`)>0 OR LOCATE('product_group_specification',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product-group-specification','item-group-specification'), `column_code`=REPLACE(`column_code`,'product-group-specification','item-group-specification'), `column_name`=REPLACE(`column_name`,'product-group-specification','item-group-specification'), `parent_column_code`=REPLACE(`parent_column_code`,'product-group-specification','item-group-specification'), `parent_column_name`=REPLACE(`parent_column_name`,'product-group-specification','item-group-specification'), `data_source`=REPLACE(`data_source`,'product-group-specification','item-group-specification'), `data_source_params`=REPLACE(`data_source_params`,'product-group-specification','item-group-specification'), `remark`=REPLACE(`remark`,'product-group-specification','item-group-specification')
WHERE LOCATE('product-group-specification',`page_name`)>0 OR LOCATE('product-group-specification',`column_code`)>0 OR LOCATE('product-group-specification',`column_name`)>0 OR LOCATE('product-group-specification',`parent_column_code`)>0 OR LOCATE('product-group-specification',`parent_column_name`)>0 OR LOCATE('product-group-specification',`data_source`)>0 OR LOCATE('product-group-specification',`data_source_params`)>0 OR LOCATE('product-group-specification',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'ProductFamilies','ItemFamilies'), `column_code`=REPLACE(`column_code`,'ProductFamilies','ItemFamilies'), `column_name`=REPLACE(`column_name`,'ProductFamilies','ItemFamilies'), `parent_column_code`=REPLACE(`parent_column_code`,'ProductFamilies','ItemFamilies'), `parent_column_name`=REPLACE(`parent_column_name`,'ProductFamilies','ItemFamilies'), `data_source`=REPLACE(`data_source`,'ProductFamilies','ItemFamilies'), `data_source_params`=REPLACE(`data_source_params`,'ProductFamilies','ItemFamilies'), `remark`=REPLACE(`remark`,'ProductFamilies','ItemFamilies')
WHERE LOCATE('ProductFamilies',`page_name`)>0 OR LOCATE('ProductFamilies',`column_code`)>0 OR LOCATE('ProductFamilies',`column_name`)>0 OR LOCATE('ProductFamilies',`parent_column_code`)>0 OR LOCATE('ProductFamilies',`parent_column_name`)>0 OR LOCATE('ProductFamilies',`data_source`)>0 OR LOCATE('ProductFamilies',`data_source_params`)>0 OR LOCATE('ProductFamilies',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'productFamilies','itemFamilies'), `column_code`=REPLACE(`column_code`,'productFamilies','itemFamilies'), `column_name`=REPLACE(`column_name`,'productFamilies','itemFamilies'), `parent_column_code`=REPLACE(`parent_column_code`,'productFamilies','itemFamilies'), `parent_column_name`=REPLACE(`parent_column_name`,'productFamilies','itemFamilies'), `data_source`=REPLACE(`data_source`,'productFamilies','itemFamilies'), `data_source_params`=REPLACE(`data_source_params`,'productFamilies','itemFamilies'), `remark`=REPLACE(`remark`,'productFamilies','itemFamilies')
WHERE LOCATE('productFamilies',`page_name`)>0 OR LOCATE('productFamilies',`column_code`)>0 OR LOCATE('productFamilies',`column_name`)>0 OR LOCATE('productFamilies',`parent_column_code`)>0 OR LOCATE('productFamilies',`parent_column_name`)>0 OR LOCATE('productFamilies',`data_source`)>0 OR LOCATE('productFamilies',`data_source_params`)>0 OR LOCATE('productFamilies',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product-families','item-families'), `column_code`=REPLACE(`column_code`,'product-families','item-families'), `column_name`=REPLACE(`column_name`,'product-families','item-families'), `parent_column_code`=REPLACE(`parent_column_code`,'product-families','item-families'), `parent_column_name`=REPLACE(`parent_column_name`,'product-families','item-families'), `data_source`=REPLACE(`data_source`,'product-families','item-families'), `data_source_params`=REPLACE(`data_source_params`,'product-families','item-families'), `remark`=REPLACE(`remark`,'product-families','item-families')
WHERE LOCATE('product-families',`page_name`)>0 OR LOCATE('product-families',`column_code`)>0 OR LOCATE('product-families',`column_name`)>0 OR LOCATE('product-families',`parent_column_code`)>0 OR LOCATE('product-families',`parent_column_name`)>0 OR LOCATE('product-families',`data_source`)>0 OR LOCATE('product-families',`data_source_params`)>0 OR LOCATE('product-families',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'ProductFamily','ItemFamily'), `column_code`=REPLACE(`column_code`,'ProductFamily','ItemFamily'), `column_name`=REPLACE(`column_name`,'ProductFamily','ItemFamily'), `parent_column_code`=REPLACE(`parent_column_code`,'ProductFamily','ItemFamily'), `parent_column_name`=REPLACE(`parent_column_name`,'ProductFamily','ItemFamily'), `data_source`=REPLACE(`data_source`,'ProductFamily','ItemFamily'), `data_source_params`=REPLACE(`data_source_params`,'ProductFamily','ItemFamily'), `remark`=REPLACE(`remark`,'ProductFamily','ItemFamily')
WHERE LOCATE('ProductFamily',`page_name`)>0 OR LOCATE('ProductFamily',`column_code`)>0 OR LOCATE('ProductFamily',`column_name`)>0 OR LOCATE('ProductFamily',`parent_column_code`)>0 OR LOCATE('ProductFamily',`parent_column_name`)>0 OR LOCATE('ProductFamily',`data_source`)>0 OR LOCATE('ProductFamily',`data_source_params`)>0 OR LOCATE('ProductFamily',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'productFamily','itemFamily'), `column_code`=REPLACE(`column_code`,'productFamily','itemFamily'), `column_name`=REPLACE(`column_name`,'productFamily','itemFamily'), `parent_column_code`=REPLACE(`parent_column_code`,'productFamily','itemFamily'), `parent_column_name`=REPLACE(`parent_column_name`,'productFamily','itemFamily'), `data_source`=REPLACE(`data_source`,'productFamily','itemFamily'), `data_source_params`=REPLACE(`data_source_params`,'productFamily','itemFamily'), `remark`=REPLACE(`remark`,'productFamily','itemFamily')
WHERE LOCATE('productFamily',`page_name`)>0 OR LOCATE('productFamily',`column_code`)>0 OR LOCATE('productFamily',`column_name`)>0 OR LOCATE('productFamily',`parent_column_code`)>0 OR LOCATE('productFamily',`parent_column_name`)>0 OR LOCATE('productFamily',`data_source`)>0 OR LOCATE('productFamily',`data_source_params`)>0 OR LOCATE('productFamily',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product_family','item_family'), `column_code`=REPLACE(`column_code`,'product_family','item_family'), `column_name`=REPLACE(`column_name`,'product_family','item_family'), `parent_column_code`=REPLACE(`parent_column_code`,'product_family','item_family'), `parent_column_name`=REPLACE(`parent_column_name`,'product_family','item_family'), `data_source`=REPLACE(`data_source`,'product_family','item_family'), `data_source_params`=REPLACE(`data_source_params`,'product_family','item_family'), `remark`=REPLACE(`remark`,'product_family','item_family')
WHERE LOCATE('product_family',`page_name`)>0 OR LOCATE('product_family',`column_code`)>0 OR LOCATE('product_family',`column_name`)>0 OR LOCATE('product_family',`parent_column_code`)>0 OR LOCATE('product_family',`parent_column_name`)>0 OR LOCATE('product_family',`data_source`)>0 OR LOCATE('product_family',`data_source_params`)>0 OR LOCATE('product_family',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product-family','item-family'), `column_code`=REPLACE(`column_code`,'product-family','item-family'), `column_name`=REPLACE(`column_name`,'product-family','item-family'), `parent_column_code`=REPLACE(`parent_column_code`,'product-family','item-family'), `parent_column_name`=REPLACE(`parent_column_name`,'product-family','item-family'), `data_source`=REPLACE(`data_source`,'product-family','item-family'), `data_source_params`=REPLACE(`data_source_params`,'product-family','item-family'), `remark`=REPLACE(`remark`,'product-family','item-family')
WHERE LOCATE('product-family',`page_name`)>0 OR LOCATE('product-family',`column_code`)>0 OR LOCATE('product-family',`column_name`)>0 OR LOCATE('product-family',`parent_column_code`)>0 OR LOCATE('product-family',`parent_column_name`)>0 OR LOCATE('product-family',`data_source`)>0 OR LOCATE('product-family',`data_source_params`)>0 OR LOCATE('product-family',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'ProductGroup','ItemGroup'), `column_code`=REPLACE(`column_code`,'ProductGroup','ItemGroup'), `column_name`=REPLACE(`column_name`,'ProductGroup','ItemGroup'), `parent_column_code`=REPLACE(`parent_column_code`,'ProductGroup','ItemGroup'), `parent_column_name`=REPLACE(`parent_column_name`,'ProductGroup','ItemGroup'), `data_source`=REPLACE(`data_source`,'ProductGroup','ItemGroup'), `data_source_params`=REPLACE(`data_source_params`,'ProductGroup','ItemGroup'), `remark`=REPLACE(`remark`,'ProductGroup','ItemGroup')
WHERE LOCATE('ProductGroup',`page_name`)>0 OR LOCATE('ProductGroup',`column_code`)>0 OR LOCATE('ProductGroup',`column_name`)>0 OR LOCATE('ProductGroup',`parent_column_code`)>0 OR LOCATE('ProductGroup',`parent_column_name`)>0 OR LOCATE('ProductGroup',`data_source`)>0 OR LOCATE('ProductGroup',`data_source_params`)>0 OR LOCATE('ProductGroup',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'productGroup','itemGroup'), `column_code`=REPLACE(`column_code`,'productGroup','itemGroup'), `column_name`=REPLACE(`column_name`,'productGroup','itemGroup'), `parent_column_code`=REPLACE(`parent_column_code`,'productGroup','itemGroup'), `parent_column_name`=REPLACE(`parent_column_name`,'productGroup','itemGroup'), `data_source`=REPLACE(`data_source`,'productGroup','itemGroup'), `data_source_params`=REPLACE(`data_source_params`,'productGroup','itemGroup'), `remark`=REPLACE(`remark`,'productGroup','itemGroup')
WHERE LOCATE('productGroup',`page_name`)>0 OR LOCATE('productGroup',`column_code`)>0 OR LOCATE('productGroup',`column_name`)>0 OR LOCATE('productGroup',`parent_column_code`)>0 OR LOCATE('productGroup',`parent_column_name`)>0 OR LOCATE('productGroup',`data_source`)>0 OR LOCATE('productGroup',`data_source_params`)>0 OR LOCATE('productGroup',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product_group','item_group'), `column_code`=REPLACE(`column_code`,'product_group','item_group'), `column_name`=REPLACE(`column_name`,'product_group','item_group'), `parent_column_code`=REPLACE(`parent_column_code`,'product_group','item_group'), `parent_column_name`=REPLACE(`parent_column_name`,'product_group','item_group'), `data_source`=REPLACE(`data_source`,'product_group','item_group'), `data_source_params`=REPLACE(`data_source_params`,'product_group','item_group'), `remark`=REPLACE(`remark`,'product_group','item_group')
WHERE LOCATE('product_group',`page_name`)>0 OR LOCATE('product_group',`column_code`)>0 OR LOCATE('product_group',`column_name`)>0 OR LOCATE('product_group',`parent_column_code`)>0 OR LOCATE('product_group',`parent_column_name`)>0 OR LOCATE('product_group',`data_source`)>0 OR LOCATE('product_group',`data_source_params`)>0 OR LOCATE('product_group',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'product-group','item-group'), `column_code`=REPLACE(`column_code`,'product-group','item-group'), `column_name`=REPLACE(`column_name`,'product-group','item-group'), `parent_column_code`=REPLACE(`parent_column_code`,'product-group','item-group'), `parent_column_name`=REPLACE(`parent_column_name`,'product-group','item-group'), `data_source`=REPLACE(`data_source`,'product-group','item-group'), `data_source_params`=REPLACE(`data_source_params`,'product-group','item-group'), `remark`=REPLACE(`remark`,'product-group','item-group')
WHERE LOCATE('product-group',`page_name`)>0 OR LOCATE('product-group',`column_code`)>0 OR LOCATE('product-group',`column_name`)>0 OR LOCATE('product-group',`parent_column_code`)>0 OR LOCATE('product-group',`parent_column_name`)>0 OR LOCATE('product-group',`data_source`)>0 OR LOCATE('product-group',`data_source_params`)>0 OR LOCATE('product-group',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'产品组','物料组'), `column_code`=REPLACE(`column_code`,'产品组','物料组'), `column_name`=REPLACE(`column_name`,'产品组','物料组'), `parent_column_code`=REPLACE(`parent_column_code`,'产品组','物料组'), `parent_column_name`=REPLACE(`parent_column_name`,'产品组','物料组'), `data_source`=REPLACE(`data_source`,'产品组','物料组'), `data_source_params`=REPLACE(`data_source_params`,'产品组','物料组'), `remark`=REPLACE(`remark`,'产品组','物料组')
WHERE LOCATE('产品组',`page_name`)>0 OR LOCATE('产品组',`column_code`)>0 OR LOCATE('产品组',`column_name`)>0 OR LOCATE('产品组',`parent_column_code`)>0 OR LOCATE('产品组',`parent_column_name`)>0 OR LOCATE('产品组',`data_source`)>0 OR LOCATE('产品组',`data_source_params`)>0 OR LOCATE('产品组',`remark`)>0;
UPDATE `sys_column` SET `page_name`=REPLACE(`page_name`,'hk-basic-data/item-','basic-data/item-'), `column_code`=REPLACE(`column_code`,'hk-basic-data/item-','basic-data/item-'), `column_name`=REPLACE(`column_name`,'hk-basic-data/item-','basic-data/item-'), `parent_column_code`=REPLACE(`parent_column_code`,'hk-basic-data/item-','basic-data/item-'), `parent_column_name`=REPLACE(`parent_column_name`,'hk-basic-data/item-','basic-data/item-'), `data_source`=REPLACE(`data_source`,'hk-basic-data/item-','basic-data/item-'), `data_source_params`=REPLACE(`data_source_params`,'hk-basic-data/item-','basic-data/item-'), `remark`=REPLACE(`remark`,'hk-basic-data/item-','basic-data/item-')
WHERE LOCATE('hk-basic-data/item-',`page_name`)>0 OR LOCATE('hk-basic-data/item-',`column_code`)>0 OR LOCATE('hk-basic-data/item-',`column_name`)>0 OR LOCATE('hk-basic-data/item-',`parent_column_code`)>0 OR LOCATE('hk-basic-data/item-',`parent_column_name`)>0 OR LOCATE('hk-basic-data/item-',`data_source`)>0 OR LOCATE('hk-basic-data/item-',`data_source_params`)>0 OR LOCATE('hk-basic-data/item-',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'ProductGroupSpecification','ItemGroupSpecification'), `btn_name`=REPLACE(`btn_name`,'ProductGroupSpecification','ItemGroupSpecification'), `remark`=REPLACE(`remark`,'ProductGroupSpecification','ItemGroupSpecification')
WHERE LOCATE('ProductGroupSpecification',`page_name`)>0 OR LOCATE('ProductGroupSpecification',`btn_name`)>0 OR LOCATE('ProductGroupSpecification',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'productGroupSpecification','itemGroupSpecification'), `btn_name`=REPLACE(`btn_name`,'productGroupSpecification','itemGroupSpecification'), `remark`=REPLACE(`remark`,'productGroupSpecification','itemGroupSpecification')
WHERE LOCATE('productGroupSpecification',`page_name`)>0 OR LOCATE('productGroupSpecification',`btn_name`)>0 OR LOCATE('productGroupSpecification',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product_group_specification','item_group_specification'), `btn_name`=REPLACE(`btn_name`,'product_group_specification','item_group_specification'), `remark`=REPLACE(`remark`,'product_group_specification','item_group_specification')
WHERE LOCATE('product_group_specification',`page_name`)>0 OR LOCATE('product_group_specification',`btn_name`)>0 OR LOCATE('product_group_specification',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product-group-specification','item-group-specification'), `btn_name`=REPLACE(`btn_name`,'product-group-specification','item-group-specification'), `remark`=REPLACE(`remark`,'product-group-specification','item-group-specification')
WHERE LOCATE('product-group-specification',`page_name`)>0 OR LOCATE('product-group-specification',`btn_name`)>0 OR LOCATE('product-group-specification',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'ProductFamilies','ItemFamilies'), `btn_name`=REPLACE(`btn_name`,'ProductFamilies','ItemFamilies'), `remark`=REPLACE(`remark`,'ProductFamilies','ItemFamilies')
WHERE LOCATE('ProductFamilies',`page_name`)>0 OR LOCATE('ProductFamilies',`btn_name`)>0 OR LOCATE('ProductFamilies',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'productFamilies','itemFamilies'), `btn_name`=REPLACE(`btn_name`,'productFamilies','itemFamilies'), `remark`=REPLACE(`remark`,'productFamilies','itemFamilies')
WHERE LOCATE('productFamilies',`page_name`)>0 OR LOCATE('productFamilies',`btn_name`)>0 OR LOCATE('productFamilies',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product-families','item-families'), `btn_name`=REPLACE(`btn_name`,'product-families','item-families'), `remark`=REPLACE(`remark`,'product-families','item-families')
WHERE LOCATE('product-families',`page_name`)>0 OR LOCATE('product-families',`btn_name`)>0 OR LOCATE('product-families',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'ProductFamily','ItemFamily'), `btn_name`=REPLACE(`btn_name`,'ProductFamily','ItemFamily'), `remark`=REPLACE(`remark`,'ProductFamily','ItemFamily')
WHERE LOCATE('ProductFamily',`page_name`)>0 OR LOCATE('ProductFamily',`btn_name`)>0 OR LOCATE('ProductFamily',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'productFamily','itemFamily'), `btn_name`=REPLACE(`btn_name`,'productFamily','itemFamily'), `remark`=REPLACE(`remark`,'productFamily','itemFamily')
WHERE LOCATE('productFamily',`page_name`)>0 OR LOCATE('productFamily',`btn_name`)>0 OR LOCATE('productFamily',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product_family','item_family'), `btn_name`=REPLACE(`btn_name`,'product_family','item_family'), `remark`=REPLACE(`remark`,'product_family','item_family')
WHERE LOCATE('product_family',`page_name`)>0 OR LOCATE('product_family',`btn_name`)>0 OR LOCATE('product_family',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product-family','item-family'), `btn_name`=REPLACE(`btn_name`,'product-family','item-family'), `remark`=REPLACE(`remark`,'product-family','item-family')
WHERE LOCATE('product-family',`page_name`)>0 OR LOCATE('product-family',`btn_name`)>0 OR LOCATE('product-family',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'ProductGroup','ItemGroup'), `btn_name`=REPLACE(`btn_name`,'ProductGroup','ItemGroup'), `remark`=REPLACE(`remark`,'ProductGroup','ItemGroup')
WHERE LOCATE('ProductGroup',`page_name`)>0 OR LOCATE('ProductGroup',`btn_name`)>0 OR LOCATE('ProductGroup',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'productGroup','itemGroup'), `btn_name`=REPLACE(`btn_name`,'productGroup','itemGroup'), `remark`=REPLACE(`remark`,'productGroup','itemGroup')
WHERE LOCATE('productGroup',`page_name`)>0 OR LOCATE('productGroup',`btn_name`)>0 OR LOCATE('productGroup',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product_group','item_group'), `btn_name`=REPLACE(`btn_name`,'product_group','item_group'), `remark`=REPLACE(`remark`,'product_group','item_group')
WHERE LOCATE('product_group',`page_name`)>0 OR LOCATE('product_group',`btn_name`)>0 OR LOCATE('product_group',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'product-group','item-group'), `btn_name`=REPLACE(`btn_name`,'product-group','item-group'), `remark`=REPLACE(`remark`,'product-group','item-group')
WHERE LOCATE('product-group',`page_name`)>0 OR LOCATE('product-group',`btn_name`)>0 OR LOCATE('product-group',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'产品组','物料组'), `btn_name`=REPLACE(`btn_name`,'产品组','物料组'), `remark`=REPLACE(`remark`,'产品组','物料组')
WHERE LOCATE('产品组',`page_name`)>0 OR LOCATE('产品组',`btn_name`)>0 OR LOCATE('产品组',`remark`)>0;
UPDATE `sys_btn` SET `page_name`=REPLACE(`page_name`,'hk-basic-data/item-','basic-data/item-'), `btn_name`=REPLACE(`btn_name`,'hk-basic-data/item-','basic-data/item-'), `remark`=REPLACE(`remark`,'hk-basic-data/item-','basic-data/item-')
WHERE LOCATE('hk-basic-data/item-',`page_name`)>0 OR LOCATE('hk-basic-data/item-',`btn_name`)>0 OR LOCATE('hk-basic-data/item-',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'ProductGroupSpecification','ItemGroupSpecification'), `column_label`=REPLACE(`column_label`,'ProductGroupSpecification','ItemGroupSpecification'), `field_code`=REPLACE(`field_code`,'ProductGroupSpecification','ItemGroupSpecification'), `data_source`=REPLACE(`data_source`,'ProductGroupSpecification','ItemGroupSpecification'), `remark`=REPLACE(`remark`,'ProductGroupSpecification','ItemGroupSpecification')
WHERE LOCATE('ProductGroupSpecification',`page_name`)>0 OR LOCATE('ProductGroupSpecification',`column_label`)>0 OR LOCATE('ProductGroupSpecification',`field_code`)>0 OR LOCATE('ProductGroupSpecification',`data_source`)>0 OR LOCATE('ProductGroupSpecification',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'productGroupSpecification','itemGroupSpecification'), `column_label`=REPLACE(`column_label`,'productGroupSpecification','itemGroupSpecification'), `field_code`=REPLACE(`field_code`,'productGroupSpecification','itemGroupSpecification'), `data_source`=REPLACE(`data_source`,'productGroupSpecification','itemGroupSpecification'), `remark`=REPLACE(`remark`,'productGroupSpecification','itemGroupSpecification')
WHERE LOCATE('productGroupSpecification',`page_name`)>0 OR LOCATE('productGroupSpecification',`column_label`)>0 OR LOCATE('productGroupSpecification',`field_code`)>0 OR LOCATE('productGroupSpecification',`data_source`)>0 OR LOCATE('productGroupSpecification',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product_group_specification','item_group_specification'), `column_label`=REPLACE(`column_label`,'product_group_specification','item_group_specification'), `field_code`=REPLACE(`field_code`,'product_group_specification','item_group_specification'), `data_source`=REPLACE(`data_source`,'product_group_specification','item_group_specification'), `remark`=REPLACE(`remark`,'product_group_specification','item_group_specification')
WHERE LOCATE('product_group_specification',`page_name`)>0 OR LOCATE('product_group_specification',`column_label`)>0 OR LOCATE('product_group_specification',`field_code`)>0 OR LOCATE('product_group_specification',`data_source`)>0 OR LOCATE('product_group_specification',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product-group-specification','item-group-specification'), `column_label`=REPLACE(`column_label`,'product-group-specification','item-group-specification'), `field_code`=REPLACE(`field_code`,'product-group-specification','item-group-specification'), `data_source`=REPLACE(`data_source`,'product-group-specification','item-group-specification'), `remark`=REPLACE(`remark`,'product-group-specification','item-group-specification')
WHERE LOCATE('product-group-specification',`page_name`)>0 OR LOCATE('product-group-specification',`column_label`)>0 OR LOCATE('product-group-specification',`field_code`)>0 OR LOCATE('product-group-specification',`data_source`)>0 OR LOCATE('product-group-specification',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'ProductFamilies','ItemFamilies'), `column_label`=REPLACE(`column_label`,'ProductFamilies','ItemFamilies'), `field_code`=REPLACE(`field_code`,'ProductFamilies','ItemFamilies'), `data_source`=REPLACE(`data_source`,'ProductFamilies','ItemFamilies'), `remark`=REPLACE(`remark`,'ProductFamilies','ItemFamilies')
WHERE LOCATE('ProductFamilies',`page_name`)>0 OR LOCATE('ProductFamilies',`column_label`)>0 OR LOCATE('ProductFamilies',`field_code`)>0 OR LOCATE('ProductFamilies',`data_source`)>0 OR LOCATE('ProductFamilies',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'productFamilies','itemFamilies'), `column_label`=REPLACE(`column_label`,'productFamilies','itemFamilies'), `field_code`=REPLACE(`field_code`,'productFamilies','itemFamilies'), `data_source`=REPLACE(`data_source`,'productFamilies','itemFamilies'), `remark`=REPLACE(`remark`,'productFamilies','itemFamilies')
WHERE LOCATE('productFamilies',`page_name`)>0 OR LOCATE('productFamilies',`column_label`)>0 OR LOCATE('productFamilies',`field_code`)>0 OR LOCATE('productFamilies',`data_source`)>0 OR LOCATE('productFamilies',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product-families','item-families'), `column_label`=REPLACE(`column_label`,'product-families','item-families'), `field_code`=REPLACE(`field_code`,'product-families','item-families'), `data_source`=REPLACE(`data_source`,'product-families','item-families'), `remark`=REPLACE(`remark`,'product-families','item-families')
WHERE LOCATE('product-families',`page_name`)>0 OR LOCATE('product-families',`column_label`)>0 OR LOCATE('product-families',`field_code`)>0 OR LOCATE('product-families',`data_source`)>0 OR LOCATE('product-families',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'ProductFamily','ItemFamily'), `column_label`=REPLACE(`column_label`,'ProductFamily','ItemFamily'), `field_code`=REPLACE(`field_code`,'ProductFamily','ItemFamily'), `data_source`=REPLACE(`data_source`,'ProductFamily','ItemFamily'), `remark`=REPLACE(`remark`,'ProductFamily','ItemFamily')
WHERE LOCATE('ProductFamily',`page_name`)>0 OR LOCATE('ProductFamily',`column_label`)>0 OR LOCATE('ProductFamily',`field_code`)>0 OR LOCATE('ProductFamily',`data_source`)>0 OR LOCATE('ProductFamily',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'productFamily','itemFamily'), `column_label`=REPLACE(`column_label`,'productFamily','itemFamily'), `field_code`=REPLACE(`field_code`,'productFamily','itemFamily'), `data_source`=REPLACE(`data_source`,'productFamily','itemFamily'), `remark`=REPLACE(`remark`,'productFamily','itemFamily')
WHERE LOCATE('productFamily',`page_name`)>0 OR LOCATE('productFamily',`column_label`)>0 OR LOCATE('productFamily',`field_code`)>0 OR LOCATE('productFamily',`data_source`)>0 OR LOCATE('productFamily',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product_family','item_family'), `column_label`=REPLACE(`column_label`,'product_family','item_family'), `field_code`=REPLACE(`field_code`,'product_family','item_family'), `data_source`=REPLACE(`data_source`,'product_family','item_family'), `remark`=REPLACE(`remark`,'product_family','item_family')
WHERE LOCATE('product_family',`page_name`)>0 OR LOCATE('product_family',`column_label`)>0 OR LOCATE('product_family',`field_code`)>0 OR LOCATE('product_family',`data_source`)>0 OR LOCATE('product_family',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product-family','item-family'), `column_label`=REPLACE(`column_label`,'product-family','item-family'), `field_code`=REPLACE(`field_code`,'product-family','item-family'), `data_source`=REPLACE(`data_source`,'product-family','item-family'), `remark`=REPLACE(`remark`,'product-family','item-family')
WHERE LOCATE('product-family',`page_name`)>0 OR LOCATE('product-family',`column_label`)>0 OR LOCATE('product-family',`field_code`)>0 OR LOCATE('product-family',`data_source`)>0 OR LOCATE('product-family',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'ProductGroup','ItemGroup'), `column_label`=REPLACE(`column_label`,'ProductGroup','ItemGroup'), `field_code`=REPLACE(`field_code`,'ProductGroup','ItemGroup'), `data_source`=REPLACE(`data_source`,'ProductGroup','ItemGroup'), `remark`=REPLACE(`remark`,'ProductGroup','ItemGroup')
WHERE LOCATE('ProductGroup',`page_name`)>0 OR LOCATE('ProductGroup',`column_label`)>0 OR LOCATE('ProductGroup',`field_code`)>0 OR LOCATE('ProductGroup',`data_source`)>0 OR LOCATE('ProductGroup',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'productGroup','itemGroup'), `column_label`=REPLACE(`column_label`,'productGroup','itemGroup'), `field_code`=REPLACE(`field_code`,'productGroup','itemGroup'), `data_source`=REPLACE(`data_source`,'productGroup','itemGroup'), `remark`=REPLACE(`remark`,'productGroup','itemGroup')
WHERE LOCATE('productGroup',`page_name`)>0 OR LOCATE('productGroup',`column_label`)>0 OR LOCATE('productGroup',`field_code`)>0 OR LOCATE('productGroup',`data_source`)>0 OR LOCATE('productGroup',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product_group','item_group'), `column_label`=REPLACE(`column_label`,'product_group','item_group'), `field_code`=REPLACE(`field_code`,'product_group','item_group'), `data_source`=REPLACE(`data_source`,'product_group','item_group'), `remark`=REPLACE(`remark`,'product_group','item_group')
WHERE LOCATE('product_group',`page_name`)>0 OR LOCATE('product_group',`column_label`)>0 OR LOCATE('product_group',`field_code`)>0 OR LOCATE('product_group',`data_source`)>0 OR LOCATE('product_group',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'product-group','item-group'), `column_label`=REPLACE(`column_label`,'product-group','item-group'), `field_code`=REPLACE(`field_code`,'product-group','item-group'), `data_source`=REPLACE(`data_source`,'product-group','item-group'), `remark`=REPLACE(`remark`,'product-group','item-group')
WHERE LOCATE('product-group',`page_name`)>0 OR LOCATE('product-group',`column_label`)>0 OR LOCATE('product-group',`field_code`)>0 OR LOCATE('product-group',`data_source`)>0 OR LOCATE('product-group',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'产品组','物料组'), `column_label`=REPLACE(`column_label`,'产品组','物料组'), `field_code`=REPLACE(`field_code`,'产品组','物料组'), `data_source`=REPLACE(`data_source`,'产品组','物料组'), `remark`=REPLACE(`remark`,'产品组','物料组')
WHERE LOCATE('产品组',`page_name`)>0 OR LOCATE('产品组',`column_label`)>0 OR LOCATE('产品组',`field_code`)>0 OR LOCATE('产品组',`data_source`)>0 OR LOCATE('产品组',`remark`)>0;
UPDATE `sys_data_scope_column` SET `page_name`=REPLACE(`page_name`,'hk-basic-data/item-','basic-data/item-'), `column_label`=REPLACE(`column_label`,'hk-basic-data/item-','basic-data/item-'), `field_code`=REPLACE(`field_code`,'hk-basic-data/item-','basic-data/item-'), `data_source`=REPLACE(`data_source`,'hk-basic-data/item-','basic-data/item-'), `remark`=REPLACE(`remark`,'hk-basic-data/item-','basic-data/item-')
WHERE LOCATE('hk-basic-data/item-',`page_name`)>0 OR LOCATE('hk-basic-data/item-',`column_label`)>0 OR LOCATE('hk-basic-data/item-',`field_code`)>0 OR LOCATE('hk-basic-data/item-',`data_source`)>0 OR LOCATE('hk-basic-data/item-',`remark`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'ProductGroupSpecification','ItemGroupSpecification')
WHERE LOCATE('ProductGroupSpecification',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'productGroupSpecification','itemGroupSpecification')
WHERE LOCATE('productGroupSpecification',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product_group_specification','item_group_specification')
WHERE LOCATE('product_group_specification',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product-group-specification','item-group-specification')
WHERE LOCATE('product-group-specification',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'ProductFamilies','ItemFamilies')
WHERE LOCATE('ProductFamilies',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'productFamilies','itemFamilies')
WHERE LOCATE('productFamilies',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product-families','item-families')
WHERE LOCATE('product-families',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'ProductFamily','ItemFamily')
WHERE LOCATE('ProductFamily',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'productFamily','itemFamily')
WHERE LOCATE('productFamily',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product_family','item_family')
WHERE LOCATE('product_family',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product-family','item-family')
WHERE LOCATE('product-family',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'ProductGroup','ItemGroup')
WHERE LOCATE('ProductGroup',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'productGroup','itemGroup')
WHERE LOCATE('productGroup',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product_group','item_group')
WHERE LOCATE('product_group',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'product-group','item-group')
WHERE LOCATE('product-group',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'产品组','物料组')
WHERE LOCATE('产品组',`page_name`)>0;
UPDATE `sys_user_favorite_page` SET `page_name`=REPLACE(`page_name`,'hk-basic-data/item-','basic-data/item-')
WHERE LOCATE('hk-basic-data/item-',`page_name`)>0;
COMMIT;

-- 2026-11-16：移除 production_line 产线管理页面及其授权、收藏和菜单关系，保留产线业务表及数据。
-- 只匹配产线基础资料页面，资源类型及资源池类型中的产线枚举继续保留。
DROP TEMPORARY TABLE IF EXISTS retired_production_line_page_ids;
CREATE TEMPORARY TABLE retired_production_line_page_ids AS
SELECT id FROM sys_page
WHERE TRIM(BOTH '/' FROM path) IN ('production-lines', 'production-line', 'ibp/production-line')
   OR component IN ('basic-data/production-lines/index', 'hk-basic-data/production-lines/index',
                    'mps/ibp/production-line/index', 'hk-mps/ibp/production-line/index')
   OR route_name IN ('production-lines', 'production-line', 'ibp-production-line');
START TRANSACTION;
DELETE r FROM sys_data_scope_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_production_line_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_btn r
LEFT JOIN sys_btn b ON b.id = r.btn_id
JOIN retired_production_line_page_ids p ON p.id = r.page_id OR p.id = b.page_id;
DELETE r FROM sys_role_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_production_line_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_page r JOIN retired_production_line_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_user_favorite_page r JOIN retired_production_line_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_menu_page r JOIN retired_production_line_page_ids p ON p.id = r.page_id;
DELETE c FROM sys_column c JOIN retired_production_line_page_ids p ON p.id = c.page_id;
DELETE b FROM sys_btn b JOIN retired_production_line_page_ids p ON p.id = b.page_id;
DELETE page FROM sys_page page JOIN retired_production_line_page_ids p ON p.id = page.id;
COMMIT;
DROP TEMPORARY TABLE retired_production_line_page_ids;

-- 2026-11-16：移除 tool 工具管理页面及其授权、收藏和菜单关系，保留工具业务表及数据。
-- 只匹配工具基础资料页面；资源类型中的工装枚举继续保留。
DROP TEMPORARY TABLE IF EXISTS retired_tool_page_ids;
CREATE TEMPORARY TABLE retired_tool_page_ids AS
SELECT id FROM sys_page
WHERE TRIM(BOTH '/' FROM path) IN ('tools', 'tooling-information', 'ibp/tooling-information')
   OR component IN ('basic-data/tools/index', 'hk-basic-data/tools/index',
                    'mps/ibp/tooling-information/index', 'hk-mps/ibp/tooling-information/index')
   OR route_name IN ('tools', 'tooling-information', 'ibp-tooling-information');
START TRANSACTION;
DELETE r FROM sys_data_scope_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_tool_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_btn r
LEFT JOIN sys_btn b ON b.id = r.btn_id
JOIN retired_tool_page_ids p ON p.id = r.page_id OR p.id = b.page_id;
DELETE r FROM sys_role_column r
LEFT JOIN sys_column c ON c.id = r.column_id
JOIN retired_tool_page_ids p ON p.id = r.page_id OR p.id = c.page_id;
DELETE r FROM sys_role_page r JOIN retired_tool_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_user_favorite_page r JOIN retired_tool_page_ids p ON p.id = r.page_id;
DELETE r FROM sys_menu_page r JOIN retired_tool_page_ids p ON p.id = r.page_id;
DELETE c FROM sys_column c JOIN retired_tool_page_ids p ON p.id = c.page_id;
DELETE b FROM sys_btn b JOIN retired_tool_page_ids p ON p.id = b.page_id;
DELETE page FROM sys_page page JOIN retired_tool_page_ids p ON p.id = page.id;
COMMIT;
DROP TEMPORARY TABLE retired_tool_page_ids;

-- 2026-11-25：工序、工艺路径和工序资源池统一 standard 前缀，保留资源 ID 与原授权关系。
UPDATE sys_page SET page_name='标准工序信息',path='standard-routings',component='basic-data/standard-routings/index',route_name='standard-routings',update_by='system',update_time=NOW()
WHERE component IN ('basic-data/routings/index','mps/ibp/process-information/index','hk-mps/ibp/process-information/index') OR TRIM(BOTH '/' FROM path)='routings';
UPDATE sys_page SET page_name='标准工艺路径',path='standard-routing-steps',component='basic-data/standard-routing-steps/index',route_name='standard-routing-steps',update_by='system',update_time=NOW()
WHERE component IN ('basic-data/routing-steps/index','mps/ibp/process-route/index','hk-mps/ibp/process-route/index') OR TRIM(BOTH '/' FROM path)='routing-steps';
UPDATE sys_page SET page_name='标准工序资源池',path='standard-routing-resource-pools',component='basic-data/standard-routing-resource-pools/index',route_name='standard-routing-resource-pools',update_by='system',update_time=NOW()
WHERE component='basic-data/routing-resource-pools/index' OR TRIM(BOTH '/' FROM path)='routing-resource-pools';
UPDATE sys_menu SET path=CONCAT('standard-',path),menu_name=CASE WHEN menu_name LIKE '标准%' THEN menu_name ELSE CONCAT('标准',menu_name) END,update_by='system',update_time=NOW()
WHERE path IN ('routings','routing-steps','routing-resource-pools');
UPDATE sys_btn b JOIN sys_page p ON p.id=b.page_id SET b.page_name=p.page_name,b.update_by='system',b.update_time=NOW()
WHERE p.component IN ('basic-data/standard-routings/index','basic-data/standard-routing-steps/index','basic-data/standard-routing-resource-pools/index') AND NOT (b.page_name <=> p.page_name);
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET
 c.column_code=CASE c.column_code WHEN 'routingId' THEN 'standardRoutingId' WHEN 'routingCode' THEN 'standardRoutingCode' WHEN 'routingName' THEN 'standardRoutingName' WHEN 'routingStepCode' THEN 'standardRoutingStepCode' ELSE c.column_code END,
 c.column_name=CASE WHEN c.column_name LIKE '工序%' OR c.column_name LIKE '工艺路径%' OR c.column_name LIKE '工艺路线%' THEN CONCAT('标准',c.column_name) ELSE c.column_name END,
 c.page_name=p.page_name,c.update_by='system',c.update_time=NOW()
WHERE p.component IN ('basic-data/standard-routings/index','basic-data/standard-routing-steps/index','basic-data/standard-routing-resource-pools/index','basic-data/supply-methods/index')
 AND (c.column_code IN ('routingId','routingCode','routingName','routingStepCode') OR c.column_name LIKE '工序%' OR c.column_name LIKE '工艺路径%' OR c.column_name LIKE '工艺路线%' OR NOT(c.page_name <=> p.page_name));
UPDATE sys_column SET data_source=REPLACE(REPLACE(data_source,'/basic-data/routing','/basic-data/standardRouting'),'/routingOptions','/standardRoutingOptions'),update_by='system',update_time=NOW()
WHERE data_source LIKE '%/basic-data/routing%' OR data_source LIKE '%/routingOptions%';
UPDATE sys_column SET data_source='StandardRoutingPoolPriority',update_by='system',update_time=NOW() WHERE data_source='RoutingPoolPriority';
UPDATE sys_page SET perms=REPLACE(REPLACE(REPLACE(perms,':routingResourcePool:',':standardRoutingResourcePool:'),':routingStep:',':standardRoutingStep:'),':routing:',':standardRouting:'),update_by='system',update_time=NOW()
WHERE perms LIKE '%:routing:%' OR perms LIKE '%:routingStep:%' OR perms LIKE '%:routingResourcePool:%';

UPDATE sys_data_scope_column d JOIN sys_column c ON c.id=d.column_id JOIN sys_page p ON p.id=d.page_id
SET d.field_code=c.column_code,d.column_label=c.column_name,d.page_name=p.page_name,d.data_source=c.data_source,d.update_by='system',d.update_time=NOW()
WHERE p.component IN ('basic-data/standard-routings/index','basic-data/standard-routing-steps/index','basic-data/standard-routing-resource-pools/index','basic-data/supply-methods/index')
 AND (NOT(d.field_code <=> c.column_code) OR NOT(d.column_label <=> c.column_name) OR NOT(d.page_name <=> p.page_name) OR NOT(d.data_source <=> c.data_source));
UPDATE sys_page child JOIN sys_page parent ON parent.id=child.parent_id
SET child.parent_page_name=parent.page_name,child.update_by='system',child.update_time=NOW()
WHERE parent.component IN ('basic-data/standard-routings/index','basic-data/standard-routing-steps/index','basic-data/standard-routing-resource-pools/index') AND NOT(child.parent_page_name <=> parent.page_name);
-- 2026-11-19 资源池日历增加全量刷新入口，不自动授予角色权限。
INSERT INTO sys_btn (page_id, page_name, btn_name, order_num, status, create_by, create_time)
SELECT p.id, p.page_name, '全量刷新', 9, '0', 'system', NOW()
FROM sys_page p
WHERE p.component = 'basic-data/resource-calendar-instances/index'
  AND NOT EXISTS (SELECT 1 FROM sys_btn b WHERE b.page_id = p.id AND b.btn_name = '全量刷新');

-- 2026-11-25：模具工装统一改为 tool 命名，原位保留页面、菜单、按钮、列及角色授权。
UPDATE sys_page SET path='tools',component='mps/tools/index',route_name='Tools',perms='mps:tool:list',update_by='system',update_time=NOW()
WHERE component='mps/toolings/index';
UPDATE sys_menu SET path='mps-tools',update_by='system',update_time=NOW() WHERE path='mps-toolings';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id
SET c.column_code=CASE c.column_code WHEN 'toolingType' THEN 'toolType' WHEN 'toolingCode' THEN 'toolCode' WHEN 'toolingName' THEN 'toolName' ELSE c.column_code END,
    c.data_source=CASE WHEN c.data_source='ToolingType' THEN 'ToolType' ELSE c.data_source END,c.update_by='system',c.update_time=NOW()
WHERE p.component='mps/tools/index' AND (c.column_code IN ('toolingType','toolingCode','toolingName') OR c.data_source='ToolingType');

-- 2026-11-24：MPS 模具工装页面、菜单、按钮和列，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @tool_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '模具工装',COALESCE(@tool_parent_id,0),IF(@tool_parent_id IS NULL,NULL,'基础数据管理'),30,'mps-tools','0','0','box','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='mps-tools');
SET @tool_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='mps-tools');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'模具工装',30,'tools','mps/tools/index','Tools',1,0,'0','0','mps:tool:list','box','system',NOW(),'模具与工装统一维护'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='mps/tools/index');
SET @tool_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/tools/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@tool_menu_id,@tool_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @tool_menu_id,@tool_page_id WHERE @tool_menu_id IS NOT NULL AND @tool_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@tool_menu_id AND page_id=@tool_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @tool_page_id,'模具工装',b.btn_name,b.order_num,'0','system',NOW()
FROM (SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num) b
WHERE @tool_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn x WHERE x.page_id=@tool_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @tool_page_id,'模具工装',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (SELECT 'toolType' AS column_code,'类型' AS column_name,'ENUM' AS data_type,'ToolType' AS data_source,1 AS order_num
UNION ALL
SELECT 'toolCode' AS column_code,'编码' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'toolName' AS column_code,'名称' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'availableQty' AS column_code,'可用数量' AS column_name,'NUMBER' AS data_type,NULL AS data_source,4 AS order_num
UNION ALL
SELECT 'productionRatio' AS column_code,'投产比' AS column_name,'NUMBER' AS data_type,NULL AS data_source,5 AS order_num
UNION ALL
SELECT 'status' AS column_code,'数据状态' AS column_name,'ENUM' AS data_type,'CommonStatus' AS data_source,6 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,7 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,10 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,11 AS order_num) c
WHERE @tool_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column x WHERE x.page_id=@tool_page_id AND x.column_code=c.column_code);
COMMIT;

-- 2026-11-25：MPS 外协限额页面、菜单、按钮和列，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @outsourcing_quota_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '外协限额',COALESCE(@outsourcing_quota_parent_id,0),IF(@outsourcing_quota_parent_id IS NULL,NULL,'基础数据管理'),30,'mps-outsourcing-quotas','0','0','box','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='mps-outsourcing-quotas');
SET @outsourcing_quota_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='mps-outsourcing-quotas');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'外协限额',30,'outsourcing-quotas','mps/outsourcing-quotas/index','OutsourcingQuotas',1,0,'0','0','mps:outsourcingQuota:list','box','system',NOW(),'按公司维护外协单月数量上限'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='mps/outsourcing-quotas/index');
SET @outsourcing_quota_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/outsourcing-quotas/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@outsourcing_quota_menu_id,@outsourcing_quota_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @outsourcing_quota_menu_id,@outsourcing_quota_page_id WHERE @outsourcing_quota_menu_id IS NOT NULL AND @outsourcing_quota_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@outsourcing_quota_menu_id AND page_id=@outsourcing_quota_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @outsourcing_quota_page_id,'外协限额',b.btn_name,b.order_num,'0','system',NOW()
FROM (SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num) b
WHERE @outsourcing_quota_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn x WHERE x.page_id=@outsourcing_quota_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @outsourcing_quota_page_id,'外协限额',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (SELECT 'companyCode' AS column_code,'公司编码' AS column_name,'STRING' AS data_type,NULL AS data_source,1 AS order_num
UNION ALL
SELECT 'companyName' AS column_code,'公司名称' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'monthlyLimit' AS column_code,'单月上限' AS column_name,'NUMBER' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'unit' AS column_code,'单位' AS column_name,'ENUM' AS data_type,'OutsourcingQuotaUnit' AS data_source,4 AS order_num
UNION ALL
SELECT 'status' AS column_code,'状态' AS column_name,'ENUM' AS data_type,'CommonStatus' AS data_source,5 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,7 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,10 AS order_num) c
WHERE @outsourcing_quota_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column x WHERE x.page_id=@outsourcing_quota_page_id AND x.column_code=c.column_code);
COMMIT;

-- 2026-11-25：MPS 工艺段页面、菜单、按钮和列，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @process_segment_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '工艺段',COALESCE(@process_segment_parent_id,0),IF(@process_segment_parent_id IS NULL,NULL,'基础数据管理'),30,'mps-process-segments','0','0','box','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='mps-process-segments');
SET @process_segment_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='mps-process-segments');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'工艺段',30,'process-segments','mps/process-segments/index','ProcessSegments',1,0,'0','0','mps:processSegment:list','box','system',NOW(),'按组织维护工艺段，工艺段编码全局唯一'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='mps/process-segments/index');
SET @process_segment_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/process-segments/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@process_segment_menu_id,@process_segment_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @process_segment_menu_id,@process_segment_page_id WHERE @process_segment_menu_id IS NOT NULL AND @process_segment_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@process_segment_menu_id AND page_id=@process_segment_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @process_segment_page_id,'工艺段',b.btn_name,b.order_num,'0','system',NOW()
FROM (SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num) b
WHERE @process_segment_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn x WHERE x.page_id=@process_segment_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @process_segment_page_id,'工艺段',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (SELECT 'orgCode' AS column_code,'组织编码' AS column_name,'STRING' AS data_type,NULL AS data_source,1 AS order_num
UNION ALL
SELECT 'orgName' AS column_code,'组织名称' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'processSegmentCode' AS column_code,'工艺段编码' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'processSegmentName' AS column_code,'工艺段名称' AS column_name,'STRING' AS data_type,NULL AS data_source,4 AS order_num
UNION ALL
SELECT 'status' AS column_code,'状态' AS column_name,'ENUM' AS data_type,'CommonStatus' AS data_source,5 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,7 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,10 AS order_num) c
WHERE @process_segment_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column x WHERE x.page_id=@process_segment_page_id AND x.column_code=c.column_code);
COMMIT;

-- 2026-11-25：MPS 外协产能页面、菜单、按钮和列，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @outsourcing_capacity_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '外协产能',COALESCE(@outsourcing_capacity_parent_id,0),IF(@outsourcing_capacity_parent_id IS NULL,NULL,'基础数据管理'),30,'mps-outsourcing-capacities','0','0','box','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='mps-outsourcing-capacities');
SET @outsourcing_capacity_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='mps-outsourcing-capacities');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'外协产能',30,'outsourcing-capacities','mps/outsourcing-capacities/index','OutsourcingCapacities',1,0,'0','0','mps:outsourcingCapacity:list','box','system',NOW(),'按厂家供应商维护每日产能及交付周期'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='mps/outsourcing-capacities/index');
SET @outsourcing_capacity_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/outsourcing-capacities/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@outsourcing_capacity_menu_id,@outsourcing_capacity_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @outsourcing_capacity_menu_id,@outsourcing_capacity_page_id WHERE @outsourcing_capacity_menu_id IS NOT NULL AND @outsourcing_capacity_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@outsourcing_capacity_menu_id AND page_id=@outsourcing_capacity_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @outsourcing_capacity_page_id,'外协产能',b.btn_name,b.order_num,'0','system',NOW()
FROM (SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num) b
WHERE @outsourcing_capacity_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn x WHERE x.page_id=@outsourcing_capacity_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @outsourcing_capacity_page_id,'外协产能',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (SELECT 'supplierCode' AS column_code,'厂家编码' AS column_name,'STRING' AS data_type,NULL AS data_source,1 AS order_num
UNION ALL
SELECT 'supplierName' AS column_code,'厂家名称' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'supplierOrgCode' AS column_code,'厂家组织编码' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'supplierOrgName' AS column_code,'厂家组织名称' AS column_name,'STRING' AS data_type,NULL AS data_source,4 AS order_num
UNION ALL
SELECT 'capacityType' AS column_code,'产能类型' AS column_name,'ENUM' AS data_type,'OutsourcingCapacityType' AS data_source,5 AS order_num
UNION ALL
SELECT 'capacityValue' AS column_code,'产能值（天）' AS column_name,'NUMBER' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'unit' AS column_code,'单位' AS column_name,'ENUM' AS data_type,'OutsourcingQuotaUnit' AS data_source,7 AS order_num
UNION ALL
SELECT 'leadTimeDays' AS column_code,'周期（天）' AS column_name,'NUMBER' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'status' AS column_code,'状态' AS column_name,'ENUM' AS data_type,'CommonStatus' AS data_source,9 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,10 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,11 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,12 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,13 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,14 AS order_num) c
WHERE @outsourcing_capacity_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column x WHERE x.page_id=@outsourcing_capacity_page_id AND x.column_code=c.column_code);
COMMIT;

-- 2026-11-26：物料工艺路线统一 item_routing_stage 命名，原位更新页面及菜单，保留 ID、按钮、列及授权关系。
USE `hk`;
START TRANSACTION;
UPDATE sys_page SET path='item-routing-stages',component='mps/item-routing-stages/index',route_name='ItemRoutingStages',perms='mps:itemRoutingStage:list',update_by='system',update_time=NOW()
WHERE component='mps/item-routings/index';
UPDATE sys_menu SET path='mps-item-routing-stages',update_by='system',update_time=NOW()
WHERE path='mps-item-routings';
COMMIT;

-- 2026-11-25：MPS 物料工艺路线页面、菜单、按钮和列，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @item_routing_stage_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '物料工艺路线',COALESCE(@item_routing_stage_parent_id,0),IF(@item_routing_stage_parent_id IS NULL,NULL,'基础数据管理'),30,'mps-item-routing-stages','0','0','box','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='mps-item-routing-stages');
SET @item_routing_stage_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='mps-item-routing-stages');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark)
SELECT 0,'物料工艺路线',30,'item-routing-stages','mps/item-routing-stages/index','ItemRoutingStages',1,0,'0','0','mps:itemRoutingStage:list','box','system',NOW(),'按物料、路线版本和工艺段维护小数周期'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='mps/item-routing-stages/index');
SET @item_routing_stage_page_id = (SELECT MIN(id) FROM sys_page WHERE component='mps/item-routing-stages/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@item_routing_stage_menu_id,@item_routing_stage_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @item_routing_stage_menu_id,@item_routing_stage_page_id WHERE @item_routing_stage_menu_id IS NOT NULL AND @item_routing_stage_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@item_routing_stage_menu_id AND page_id=@item_routing_stage_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @item_routing_stage_page_id,'物料工艺路线',b.btn_name,b.order_num,'0','system',NOW()
FROM (SELECT '查询' AS btn_name,1 AS order_num
UNION ALL
SELECT '重置' AS btn_name,2 AS order_num
UNION ALL
SELECT '新增' AS btn_name,3 AS order_num
UNION ALL
SELECT '编辑' AS btn_name,4 AS order_num
UNION ALL
SELECT '删除' AS btn_name,5 AS order_num
UNION ALL
SELECT '导入' AS btn_name,6 AS order_num
UNION ALL
SELECT '导出当前' AS btn_name,7 AS order_num
UNION ALL
SELECT '导出全部' AS btn_name,8 AS order_num
UNION ALL
SELECT '导出模板' AS btn_name,9 AS order_num) b
WHERE @item_routing_stage_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn x WHERE x.page_id=@item_routing_stage_page_id AND x.btn_name=b.btn_name);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @item_routing_stage_page_id,'物料工艺路线',0,c.column_code,c.column_name,c.data_type,c.data_source,c.order_num,'0','system',NOW()
FROM (SELECT 'itemCode' AS column_code,'物料编码' AS column_name,'STRING' AS data_type,NULL AS data_source,1 AS order_num
UNION ALL
SELECT 'itemName' AS column_code,'物料名称' AS column_name,'STRING' AS data_type,NULL AS data_source,2 AS order_num
UNION ALL
SELECT 'routingVersion' AS column_code,'工艺路线版本' AS column_name,'STRING' AS data_type,NULL AS data_source,3 AS order_num
UNION ALL
SELECT 'processSegmentCode' AS column_code,'工艺段编码' AS column_name,'STRING' AS data_type,NULL AS data_source,4 AS order_num
UNION ALL
SELECT 'processSegmentName' AS column_code,'工艺段名称' AS column_name,'STRING' AS data_type,NULL AS data_source,5 AS order_num
UNION ALL
SELECT 'cycleDays' AS column_code,'周期（天）' AS column_name,'NUMBER' AS data_type,NULL AS data_source,6 AS order_num
UNION ALL
SELECT 'status' AS column_code,'状态' AS column_name,'ENUM' AS data_type,'CommonStatus' AS data_source,7 AS order_num
UNION ALL
SELECT 'createBy' AS column_code,'创建人' AS column_name,'STRING' AS data_type,NULL AS data_source,8 AS order_num
UNION ALL
SELECT 'createTime' AS column_code,'创建时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,9 AS order_num
UNION ALL
SELECT 'updateBy' AS column_code,'更新人' AS column_name,'STRING' AS data_type,NULL AS data_source,10 AS order_num
UNION ALL
SELECT 'updateTime' AS column_code,'更新时间' AS column_name,'DATETIME' AS data_type,NULL AS data_source,11 AS order_num
UNION ALL
SELECT 'remark' AS column_code,'备注' AS column_name,'STRING' AS data_type,NULL AS data_source,12 AS order_num) c
WHERE @item_routing_stage_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column x WHERE x.page_id=@item_routing_stage_page_id AND x.column_code=c.column_code);
COMMIT;

-- 2026-11-26：页面快捷搜索增加后端拼音、首字母及自定义别名。
-- 历史页面按名称回填；名称变化后由 PageServiceImpl 重新生成，保留手工别名。
UPDATE sys_page SET search_pinyin='yonghuguanli', search_initials='yhgl' WHERE page_name='用户管理';
UPDATE sys_page SET search_pinyin='jiaoseguanli', search_initials='jsgl' WHERE page_name='角色管理';
UPDATE sys_page SET search_pinyin='caidanguanli', search_initials='cdgl' WHERE page_name='菜单管理';
UPDATE sys_page SET search_pinyin='bumenguanli', search_initials='bmgl' WHERE page_name='部门管理';
UPDATE sys_page SET search_pinyin='gangweiguanli', search_initials='gwgl' WHERE page_name='岗位管理';
UPDATE sys_page SET search_pinyin='zidianguanli', search_initials='zdgl' WHERE page_name='字典管理';
UPDATE sys_page SET search_pinyin='canshushezhi', search_initials='cssz' WHERE page_name='参数设置';
UPDATE sys_page SET search_pinyin='tongzhigonggao', search_initials='tzgg' WHERE page_name='通知公告';
UPDATE sys_page SET search_pinyin='dingshirenwu', search_initials='dsrw' WHERE page_name='定时任务';
UPDATE sys_page SET search_pinyin='xitongjiekou', search_initials='xtjk' WHERE page_name='系统接口';
UPDATE sys_page SET search_pinyin='caozuorizhi', search_initials='czrz' WHERE page_name='操作日志';
UPDATE sys_page SET search_pinyin='denglurizhi', search_initials='dlrz' WHERE page_name='登录日志';
UPDATE sys_page SET search_pinyin='yemianguanli', search_initials='ymgl' WHERE page_name='页面管理';
UPDATE sys_page SET search_pinyin='anniuguanli', search_initials='angl' WHERE page_name='按钮管理';
UPDATE sys_page SET search_pinyin='lieguanli', search_initials='lgl' WHERE page_name='列管理';
UPDATE sys_page SET search_pinyin='zidianshuju', search_initials='zdsj' WHERE page_name='字典数据';
UPDATE sys_page SET search_pinyin='zhixingrizhi', search_initials='zxrz' WHERE page_name='执行日志';
UPDATE sys_page SET search_pinyin='zuhuguanli', search_initials='zhgl' WHERE page_name='租户管理';
UPDATE sys_page SET search_pinyin='shujuyuanpeizhi', search_initials='sjypz' WHERE page_name='数据源配置';
UPDATE sys_page SET search_pinyin='jisuanguize', search_initials='jsgz' WHERE page_name='计算规则';
UPDATE sys_page SET search_pinyin='suanfayunsuanjiankong', search_initials='sfysjk' WHERE page_name='算法运算监控';
UPDATE sys_page SET search_pinyin='channengxinxi', search_initials='cnxx' WHERE page_name='产能信息';
UPDATE sys_page SET search_pinyin='channengjihuabaobiao', search_initials='cnjhbb' WHERE page_name='产能计划报表';
UPDATE sys_page SET search_pinyin='yueshuyumubiaopeizhi', search_initials='ysymbpz' WHERE page_name='约束与目标配置';
UPDATE sys_page SET search_pinyin='chengbenxinxi', search_initials='cbxx' WHERE page_name='成本信息';
UPDATE sys_page SET search_pinyin='chengbenxinxibaobiao', search_initials='cbxxbb' WHERE page_name='成本信息报表';
UPDATE sys_page SET search_pinyin='bizhongzhuanhuan', search_initials='bzzh' WHERE page_name='币种转换';
UPDATE sys_page SET search_pinyin='kehuxinxi', search_initials='khxx' WHERE page_name='客户信息';
UPDATE sys_page SET search_pinyin='jiaofuyanqiyujing', search_initials='jfyqyj' WHERE page_name='交付延期预警';
UPDATE sys_page SET search_pinyin='xuqiuyouxianjiguanli', search_initials='xqyxjgl' WHERE page_name='需求优先级管理';
UPDATE sys_page SET search_pinyin='xuqiushujubanbenguanli', search_initials='xqsjbbgl' WHERE page_name='需求数据版本管理';
UPDATE sys_page SET search_pinyin='shebeirili', search_initials='sbrl' WHERE page_name='设备日历';
UPDATE sys_page SET search_pinyin='shebeixuqiujihuabaobiao', search_initials='sbxqjhbb' WHERE page_name='设备需求计划报表';
UPDATE sys_page SET search_pinyin='shebeiguanli', search_initials='sbgl' WHERE page_name='设备管理';
UPDATE sys_page SET search_pinyin='shebeiduanqueyujing', search_initials='sbdqyj' WHERE page_name='设备短缺预警';
UPDATE sys_page SET search_pinyin='shebeigongjuguanxi', search_initials='sbgjgx' WHERE page_name='设备-工具关系';
UPDATE sys_page SET search_pinyin='yucexuqiu', search_initials='ycxq' WHERE page_name='预测需求';
UPDATE sys_page SET search_pinyin='gantetu', search_initials='gtt' WHERE page_name='甘特图';
UPDATE sys_page SET search_pinyin='kucunjihuabaobiao', search_initials='kcjhbb' WHERE page_name='库存计划报表';
UPDATE sys_page SET search_pinyin='kucundaizhiyujing', search_initials='kcdzyj' WHERE page_name='库存呆滞预警';
UPDATE sys_page SET search_pinyin='wuliaozhushuju', search_initials='wlzsj' WHERE page_name='物料主数据';
UPDATE sys_page SET search_pinyin='wuliaoxuqiujihuabaobiao', search_initials='wlxqjhbb' WHERE page_name='物料需求计划报表';
UPDATE sys_page SET search_pinyin='wuliaoshebeiguanxi', search_initials='wlsbgx' WHERE page_name='物料-设备关系';
UPDATE sys_page SET search_pinyin='wuliaokucunxinxi', search_initials='wlkcxx' WHERE page_name='物料库存信息';
UPDATE sys_page SET search_pinyin='wuliaohegongyiguanxi', search_initials='wlhgygx' WHERE page_name='物料和工艺关系';
UPDATE sys_page SET search_pinyin='wuliaoduanqueyujing', search_initials='wldqyj' WHERE page_name='物料短缺预警';
UPDATE sys_page SET search_pinyin='wuliaogongjuguanxi', search_initials='wlgjgx' WHERE page_name='物料-工具关系';
UPDATE sys_page SET search_pinyin='wuliaocangkuguanxi', search_initials='wlckgx' WHERE page_name='物料仓库关系';
UPDATE sys_page SET search_pinyin='zhushengchanjihuabaobiao', search_initials='zscjhbb' WHERE page_name='主生产计划报表';
UPDATE sys_page SET search_pinyin='jingxuqiushuju', search_initials='jxqsj' WHERE page_name='净需求数据';
UPDATE sys_page SET search_pinyin='dingdanjiaoqibaobiao', search_initials='ddjqbb' WHERE page_name='订单交期报表';
UPDATE sys_page SET search_pinyin='kehudingdanxing', search_initials='khddx' WHERE page_name='客户订单行';
UPDATE sys_page SET search_pinyin='jihuazhouqiguanli', search_initials='jhzqgl' WHERE page_name='计划周期管理';
UPDATE sys_page SET search_pinyin='jihuashujubanbenguanli', search_initials='jhsjbbgl' WHERE page_name='计划数据版本管理';
UPDATE sys_page SET search_pinyin='biaozhungongxuxinxi', search_initials='bzgxxx' WHERE page_name='标准工序信息';
UPDATE sys_page SET search_pinyin='biaozhungongyilujing', search_initials='bzgylj' WHERE page_name='标准工艺路径';
UPDATE sys_page SET search_pinyin='wuliaozuguanli', search_initials='wlzgl' WHERE page_name='物料组管理';
UPDATE sys_page SET search_pinyin='shengchanzuzhi', search_initials='sczz' WHERE page_name='生产组织';
UPDATE sys_page SET search_pinyin='xiaoshoudanjia', search_initials='xsdj' WHERE page_name='销售单价';
UPDATE sys_page SET search_pinyin='biaozhunbomshuju', search_initials='bzbomsj' WHERE page_name='标准BOM数据';
UPDATE sys_page SET search_pinyin='wuliaotidailiao', search_initials='wltdl' WHERE page_name='物料替代料';
UPDATE sys_page SET search_pinyin='gongyingshujubanbenguanli', search_initials='gysjbbgl' WHERE page_name='供应数据版本管理';
UPDATE sys_page SET search_pinyin='banzupaiban', search_initials='bzpb' WHERE page_name='班组排班';
UPDATE sys_page SET search_pinyin='gongzhuangmojuxuqiujihuabaobiao', search_initials='gzmjxqjhbb' WHERE page_name='工/装/模具需求计划报表';
UPDATE sys_page SET search_pinyin='gongzhuangmojuduanqueyujing', search_initials='gzmjdqyj' WHERE page_name='工/装/模具短缺预警';
UPDATE sys_page SET search_pinyin='zhuanfayunjihuabaobiao', search_initials='zfyjhbb' WHERE page_name='转/发运计划报表';
UPDATE sys_page SET search_pinyin='banbenchayiduibi', search_initials='bbcydb' WHERE page_name='版本差异对比';
UPDATE sys_page SET search_pinyin='cangkuguanli', search_initials='ckgl' WHERE page_name='仓库管理';
UPDATE sys_page SET search_pinyin='yujingshujuguanli', search_initials='yjsjgl' WHERE page_name='预警数据管理';
UPDATE sys_page SET search_pinyin='xitongmokuaiguanli', search_initials='xtmkgl' WHERE page_name='系统模块管理';
UPDATE sys_page SET search_pinyin='wuliaoguige', search_initials='wlgg' WHERE page_name='物料规格';
UPDATE sys_page SET search_pinyin='wuliaozuguige', search_initials='wlzgg' WHERE page_name='物料组规格';
UPDATE sys_page SET search_pinyin='xiaoxirizhi', search_initials='xxrz' WHERE page_name='消息日志';
UPDATE sys_page SET search_pinyin='shangchuanwenjianrizhi', search_initials='scwjrz' WHERE page_name='上传文件日志';
UPDATE sys_page SET search_pinyin='zhixingqiguanli', search_initials='zxqgl' WHERE page_name='执行器管理';
UPDATE sys_page SET search_pinyin='yunxingrizhi', search_initials='yxrz' WHERE page_name='运行日志';
UPDATE sys_page SET search_pinyin='wodeshenqing', search_initials='wdsq' WHERE page_name='我的申请';
UPDATE sys_page SET search_pinyin='liuchengdingyi', search_initials='lcdy' WHERE page_name='流程定义';
UPDATE sys_page SET search_pinyin='shijiantoudi', search_initials='sjtd' WHERE page_name='事件投递';
UPDATE sys_page SET search_pinyin='liuchengsheji', search_initials='lcsj' WHERE page_name='流程设计';
UPDATE sys_page SET search_pinyin='faqiliucheng', search_initials='fqlc' WHERE page_name='发起流程';
UPDATE sys_page SET search_pinyin='renwuzhongxin', search_initials='rwzx' WHERE page_name='任务中心';
UPDATE sys_page SET search_pinyin='wuliaocangkuguanxi', search_initials='wlckgx' WHERE page_name='物料仓库关系';
UPDATE sys_page SET search_pinyin='jihuadidian', search_initials='jhdd' WHERE page_name='计划地点';
UPDATE sys_page SET search_pinyin='qitaxuqiu', search_initials='qtxq' WHERE page_name='其他需求';
UPDATE sys_page SET search_pinyin='jihuadanyuan', search_initials='jhdy' WHERE page_name='计划单元';
UPDATE sys_page SET search_pinyin='jihuacanshu', search_initials='jhcs' WHERE page_name='计划参数';
UPDATE sys_page SET search_pinyin='kucunyue', search_initials='kcye' WHERE page_name='库存余额';
UPDATE sys_page SET search_pinyin='zaitukucun', search_initials='ztkc' WHERE page_name='在途库存';
UPDATE sys_page SET search_pinyin='zaizhikucun', search_initials='zzkc' WHERE page_name='在制库存';
UPDATE sys_page SET search_pinyin='ziyuanchi', search_initials='zyc' WHERE page_name='资源池';
UPDATE sys_page SET search_pinyin='ziyuan', search_initials='zy' WHERE page_name='资源';
UPDATE sys_page SET search_pinyin='banciguize', search_initials='bcgz' WHERE page_name='班次规则';
UPDATE sys_page SET search_pinyin='jiariguize', search_initials='jrgz' WHERE page_name='假日规则';
UPDATE sys_page SET search_pinyin='yichangrili', search_initials='ycrl' WHERE page_name='异常日历';
UPDATE sys_page SET search_pinyin='wuliaogongyingfangfa', search_initials='wlgyff' WHERE page_name='物料供应方法';
UPDATE sys_page SET search_pinyin='zhuanyunlujing', search_initials='zylj' WHERE page_name='转运路径';
UPDATE sys_page SET search_pinyin='ziyuanchihaocaixiaohao', search_initials='zychcxh' WHERE page_name='资源池耗材消耗';
UPDATE sys_page SET search_pinyin='daorurizhi', search_initials='drrz' WHERE page_name='导入日志';
UPDATE sys_page SET search_pinyin='dingdanxingzhixing', search_initials='ddxzx' WHERE page_name='订单行执行';
UPDATE sys_page SET search_pinyin='banzurilishili', search_initials='bzrlsl' WHERE page_name='班组日历实例';
UPDATE sys_page SET search_pinyin='duixiang', search_initials='dx' WHERE page_name='对象';
UPDATE sys_page SET search_pinyin='jiariguize', search_initials='jrgz' WHERE page_name='假日规则';
UPDATE sys_page SET search_pinyin='yichangrili', search_initials='ycrl' WHERE page_name='异常日历';
UPDATE sys_page SET search_pinyin='wuliaogongyingfangfa', search_initials='wlgyff' WHERE page_name='物料供应方法';
UPDATE sys_page SET search_pinyin='zhuanyunlujing', search_initials='zylj' WHERE page_name='转运路径';
UPDATE sys_page SET search_pinyin='ziyuanchihaocaixiaohao', search_initials='zychcxh' WHERE page_name='资源池耗材消耗';
UPDATE sys_page SET search_pinyin='ziyuanrilishili', search_initials='zyrlsl' WHERE page_name='资源日历实例';
UPDATE sys_page SET search_pinyin='gongyingshang', search_initials='gys' WHERE page_name='供应商';
UPDATE sys_page SET search_pinyin='kucunyue', search_initials='kcye' WHERE page_name='库存余额';
UPDATE sys_page SET search_pinyin='zaitukucun', search_initials='ztkc' WHERE page_name='在途库存';
UPDATE sys_page SET search_pinyin='zaizhikucun', search_initials='zzkc' WHERE page_name='在制库存';
UPDATE sys_page SET search_pinyin='biaozhungongxuziyuanchi', search_initials='bzgxzyc' WHERE page_name='标准工序资源池';
UPDATE sys_page SET search_pinyin='mojugongzhuang', search_initials='mjgz' WHERE page_name='模具工装';
UPDATE sys_page SET search_pinyin='waixiexiane', search_initials='wxxe' WHERE page_name='外协限额';
UPDATE sys_page SET search_pinyin='gongyiduan', search_initials='gyd' WHERE page_name='工艺段';
UPDATE sys_page SET search_pinyin='waixiechanneng', search_initials='wxcn' WHERE page_name='外协产能';
UPDATE sys_page SET search_pinyin='wuliaogongyiluxian', search_initials='wlgylx' WHERE page_name='物料工艺路线';

INSERT INTO sys_column (page_id,page_name,parent_id,column_code,column_name,data_type,order_num,status,create_by,create_time)
SELECT p.id,p.page_name,0,'searchAliases','搜索别名','STRING',90,'0','system',NOW()
FROM sys_page p WHERE p.path='pages'
AND NOT EXISTS (SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='searchAliases');

-- 2026-11-27：工艺路径头 routing 页面、菜单、按钮及列资源，不默认授予角色。
USE `hk`;
START TRANSACTION;
SET @routing_header_parent_id = (SELECT MIN(id) FROM sys_menu WHERE path='ibp-basic-data');
INSERT INTO sys_menu(menu_name,parent_id,parent_menu_name,order_num,path,visible,status,icon,create_by,create_time)
SELECT '工艺路径',COALESCE(@routing_header_parent_id,0),IF(@routing_header_parent_id IS NULL,NULL,'基础数据管理'),31,'basic-data-routings','0','0','route','system',NOW()
WHERE NOT EXISTS(SELECT 1 FROM sys_menu WHERE path='basic-data-routings');
SET @routing_header_menu_id = (SELECT MIN(id) FROM sys_menu WHERE path='basic-data-routings');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,remark,search_pinyin,search_initials)
SELECT 0,'工艺路径',31,'routings','basic-data/routings/index','Routings',1,0,'0','0','basic-data:routing:list','route','system',NOW(),'工艺路径头：编码及名称','gongyilujing','gylj'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/routings/index');
SET @routing_header_page_id = (SELECT MIN(id) FROM sys_page WHERE component='basic-data/routings/index');
INSERT INTO sys_system_menu(system_id,menu_id)
SELECT s.id,m.id FROM sys_system s JOIN sys_menu m ON m.id IN (@routing_header_menu_id,@routing_header_parent_id)
WHERE s.system_code='MPS' AND NOT EXISTS(SELECT 1 FROM sys_system_menu x WHERE x.system_id=s.id AND x.menu_id=m.id);
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT @routing_header_menu_id,@routing_header_page_id WHERE @routing_header_menu_id IS NOT NULL AND @routing_header_page_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM sys_menu_page WHERE menu_id=@routing_header_menu_id AND page_id=@routing_header_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','查询',1,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='查询');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','重置',2,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='重置');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','新增',3,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='新增');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','编辑',4,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='编辑');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','删除',5,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='删除');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','导入',6,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='导入');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','导出当前',7,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='导出当前');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','导出全部',8,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='导出全部');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径','导出模板',9,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_header_page_id AND btn_name='导出模板');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'routingCode','工艺路径编码','STRING',NULL,1,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='routingCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'routingName','工艺路径名称','STRING',NULL,2,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='routingName');

INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'status','数据状态','ENUM','CommonStatus',3,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='status');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'createBy','创建人','STRING',NULL,4,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='createBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'createTime','创建时间','DATETIME',NULL,5,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='createTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'updateBy','更新人','STRING',NULL,6,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='updateBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'updateTime','更新时间','DATETIME',NULL,7,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='updateTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT @routing_header_page_id,'工艺路径',0,'remark','备注','STRING',NULL,8,'0','system',NOW()
WHERE @routing_header_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_header_page_id AND column_code='remark');
COMMIT;

-- 2026-11-27：移除标准工序维护，旧标准工艺路径调整为Operation工序主数据及工序资源池。
USE `hk`;
START TRANSACTION;
UPDATE sys_page SET status='1',visible='1',update_by='system',update_time=NOW() WHERE component IN('basic-data/standard-routings/index','mps/ibp/process-information/index','hk-mps/ibp/process-information/index') AND (status<>'1' OR visible<>'1');
UPDATE sys_btn b JOIN sys_page p ON p.id=b.page_id SET b.status='1' WHERE p.component='basic-data/standard-routings/index' AND b.status<>'1';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.status='1' WHERE p.component='basic-data/standard-routings/index' AND c.status<>'1';
UPDATE sys_page SET page_name='工序',path='operations',component='basic-data/operations/index',route_name='Operations',perms='basic-data:operation:list',search_pinyin='gongxu',search_initials='gx',update_by='system',update_time=NOW() WHERE component IN('basic-data/standard-routing-steps/index','mps/ibp/process-route/index','hk-mps/ibp/process-route/index');
UPDATE sys_page SET page_name='工序资源池',path='operation-resource-pools',component='basic-data/operation-resource-pools/index',route_name='OperationResourcePools',perms='basic-data:operationResourcePool:list',search_pinyin='gongxuziyuanchi',search_initials='gxzyc',update_by='system',update_time=NOW() WHERE component='basic-data/standard-routing-resource-pools/index';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='operationCode',c.column_name='工序编码',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/operations/index' AND c.column_code='standardRoutingStepCode';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='operationName',c.column_name='工序名称',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/operations/index' AND c.column_code='standardRoutingName';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='operationId',c.column_name='工序',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/operation-resource-pools/index' AND c.column_code='standardRoutingId';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='operationCode',c.column_name='工序编码',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/operation-resource-pools/index' AND c.column_code='standardRoutingCode';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='operationName',c.column_name='工序名称',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/operation-resource-pools/index' AND c.column_code='standardRoutingName';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_code='routingCode',c.column_name='工艺路径编码',c.update_by='system',c.update_time=NOW() WHERE p.component='basic-data/supply-methods/index' AND c.column_code='standardRoutingId';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.status='1' WHERE p.component='basic-data/operations/index' AND c.column_code IN('standardRoutingId','standardRoutingCode') AND c.status<>'1';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.data_source='OperationPoolPriority' WHERE p.component='basic-data/operation-resource-pools/index' AND c.data_source='StandardRoutingPoolPriority';
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.data_source='/basic-data/operationResourcePool/operationOptions' WHERE p.component='basic-data/operation-resource-pools/index' AND c.column_code='operationId' AND c.data_source LIKE '%standardRouting%';
UPDATE sys_btn b JOIN sys_page p ON p.id=b.page_id SET b.page_name=p.page_name WHERE p.component IN('basic-data/operations/index','basic-data/operation-resource-pools/index') AND NOT(b.page_name <=> p.page_name);
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.page_name=p.page_name WHERE p.component IN('basic-data/operations/index','basic-data/operation-resource-pools/index') AND NOT(c.page_name <=> p.page_name);
UPDATE sys_data_scope_column d JOIN sys_column c ON c.id=d.column_id JOIN sys_page p ON p.id=c.page_id SET d.field_code=c.column_code,d.column_label=c.column_name,d.page_name=p.page_name,d.data_source=c.data_source,d.status=IF(c.status='1','1',d.status) WHERE p.component IN('basic-data/operations/index','basic-data/operation-resource-pools/index','basic-data/supply-methods/index') AND (NOT(d.field_code <=> c.column_code) OR NOT(d.column_label <=> c.column_name) OR NOT(d.page_name <=> p.page_name) OR NOT(d.data_source <=> c.data_source) OR (c.status='1' AND d.status<>'1'));
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,search_pinyin,search_initials) SELECT 0,'工序',4,'operations','basic-data/operations/index','Operations',1,0,'0','0','basic-data:operation:list','route','system',NOW(),'gongxu','gx' WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/operations/index');
SET @operation_page_id=(SELECT MIN(id) FROM sys_page WHERE component='basic-data/operations/index');
INSERT INTO sys_menu_page(menu_id,page_id) SELECT m.id,@operation_page_id FROM sys_menu m WHERE m.path='ibp-standard-process-data' AND NOT EXISTS(SELECT 1 FROM sys_menu_page x WHERE x.menu_id=m.id AND x.page_id=@operation_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','查询',1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='查询');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','重置',2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='重置');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','新增',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='新增');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','编辑',4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='编辑');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','删除',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='删除');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','导入',6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='导入');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','导出当前',7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='导出当前');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','导出全部',8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='导出全部');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序','导出模板',9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operation_page_id AND btn_name='导出模板');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'operationCode','工序编码','STRING',NULL,1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='operationCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'operationName','工序名称','STRING',NULL,2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='operationName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'status','数据状态','ENUM','CommonStatus',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='status');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'createBy','创建人','STRING',NULL,4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='createBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'createTime','创建时间','DATETIME',NULL,5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='createTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'updateBy','更新人','STRING',NULL,6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='updateBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'updateTime','更新时间','DATETIME',NULL,7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='updateTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_page_id,'工序',0,'remark','备注','STRING',NULL,8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_page_id AND column_code='remark');
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,search_pinyin,search_initials) SELECT 0,'工序资源池',4,'operation-resource-pools','basic-data/operation-resource-pools/index','OperationResourcePools',1,0,'0','0','basic-data:operationResourcePool:list','route','system',NOW(),'gongxuziyuanchi','gxzyc' WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/operation-resource-pools/index');
SET @operationResourcePool_page_id=(SELECT MIN(id) FROM sys_page WHERE component='basic-data/operation-resource-pools/index');
INSERT INTO sys_menu_page(menu_id,page_id) SELECT m.id,@operationResourcePool_page_id FROM sys_menu m WHERE m.path='ibp-process-supply' AND NOT EXISTS(SELECT 1 FROM sys_menu_page x WHERE x.menu_id=m.id AND x.page_id=@operationResourcePool_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','查询',1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='查询');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','重置',2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='重置');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','新增',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='新增');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','编辑',4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='编辑');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','删除',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='删除');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','导入',6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='导入');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','导出当前',7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='导出当前');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','导出全部',8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='导出全部');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池','导出模板',9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@operationResourcePool_page_id AND btn_name='导出模板');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'operationCode','工序编码','STRING',NULL,1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='operationCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'operationName','工序名称','STRING',NULL,2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='operationName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'poolCode','资源池编码','STRING',NULL,3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='poolCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'poolName','资源池名称','STRING',NULL,4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='poolName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'priorityFlag','优先级','ENUM','OperationPoolPriority',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='priorityFlag');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'status','数据状态','ENUM','CommonStatus',6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='status');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'createBy','创建人','STRING',NULL,7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='createBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'createTime','创建时间','DATETIME',NULL,8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='createTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'updateBy','更新人','STRING',NULL,9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='updateBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'updateTime','更新时间','DATETIME',NULL,10,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='updateTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operationResourcePool_page_id,'工序资源池',0,'remark','备注','STRING',NULL,11,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operationResourcePool_page_id AND column_code='remark');
COMMIT;

-- 2026-11-27：Operation增加序号，恢复同身份列资源，不默认授予角色。
SET @operation_sequence_page_id := (SELECT id FROM sys_page WHERE component='basic-data/operations/index' LIMIT 1);
UPDATE sys_column SET column_name='序号',data_type='NUMBER',data_source=NULL,status='0',order_num=3,update_by='system',update_time=NOW() WHERE page_id=@operation_sequence_page_id AND column_code='seqNo' AND (column_name<>'序号' OR data_type<>'NUMBER' OR data_source IS NOT NULL OR status<>'0' OR order_num<>3);
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @operation_sequence_page_id,'工序',0,'seqNo','序号','NUMBER',NULL,3,'0','system',NOW() WHERE @operation_sequence_page_id IS NOT NULL AND NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@operation_sequence_page_id AND column_code='seqNo');

-- 2026-12-01：补齐工艺路径步骤标准页面及喷砂、干燥参数，不默认授予角色。
START TRANSACTION;
INSERT INTO sys_page(parent_id,page_name,order_num,path,component,route_name,is_frame,is_cache,visible,status,perms,icon,create_by,create_time,search_pinyin,search_initials)
SELECT 0,'工艺路径步骤',5,'routing-steps','basic-data/routing-steps/index','RoutingSteps',1,0,'0','0','basic-data:routingStep:list','route','system',NOW(),'gongyilujingbuzhou','gyljbz'
WHERE NOT EXISTS(SELECT 1 FROM sys_page WHERE component='basic-data/routing-steps/index');
SET @routing_step_page_id=(SELECT MIN(id) FROM sys_page WHERE component='basic-data/routing-steps/index');
INSERT INTO sys_menu_page(menu_id,page_id)
SELECT DISTINCT source.menu_id,@routing_step_page_id FROM sys_menu_page source JOIN sys_page p ON p.id=source.page_id
WHERE p.component='basic-data/routings/index'
AND NOT EXISTS(SELECT 1 FROM sys_menu_page existing WHERE existing.menu_id=source.menu_id AND existing.page_id=@routing_step_page_id);
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','查询',1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='查询');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','重置',2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='重置');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','新增',3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='新增');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','编辑',4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='编辑');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','删除',5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='删除');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','导入',6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='导入');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','导出当前',7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='导出当前');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','导出全部',8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='导出全部');
INSERT INTO sys_btn(page_id,page_name,btn_name,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤','导出模板',9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_btn WHERE page_id=@routing_step_page_id AND btn_name='导出模板');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'routingCode','工艺路径编码','STRING',NULL,1,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='routingCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'routingName','工艺路径名称','STRING',NULL,2,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='routingName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'operationCode','工序编码','STRING',NULL,3,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='operationCode');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'operationName','工序名称','STRING',NULL,4,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='operationName');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'seqNo','顺序号','NUMBER',NULL,5,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='seqNo');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'sandblastingNumber','喷砂层数','NUMBER',NULL,6,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='sandblastingNumber');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'sandblastingTime','喷砂时间（分钟）','NUMBER',NULL,7,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='sandblastingTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'dryTime','干燥时间（小时）','NUMBER',NULL,8,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='dryTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'status','数据状态','ENUM','CommonStatus',9,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='status');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'createBy','创建人','STRING',NULL,10,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='createBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'createTime','创建时间','DATETIME',NULL,11,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='createTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'updateBy','更新人','STRING',NULL,12,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='updateBy');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'updateTime','更新时间','DATETIME',NULL,13,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='updateTime');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT @routing_step_page_id,'工艺路径步骤',0,'remark','备注','STRING',NULL,14,'0','system',NOW() WHERE NOT EXISTS(SELECT 1 FROM sys_column WHERE page_id=@routing_step_page_id AND column_code='remark');
COMMIT;

-- 2026-12-01：客户权重权限列，复用客户页面，不默认授予角色。
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time)
SELECT p.id,p.page_name,0,'customerWeight','客户权重','NUMBER',NULL,4,'0','system',NOW() FROM sys_page p
WHERE p.component IN ('basic-data/customers/index','hk-basic-data/customers/index')
AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='customerWeight');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name='客户权重',c.data_type='NUMBER',c.data_source=NULL,c.status='0',c.order_num=4
WHERE p.component IN ('basic-data/customers/index','hk-basic-data/customers/index') AND c.column_code='customerWeight'
AND (c.column_name<>'客户权重' OR c.data_type<>'NUMBER' OR c.data_source IS NOT NULL OR c.status<>'0' OR c.order_num<>4);

-- 2026-12-01：组织类型枚举列，保留原页面与角色授权。
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'orgType','组织类型','ENUM','OrganizationType',3,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/organizations/index','hk-basic-data/organizations/index','mps/ibp/production-organization/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='orgType');

-- 2026-12-01：物料主数据补齐图片字段，复用既有页面，不自动授予角色。
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'drawingNo','图号','STRING',NULL,30,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='drawingNo');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'productType','产品类型','ENUM','ProductType',31,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='productType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'processType','工艺类型','ENUM','ProcessType',32,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='processType');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'specification','规格','STRING',NULL,33,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='specification');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'model','型号','STRING',NULL,34,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='model');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'unitWeight','单件重量','NUMBER',NULL,35,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='unitWeight');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'material','材料','STRING',NULL,36,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='material');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'groupCount','组数','NUMBER',NULL,37,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='groupCount');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'yieldRate','合格率','NUMBER',NULL,38,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='yieldRate');
INSERT INTO sys_column(page_id,page_name,parent_id,column_code,column_name,data_type,data_source,order_num,status,create_by,create_time) SELECT p.id,p.page_name,0,'orderMergeFlag','订单可串','ENUM','YesOrNo',39,'0','system',NOW() FROM sys_page p WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND NOT EXISTS(SELECT 1 FROM sys_column c WHERE c.page_id=p.id AND c.column_code='orderMergeFlag');
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.column_name=CASE c.column_code WHEN 'itemFamilyId' THEN '产品大类' WHEN 'itemFamilyCode' THEN '产品大类编码' WHEN 'itemFamilyName' THEN '产品大类名称' WHEN 'itemCategory' THEN '物料类型' END WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND c.column_code IN ('itemFamilyId','itemFamilyCode','itemFamilyName','itemCategory') AND c.column_name<>CASE c.column_code WHEN 'itemFamilyId' THEN '产品大类' WHEN 'itemFamilyCode' THEN '产品大类编码' WHEN 'itemFamilyName' THEN '产品大类名称' WHEN 'itemCategory' THEN '物料类型' END;

-- 2026-12-01：物料材料字段改为枚举，保留现有列及授权。
UPDATE sys_column c JOIN sys_page p ON p.id=c.page_id SET c.data_type='ENUM',c.data_source='ItemMaterial' WHERE p.component IN ('basic-data/items/index','hk-basic-data/items/index') AND c.column_code='material' AND (c.data_type<>'ENUM' OR c.data_source IS NULL OR c.data_source<>'ItemMaterial');
