-- 统一数据库实体的单主键：Long id，保留现有主键值与外键字段名称。
-- 适用于 MySQL 8；请先停止写入并备份数据库，然后与本次代码一起发布。
-- 只处理清单中的业务表，不修改联合主键关系表及第三方工作流引擎表。
-- 默认升级 hk、hk-basic；其他租户库在清理过程前追加 CALL hk.migrate_entity_ids('实际库名')。
-- 发布后刷新字典等对象缓存，并使旧登录会话重新登录，避免继续读取旧主键属性名。
SET NAMES utf8mb4;
USE hk;

DROP TEMPORARY TABLE IF EXISTS hk_entity_id_migration;
CREATE TEMPORARY TABLE hk_entity_id_migration (
    table_name varchar(128) NOT NULL PRIMARY KEY,
    old_column varchar(128) NOT NULL
);
INSERT INTO hk_entity_id_migration (table_name, old_column) VALUES
    ('algorithm_execution_config', 'config_id'),
    ('algorithm_execution_log', 'execution_id'),
    ('bom', 'id'),
    ('equipment', 'id'),
    ('in_transit_inventory', 'id'),
    ('inventory_balance', 'id'),
    ('item', 'id'),
    ('item_specification', 'id'),
    ('item_substitute', 'id'),
    ('item_warehouse', 'id'),
    ('production_org', 'id'),
    ('plan_location', 'id'),
    ('plan_parameter', 'id'),
    ('plan_unit', 'id'),
    ('pool_capacity_bucket', 'id'),
    ('pool_item_matrix', 'id'),
    ('product_family', 'id'),
    ('product_group_specification', 'id'),
    ('production_line', 'id'),
    ('resource', 'id'),
    ('resource_pool', 'id'),
    ('tool', 'id'),
    ('warehouse', 'id'),
    ('wip_inventory', 'id'),
    ('sys_import_log', 'import_log_id'),
    ('sys_file_operation_log', 'file_log_id'),
    ('sys_oper_log', 'oper_id'),
    ('sys_message_consume', 'consume_id'),
    ('sys_message_outbox', 'outbox_id'),
    ('sys_message_template', 'template_id'),
    ('customer', 'id'),
    ('demand', 'id'),
    ('Sales_order', 'id'),
    ('sys_integration_api', 'id'),
    ('sys_integration_auth', 'id'),
    ('sys_integration_log', 'id'),
    ('job_group', 'id'),
    ('job_info', 'id'),
    ('job_log', 'id'),
    ('job_logglue', 'id'),
    ('job_log_report', 'id'),
    ('job_registry', 'id'),
    ('sys_btn', 'btn_id'),
    ('sys_calculation_rule', 'rule_id'),
    ('sys_calculation_rule_input', 'input_id'),
    ('sys_column', 'column_id'),
    ('sys_config', 'config_id'),
    ('sys_data_scope', 'id'),
    ('sys_data_scope_column', 'id'),
    ('sys_data_source_config', 'id'),
    ('sys_dept', 'dept_id'),
    ('sys_dict_data', 'dict_code'),
    ('sys_dict_type', 'dict_id'),
    ('sys_logininfor', 'info_id'),
    ('sys_menu', 'menu_id'),
    ('sys_notice', 'notice_id'),
    ('sys_notice_read', 'read_id'),
    ('sys_page', 'page_id'),
    ('sys_post', 'post_id'),
    ('sys_role', 'role_id'),
    ('sys_system', 'system_id'),
    ('sys_tenant', 'tenant_id'),
    ('sys_user', 'user_id'),
    ('sys_user_favorite_page', 'favorite_id'),
    ('sys_user_preference', 'preference_id'),
    ('wf_application', 'id'),
    ('wf_application_data', 'id'),
    ('wf_business_definition', 'id'),
    ('wf_event_outbox', 'id'),
    ('wf_operation_log', 'id'),
    ('wf_process_version', 'id');

