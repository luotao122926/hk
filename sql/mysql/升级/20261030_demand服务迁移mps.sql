-- 在中心数据库执行；可重复执行，保留页面 ID、菜单关系及角色授权。
-- 与 hk-mps 后端、/hk/mps/ 前端及 Nacos mps 网关配置同时发布。
SET NAMES utf8mb4;
START TRANSACTION;

UPDATE sys_page
SET component = CONCAT('hk-mps/', SUBSTRING(component, CHAR_LENGTH('hk-demand/') + 1))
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

UPDATE wf_business_type SET extension_service = 'mps' WHERE extension_service = 'demand';
UPDATE wf_application SET extension_service = 'mps' WHERE extension_service = 'demand';
UPDATE wf_event_outbox SET target_service = 'mps' WHERE target_service = 'demand';

COMMIT;
