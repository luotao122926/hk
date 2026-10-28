-- 03_租户与数据源必要初始化数据
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `sys_data_source_config` (`id`, `data_source_key`, `url`, `username`, `password`, `driver_class_name`,
                                      `initial_size`, `min_idle`, `max_active`, `max_wait`, `connect_timeout`,
                                      `socket_timeout`, `test_while_idle`, `test_on_borrow`, `test_on_return`,
                                      `keep_alive`, `time_between_eviction_runs_millis`,
                                      `min_evictable_idle_time_millis`, `max_evictable_idle_time_millis`,
                                      `connect_properties`, `remark`, `create_dept`, `create_by`, `create_time`,
                                      `update_by`, `update_time`, `status`)
SELECT 1,
       'hk-basic',
       COALESCE(@HK_TENANT_JDBC_URL, ''),
       COALESCE(@HK_TENANT_DB_USERNAME, ''),
       COALESCE(@HK_TENANT_DB_PASSWORD, ''),
       'com.mysql.cj.jdbc.Driver',
       1,
       1,
       50,
       60000,
       30000,
       60000,
       '1',
       '0',
       '0',
       '1',
       60000,
       300000,
       900000,
       NULL,
       '初始化数据源；连接信息由部署参数提供，未配置时停用',
       NULL,
       NULL,
       NULL,
       'admin',
       '2026-08-14 14:21:00',
       CASE
           WHEN NULLIF(@HK_TENANT_JDBC_URL, '') IS NOT NULL AND NULLIF(@HK_TENANT_DB_USERNAME, '') IS NOT NULL AND
                @HK_TENANT_DB_PASSWORD IS NOT NULL THEN '0'
           ELSE '1' END WHERE NOT EXISTS (SELECT 1 FROM `sys_data_source_config` WHERE `id` <=> 1);

INSERT INTO `sys_tenant` (`tenant_id`, `tenant_code`, `tenant_name`, `data_source_key`, `order_num`, `status`,
                          `create_by`, `create_time`, `update_by`, `update_time`, `remark`)
SELECT 1,
       'luogu',
       '罗古',
       'hk-basic',
       0,
       CASE
           WHEN NULLIF(@HK_TENANT_JDBC_URL, '') IS NOT NULL AND NULLIF(@HK_TENANT_DB_USERNAME, '') IS NOT NULL AND
                @HK_TENANT_DB_PASSWORD IS NOT NULL THEN '0'
           ELSE '1' END,
       'admin',
       '2026-08-14 15:00:14',
       '',
       NULL,
       '' WHERE NOT EXISTS (SELECT 1 FROM `sys_tenant` WHERE `tenant_id` <=> 1);

COMMIT;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `sys_tenant` a JOIN `sys_data_source_config` b
ON CONVERT (a.`data_source_key` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`data_source_key` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`data_source_id`=b.`id`;
