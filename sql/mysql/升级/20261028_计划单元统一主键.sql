-- 计划单元删除业务编号，关联字段改为引用默认主键。
-- 执行前备份 hk、hk-basic。先停止 basic-data/demand 写入，再执行。
-- 校验所有旧编号均可映射后才修改；旧主键不变，不通过字符串强转猜测关联。
USE hk;
DELIMITER $$
DROP PROCEDURE IF EXISTS hk.migrate_plan_unit_primary_key$$
CREATE PROCEDURE hk.migrate_plan_unit_primary_key(IN target_schema VARCHAR(64))
BEGIN
    DECLARE old_column_count INT DEFAULT 0;
    DECLARE table_count INT DEFAULT 0;
    DECLARE table_index INT DEFAULT 0;
    DECLARE target_table VARCHAR(64);
    DECLARE current_type VARCHAR(64);
    DECLARE record_column_count INT DEFAULT 0;
    DECLARE failure_message VARCHAR(128);
    DECLARE temporary_column_count INT DEFAULT 0;
    DECLARE index_definition TEXT;
    DECLARE index_drop_definition TEXT;
    SELECT COUNT(*) INTO old_column_count FROM information_schema.columns
    WHERE table_schema = target_schema AND table_name = 'plan_unit' AND column_name = 'plan_unit_id';
    IF old_column_count > 0 THEN
        IF EXISTS (SELECT 1 FROM hk.sys_data_scope_column d JOIN hk.sys_column c ON c.column_id=d.column_id
            JOIN hk.sys_page p ON p.page_id=c.page_id WHERE c.column_code='planUnitId'
            AND p.component<>'hk-basic-data/plan-units/index') THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '存在计划单元旧编号字段值权限，请先重新配置为主键值后迁移';
        END IF;
        -- 先完整校验，任一悬空引用均终止，禁止删除未匹配数据。
        WHILE table_index < 6 DO
            SET target_table = ELT(table_index + 1, 'plan_parameter', 'inventory_balance',
                'in_transit_inventory', 'wip_inventory', 'Sales_order', 'demand');
            SELECT COUNT(*), MAX(data_type) INTO table_count, current_type
            FROM information_schema.columns
            WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'plan_unit_id';
            IF table_count > 0 AND current_type <> 'bigint' THEN
                SET @migration_sql = CONCAT('SELECT COUNT(*) INTO @missing_units FROM `', target_schema, '`.`',
                    target_table, '` r LEFT JOIN `', target_schema,
                    '`.plan_unit u ON u.plan_unit_id = r.plan_unit_id WHERE u.id IS NULL');
                PREPARE migration_statement FROM @migration_sql;
                EXECUTE migration_statement;
                DEALLOCATE PREPARE migration_statement;
                IF @missing_units > 0 THEN
                    SET failure_message = CONCAT(target_schema, '.', target_table, ' 存在无法映射的计划单元编号');
                    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = failure_message;
                END IF;
                SELECT COUNT(*) INTO record_column_count FROM information_schema.columns
                WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'plan_unit_record_id';
                IF record_column_count > 0 THEN
                    SET @migration_sql = CONCAT('SELECT COUNT(*) INTO @mismatched_units FROM `', target_schema, '`.`',
                        target_table, '` r JOIN `', target_schema,
                        '`.plan_unit u ON u.plan_unit_id = r.plan_unit_id ',
                        'WHERE r.plan_unit_record_id IS NOT NULL AND r.plan_unit_record_id <> u.id');
                    PREPARE migration_statement FROM @migration_sql;
                    EXECUTE migration_statement;
                    DEALLOCATE PREPARE migration_statement;
                    IF @mismatched_units > 0 THEN
                        SET failure_message = CONCAT(target_schema, '.', target_table, ' 的计划单元双标识不一致');
                        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = failure_message;
                    END IF;
                END IF;
            END IF;
            SET table_index = table_index + 1;
        END WHILE;
        SET table_index = 0;
        WHILE table_index < 6 DO
            SET target_table = ELT(table_index + 1, 'plan_parameter', 'inventory_balance',
                'in_transit_inventory', 'wip_inventory', 'Sales_order', 'demand');
            SELECT COUNT(*), MAX(data_type) INTO table_count, current_type
            FROM information_schema.columns
            WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'plan_unit_id';
            IF table_count > 0 AND current_type <> 'bigint' THEN
                SELECT COUNT(*) INTO temporary_column_count FROM information_schema.columns
                WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'migrated_plan_unit_id';
                IF temporary_column_count = 0 THEN
                    SET @migration_sql = CONCAT('ALTER TABLE `', target_schema, '`.`', target_table,
                        '` ADD COLUMN migrated_plan_unit_id BIGINT NULL');
                    PREPARE migration_statement FROM @migration_sql;
                    EXECUTE migration_statement;
                    DEALLOCATE PREPARE migration_statement;
                END IF;
                SET @migration_sql = CONCAT('UPDATE `', target_schema, '`.`', target_table,
                    '` r JOIN `', target_schema,
                    '`.plan_unit u ON u.plan_unit_id = r.plan_unit_id SET r.migrated_plan_unit_id = u.id');
                PREPARE migration_statement FROM @migration_sql;
                EXECUTE migration_statement;
                DEALLOCATE PREPARE migration_statement;
                -- 单次切换字段与索引，避免旧编号恰为数值时更新过程中发生唯一键碰撞。
                SELECT GROUP_CONCAT(CONCAT('DROP INDEX `', index_name, '`, ') SEPARATOR '')
                INTO index_drop_definition FROM information_schema.statistics
                WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'plan_unit_id';
                SELECT GROUP_CONCAT(CONCAT(', ADD ', IF(non_unique = 0, 'UNIQUE ', ''),
                    'INDEX `', index_name, '` (', index_columns, ')') SEPARATOR '')
                INTO index_definition FROM (
                    SELECT s.index_name, MAX(s.non_unique) AS non_unique,
                        GROUP_CONCAT(CONCAT('`', s.column_name, '`',
                            IF(s.sub_part IS NULL OR s.column_name = 'plan_unit_id', '', CONCAT('(', s.sub_part, ')')),
                            IF(s.collation = 'D', ' DESC', '')) ORDER BY s.seq_in_index SEPARATOR ', ') AS index_columns
                    FROM information_schema.statistics s
                    WHERE s.table_schema = target_schema AND s.table_name = target_table
                        AND s.index_name IN (SELECT i.index_name FROM information_schema.statistics i
                            WHERE i.table_schema = target_schema AND i.table_name = target_table AND i.column_name = 'plan_unit_id')
                    GROUP BY s.index_name
                ) existing_indexes;
                SET @migration_sql = CONCAT('ALTER TABLE `', target_schema, '`.`', target_table,
                    '` ', COALESCE(index_drop_definition, ''),
                    'DROP COLUMN plan_unit_id, CHANGE COLUMN migrated_plan_unit_id plan_unit_id BIGINT NOT NULL COMMENT ''计划单元标识''',
                    COALESCE(index_definition, ''));
                PREPARE migration_statement FROM @migration_sql;
                EXECUTE migration_statement;
                DEALLOCATE PREPARE migration_statement;
            END IF;
            SELECT COUNT(*) INTO record_column_count FROM information_schema.columns
            WHERE table_schema = target_schema AND table_name = target_table AND column_name = 'plan_unit_record_id';
            IF record_column_count > 0 THEN
                SET @migration_sql = CONCAT('ALTER TABLE `', target_schema, '`.`', target_table,
                    '` DROP COLUMN plan_unit_record_id');
                PREPARE migration_statement FROM @migration_sql;
                EXECUTE migration_statement;
                DEALLOCATE PREPARE migration_statement;
            END IF;
            SET table_index = table_index + 1;
        END WHILE;
        SET @migration_sql = CONCAT('ALTER TABLE `', target_schema, '`.plan_unit DROP COLUMN plan_unit_id');
        PREPARE migration_statement FROM @migration_sql;
        EXECUTE migration_statement;
        DEALLOCATE PREPARE migration_statement;
    END IF;
