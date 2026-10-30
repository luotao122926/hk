-- nacos / 01_配置中心：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `nacos`;

SET NAMES utf8mb4;
USE
`nacos`;

-- 按主键跳过已存在记录，不覆盖既有数据。
START TRANSACTION;

INSERT INTO `tenant_info` (`id`, `kp`, `tenant_id`, `tenant_name`, `tenant_desc`, `create_source`, `gmt_create`,
                           `gmt_modified`)
SELECT 1,
       '1',
       'hk',
       'hk',
       '',
       'nacos',
       1781227354952,
       1781227354952 WHERE NOT EXISTS (SELECT 1 FROM `tenant_info` WHERE `id` <=> 1);

INSERT INTO `tenant_info` (`id`, `kp`, `tenant_id`, `tenant_name`, `tenant_desc`, `create_source`, `gmt_create`,
                           `gmt_modified`)
SELECT 2,
       '1',
       'luogu',
       'luogu',
       'luogu',
       'nacos',
       1784186683560,
       1784186683560 WHERE NOT EXISTS (SELECT 1 FROM `tenant_info` WHERE `id` <=> 2);

COMMIT;