DROP PROCEDURE IF EXISTS migrate_entity_ids;
DELIMITER $$
CREATE PROCEDURE migrate_entity_ids(IN target_schema varchar(128))
BEGIN
    DECLARE finished boolean DEFAULT false;
    DECLARE current_table varchar(128);
    DECLARE old_column varchar(128);
    DECLARE table_count int DEFAULT 0;
    DECLARE old_count int DEFAULT 0;
    DECLARE id_count int DEFAULT 0;
    DECLARE primary_count int DEFAULT 0;
    DECLARE saved_fk_checks int DEFAULT 1;
    DECLARE id_data_type varchar(64);
    DECLARE id_column_type varchar(128);
    DECLARE id_extra varchar(255);
    DECLARE id_comment text;
    DECLARE failure_message varchar(128);
    DECLARE tables_cursor CURSOR FOR
        SELECT migration.table_name, migration.old_column FROM hk_entity_id_migration migration;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = true;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        SET FOREIGN_KEY_CHECKS = saved_fk_checks;
        RESIGNAL;
    END;

    SET saved_fk_checks = @@FOREIGN_KEY_CHECKS;
    SET FOREIGN_KEY_CHECKS = 0;
    OPEN tables_cursor;
    migration_loop: LOOP
        FETCH tables_cursor INTO current_table, old_column;
        IF finished THEN
            LEAVE migration_loop;
        END IF;
        SELECT COUNT(*) INTO table_count FROM information_schema.tables
        WHERE table_schema = target_schema AND table_name = current_table AND table_type = 'BASE TABLE';
        IF table_count = 0 THEN
            ITERATE migration_loop;
        END IF;
        SELECT COUNT(*) INTO old_count FROM information_schema.columns
        WHERE table_schema = target_schema AND table_name = current_table AND column_name = old_column;
        SELECT COUNT(*) INTO id_count FROM information_schema.columns
        WHERE table_schema = target_schema AND table_name = current_table AND column_name = 'id';
        IF old_column <> 'id' AND old_count > 0 THEN
            IF id_count > 0 THEN
                SET failure_message = CONCAT('同时存在旧主键和 id，请检查：', target_schema, '.', current_table);
                SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = failure_message;
            END IF;
            SET @hk_id_sql = CONCAT('ALTER TABLE ', CHAR(96), target_schema, CHAR(96), '.', CHAR(96), current_table,
                CHAR(96), ' RENAME COLUMN ', CHAR(96), old_column, CHAR(96), ' TO id');
            PREPARE hk_id_statement FROM @hk_id_sql;
            EXECUTE hk_id_statement;
            DEALLOCATE PREPARE hk_id_statement;
            SET id_count = 1;
        END IF;
        SELECT COUNT(*) INTO primary_count FROM information_schema.key_column_usage
        WHERE table_schema = target_schema AND table_name = current_table AND constraint_name = 'PRIMARY';
        IF id_count <> 1 OR primary_count <> 1 OR NOT EXISTS (
            SELECT 1 FROM information_schema.key_column_usage
            WHERE table_schema = target_schema AND table_name = current_table
                AND constraint_name = 'PRIMARY' AND column_name = 'id') THEN
            SET failure_message = CONCAT('表的主键结构不符合升级条件：', target_schema, '.', current_table);
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = failure_message;
        END IF;
        SELECT MAX(data_type), MAX(column_type), MAX(extra), MAX(column_comment)
        INTO id_data_type, id_column_type, id_extra, id_comment FROM information_schema.columns
        WHERE table_schema = target_schema AND table_name = current_table AND column_name = 'id';
        IF id_data_type <> 'bigint' OR id_extra NOT LIKE '%auto_increment%' THEN
            SET @hk_id_sql = CONCAT('ALTER TABLE ', CHAR(96), target_schema, CHAR(96), '.', CHAR(96), current_table,
                CHAR(96), ' MODIFY COLUMN id bigint', IF(id_column_type LIKE '%unsigned%', ' unsigned', ''),
                ' NOT NULL AUTO_INCREMENT COMMENT ', QUOTE(COALESCE(id_comment, '统一主键')));
            PREPARE hk_id_statement FROM @hk_id_sql;
            EXECUTE hk_id_statement;
            DEALLOCATE PREPARE hk_id_statement;
        END IF;
    END LOOP;
    CLOSE tables_cursor;

    -- 调度锁保留 lock_name 唯一业务键，以新增 id 作为技术主键。
    IF EXISTS (SELECT 1 FROM information_schema.tables
        WHERE table_schema = target_schema AND table_name = 'job_lock') AND NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = target_schema AND table_name = 'job_lock' AND column_name = 'id') THEN
        SET @hk_id_sql = CONCAT('ALTER TABLE ', CHAR(96), target_schema, CHAR(96), '.job_lock DROP PRIMARY KEY, ',
            'ADD COLUMN id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY FIRST, ',
            'ADD UNIQUE KEY uk_lock_name (lock_name)');
        PREPARE hk_id_statement FROM @hk_id_sql;
        EXECUTE hk_id_statement;
        DEALLOCATE PREPARE hk_id_statement;
    END IF;
    SET FOREIGN_KEY_CHECKS = saved_fk_checks;
END$$
DELIMITER ;

CALL migrate_entity_ids('hk');
CALL migrate_entity_ids('hk-basic');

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

-- 同步其他历史主键列元数据。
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

DROP PROCEDURE migrate_entity_ids;
DROP TEMPORARY TABLE hk_entity_id_migration;
