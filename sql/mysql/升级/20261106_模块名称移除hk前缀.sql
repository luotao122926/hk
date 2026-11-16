-- 在主库 hk 执行；只更新前端组件所属模块标识，不修改数据库名、资源 ID 和授权关系。
-- 历史升级脚本按原顺序执行后，再执行本脚本；重复执行不会再次改变已迁移的组件。
START TRANSACTION;

UPDATE sys_page
SET component = SUBSTRING(component, 4)
WHERE component REGEXP '^hk-(basic-data|mps|system|job|workflow)/';

COMMIT;

-- 应返回 0；前端兼容旧组件标识，可先发布前端再迁移元数据。
SELECT COUNT(*) AS remaining_legacy_components
FROM sys_page
WHERE component REGEXP '^hk-(basic-data|mps|system|job|workflow)/';
