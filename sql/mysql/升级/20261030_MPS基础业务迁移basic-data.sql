-- 客户、客户订单行、其他需求迁移至 basic-data，只修改页面组件与关联接口地址。
-- 保留原页面、按钮、列、菜单关系及角色授权，不重建业务表、不移动或删除业务数据。
USE `hk`;
START TRANSACTION;

UPDATE sys_page
SET component = 'hk-basic-data/customers/index'
WHERE component IN ('hk-mps/customers/index', 'hk-demand/customers/index', 'hk-mps/ibp/customer-information/index', 'hk-demand/ibp/customer-information/index', 'hk-basic-data/ibp/customer-information/index');

UPDATE sys_page
SET component = 'hk-basic-data/sales-orders/index'
WHERE component IN ('hk-mps/sales-orders/index', 'hk-demand/sales-orders/index', 'hk-mps/ibp/order-information/index', 'hk-demand/ibp/order-information/index', 'hk-basic-data/ibp/order-information/index');

UPDATE sys_page
SET component = 'hk-basic-data/demands/index'
WHERE component IN ('hk-mps/demands/index', 'hk-demand/demands/index');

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
