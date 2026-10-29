-- 在途库存重命名：保留原表数据、页面标识和角色权限关联。
SET NAMES utf8mb4;
SET
@rename_sql = IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema = 'hk' AND table_name = 'scheduled_receipt'), 'RENAME TABLE `hk`.`scheduled_receipt` TO `hk`.`in_transit_inventory`', 'SELECT 1');
PREPARE rename_statement FROM @rename_sql;
EXECUTE rename_statement;
DEALLOCATE PREPARE rename_statement;
SET
@rename_sql = IF(EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema = 'hk-basic' AND table_name = 'scheduled_receipt'), 'RENAME TABLE `hk-basic`.`scheduled_receipt` TO `hk-basic`.`in_transit_inventory`', 'SELECT 1');
PREPARE rename_statement FROM @rename_sql;
EXECUTE rename_statement;
DEALLOCATE PREPARE rename_statement;
USE
`hk`;
UPDATE sys_page
SET page_name  = '在途库存',
    path       = 'in-transit-inventories',
    component  = 'hk-basic-data/in-transit-inventories/index',
    route_name = 'InTransitInventories'
WHERE component = 'hk-basic-data/scheduled-receipts/index';
UPDATE sys_btn b JOIN sys_page p
ON b.page_id = p.page_id SET b.page_name = '在途库存'
WHERE p.component = 'hk-basic-data/in-transit-inventories/index';
UPDATE sys_column co JOIN sys_page p
ON co.page_id = p.page_id SET co.page_name = '在途库存', co.data_source = CASE WHEN co.data_source = 'ReceiptDocType' THEN 'InTransitInventoryDocType' ELSE co.data_source END
WHERE p.component = 'hk-basic-data/in-transit-inventories/index';
UPDATE sys_user_favorite_page f JOIN sys_page p
ON f.page_id = p.page_id SET f.page_name = '在途库存'
WHERE p.component = 'hk-basic-data/in-transit-inventories/index';
UPDATE sys_data_scope_column d JOIN sys_page p
ON d.page_id = p.page_id SET d.page_name = '在途库存'
WHERE p.component = 'hk-basic-data/in-transit-inventories/index';

