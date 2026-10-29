-- 统一使用 status：0启用、1停用；任一历史状态停用时保持停用。
SET NAMES utf8mb4;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='item' AND column_name='enabled_flag'), 'UPDATE `hk`.`item` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='item' AND constraint_name='chk_item_enabled'), 'ALTER TABLE `hk`.`item` DROP CHECK `chk_item_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='item' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`item` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='item_substitute' AND column_name='enabled_flag'), 'UPDATE `hk`.`item_substitute` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='item_substitute' AND constraint_name='chk_substitute_enabled'), 'ALTER TABLE `hk`.`item_substitute` DROP CHECK `chk_substitute_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='item_substitute' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`item_substitute` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='production_org' AND column_name='enabled_flag'), 'UPDATE `hk`.`production_org` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='production_org' AND constraint_name='chk_production_org_enabled'), 'ALTER TABLE `hk`.`production_org` DROP CHECK `chk_production_org_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='production_org' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`production_org` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='product_family' AND column_name='enabled_flag'), 'UPDATE `hk`.`product_family` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='product_family' AND constraint_name='chk_product_family_enabled'), 'ALTER TABLE `hk`.`product_family` DROP CHECK `chk_product_family_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='product_family' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`product_family` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='plan_location' AND column_name='enabled_flag'), 'UPDATE `hk`.`plan_location` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='plan_location' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`plan_location` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='resource_pool' AND column_name='enabled_flag'), 'UPDATE `hk`.`resource_pool` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='resource_pool' AND constraint_name='chk_resource_pool_enabled'), 'ALTER TABLE `hk`.`resource_pool` DROP CHECK `chk_resource_pool_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='resource_pool' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`resource_pool` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='resource' AND column_name='enabled_flag'), 'UPDATE `hk`.`resource` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk' AND table_name='resource' AND constraint_name='chk_resource_enabled'), 'ALTER TABLE `hk`.`resource` DROP CHECK `chk_resource_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='resource' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`resource` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='customer' AND column_name='enabled_flag'), 'UPDATE `hk`.`customer` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk' AND table_name='customer' AND column_name='enabled_flag'), 'ALTER TABLE `hk`.`customer` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='item' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`item` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='item' AND constraint_name='chk_item_enabled'), 'ALTER TABLE `hk-basic`.`item` DROP CHECK `chk_item_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='item' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`item` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='item_substitute' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`item_substitute` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='item_substitute' AND constraint_name='chk_substitute_enabled'), 'ALTER TABLE `hk-basic`.`item_substitute` DROP CHECK `chk_substitute_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='item_substitute' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`item_substitute` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='production_org' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`production_org` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='production_org' AND constraint_name='chk_production_org_enabled'), 'ALTER TABLE `hk-basic`.`production_org` DROP CHECK `chk_production_org_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='production_org' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`production_org` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='product_family' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`product_family` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='product_family' AND constraint_name='chk_product_family_enabled'), 'ALTER TABLE `hk-basic`.`product_family` DROP CHECK `chk_product_family_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='product_family' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`product_family` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='plan_location' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`plan_location` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='plan_location' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`plan_location` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='resource_pool' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`resource_pool` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='resource_pool' AND constraint_name='chk_resource_pool_enabled'), 'ALTER TABLE `hk-basic`.`resource_pool` DROP CHECK `chk_resource_pool_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='resource_pool' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`resource_pool` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='resource' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`resource` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.table_constraints WHERE constraint_schema='hk-basic' AND table_name='resource' AND constraint_name='chk_resource_enabled'), 'ALTER TABLE `hk-basic`.`resource` DROP CHECK `chk_resource_enabled`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='resource' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`resource` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='customer' AND column_name='enabled_flag'), 'UPDATE `hk-basic`.`customer` SET status=CASE WHEN status=''1'' OR enabled_flag IN (''否'',''NO'',''N'',''0'',''false'') THEN ''1'' ELSE ''0'' END', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;
SET
@status_sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema='hk-basic' AND table_name='customer' AND column_name='enabled_flag'), 'ALTER TABLE `hk-basic`.`customer` DROP COLUMN `enabled_flag`', 'SELECT 1');
PREPARE status_stmt FROM @status_sql;
EXECUTE status_stmt;
DEALLOCATE PREPARE status_stmt;

USE
`hk`;
UPDATE sys_column legacy_column
    JOIN sys_page legacy_page
ON legacy_page.page_id=legacy_column.page_id
    LEFT JOIN sys_column enabled_column ON enabled_column.page_id=legacy_column.page_id AND enabled_column.column_code='enabledFlag'
    SET legacy_column.column_code='enabledFlag'
WHERE legacy_column.column_code='customSpecEnabled'
  AND enabled_column.column_id IS NULL
  AND (legacy_page.component='hk-basic-data/product-families/index'
   OR legacy_page.path='product-families');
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
SELECT r.role_id, r.system_id, r.menu_id, r.page_id, current_column.column_id
FROM sys_role_column r
         JOIN sys_column old ON old.column_id = r.column_id AND old.column_code = 'enabledFlag'
         JOIN sys_column current_column
              ON current_column.page_id = old.page_id AND current_column.column_code = 'status';
UPDATE sys_data_scope_column rule_row
    JOIN sys_column old
ON old.page_id=rule_row.page_id AND old.column_code='enabledFlag'
    JOIN sys_column current_column ON current_column.page_id= old.page_id AND current_column.column_code='status'
    SET rule_row.column_id=current_column.column_id, rule_row.field_code='status', rule_row.column_label='状态', rule_row.data_type='ENUM', rule_row.data_source='CommonStatus', rule_row.value_content=REPLACE(REPLACE(REPLACE(REPLACE(rule_row.value_content, '是', '0'), '否', '1'), 'YES', '0'), 'NO', '1'), rule_row.value_labels=REPLACE(REPLACE(rule_row.value_labels, '是', '启用'), '否', '停用')
WHERE rule_row.column_id= old.column_id OR rule_row.field_code IN ('enabledFlag', 'enabled_flag');
UPDATE sys_column child JOIN sys_column old
ON child.parent_id= old.column_id AND old.column_code='enabledFlag'
    JOIN sys_column current_column ON current_column.page_id= old.page_id AND current_column.column_code='status'
    SET child.parent_id=current_column.column_id, child.parent_column_code='status', child.parent_column_name='状态';
DELETE
r FROM sys_role_column r JOIN sys_column old ON old.column_id=r.column_id WHERE old.column_code='enabledFlag';
DELETE
FROM sys_column
WHERE column_code = 'enabledFlag';