END$$
CALL hk.migrate_plan_unit_primary_key('hk')$$
CALL hk.migrate_plan_unit_primary_key('hk-basic')$$
DROP PROCEDURE hk.migrate_plan_unit_primary_key$$
DELIMITER ;

-- 页面资源及列授权：计划单元自身不再展示/查询业务编号，关联字段使用名称下拉。
DELETE r FROM sys_role_column r JOIN sys_column c ON c.column_id=r.column_id
JOIN sys_page p ON p.page_id=c.page_id
WHERE p.component='hk-basic-data/plan-units/index' AND c.column_code='planUnitId';
DELETE d FROM sys_data_scope_column d JOIN sys_column c ON c.column_id=d.column_id
JOIN sys_page p ON p.page_id=c.page_id
WHERE p.component='hk-basic-data/plan-units/index' AND c.column_code='planUnitId';
DELETE c FROM sys_column c JOIN sys_page p ON p.page_id=c.page_id
WHERE p.component='hk-basic-data/plan-units/index' AND c.column_code='planUnitId';
UPDATE sys_column c JOIN sys_page p ON p.page_id=c.page_id
SET c.column_name='计划单元',c.data_type='API',c.data_source='/basic-data/planUnit/labelValueOptions',
    c.update_by='admin',c.update_time=NOW()
WHERE c.column_code='planUnitId' AND p.component IN (
'hk-basic-data/plan-parameters/index','hk-basic-data/inventory-balances/index',
'hk-basic-data/in-transit-inventories/index','hk-basic-data/wip-inventories/index',
'hk-demand/sales-orders/index','hk-demand/demands/index');
UPDATE sys_data_scope_column d JOIN sys_column c ON c.column_id=d.column_id
SET d.column_label=c.column_name,d.data_type=c.data_type,d.data_source=c.data_source
WHERE c.column_code='planUnitId' AND c.data_source='/basic-data/planUnit/labelValueOptions';
