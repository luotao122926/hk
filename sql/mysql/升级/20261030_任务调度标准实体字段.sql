-- 为调度实体补齐 BaseEntity 映射字段。
-- 适用于 MySQL 8，重复执行时跳过已存在的列。
SET NAMES utf8mb4;
USE hk;

DROP TEMPORARY TABLE IF EXISTS `hk_job_entity_columns`;
CREATE TEMPORARY TABLE `hk_job_entity_columns`
(
    `table_name` varchar(64) NOT NULL,
    `column_name` varchar(64) NOT NULL,
    `column_definition` varchar(500) NOT NULL,
    PRIMARY KEY (`table_name`, `column_name`)
);

INSERT INTO `hk_job_entity_columns` (`table_name`, `column_name`, `column_definition`) VALUES
    ('job_group', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_group', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_group', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_group', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_group', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_info', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_info', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_info', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_info', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_info', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_log', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_log', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_log', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_log', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_log', 'update_time', 'DATETIME DEFAULT NULL COMMENT ''更新时间'''),
    ('job_log', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_logglue', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_logglue', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_logglue', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_logglue', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_logglue', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_log_report', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_log_report', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_log_report', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_log_report', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_log_report', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_registry', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_registry', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_registry', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_registry', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_registry', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注'''),
    ('job_lock', 'status', 'VARCHAR(20) DEFAULT NULL COMMENT ''业务状态编码'''),
    ('job_lock', 'create_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''创建者'''),
    ('job_lock', 'create_time', 'DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间'''),
    ('job_lock', 'update_by', 'VARCHAR(64) DEFAULT '''' COMMENT ''更新者'''),
    ('job_lock', 'update_time', 'DATETIME DEFAULT NULL COMMENT ''更新时间'''),
    ('job_lock', 'remark', 'VARCHAR(500) DEFAULT NULL COMMENT ''备注''');

DROP PROCEDURE IF EXISTS `migrate_job_base_columns_20261030`;
DELIMITER $$
CREATE PROCEDURE `migrate_job_base_columns_20261030`()
BEGIN
    DECLARE finished boolean DEFAULT false;
    DECLARE current_table varchar(64);
    DECLARE current_column varchar(64);
    DECLARE current_definition varchar(500);
    DECLARE existing_count int DEFAULT 0;
    DECLARE columns_cursor CURSOR FOR
        SELECT `table_name`, `column_name`, `column_definition`
        FROM `hk_job_entity_columns`;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = true;

    OPEN columns_cursor;
    migration_loop: LOOP
        FETCH columns_cursor INTO current_table, current_column, current_definition;
        IF finished THEN
            LEAVE migration_loop;
        END IF;

        SELECT COUNT(*)
        INTO existing_count
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = current_table
          AND column_name = current_column;

        IF existing_count = 0 THEN
            SET @hk_job_migration_sql = CONCAT(
                    'ALTER TABLE `', current_table, '` ADD COLUMN `', current_column, '` ', current_definition);
            PREPARE hk_job_migration_statement FROM @hk_job_migration_sql;
            EXECUTE hk_job_migration_statement;
            DEALLOCATE PREPARE hk_job_migration_statement;
        END IF;
    END LOOP;
    CLOSE columns_cursor;
END$$
DELIMITER ;

CALL `migrate_job_base_columns_20261030`();
DROP PROCEDURE `migrate_job_base_columns_20261030`;
DROP TEMPORARY TABLE `hk_job_entity_columns`;

DROP PROCEDURE IF EXISTS `migrate_job_add_time_to_create_time_20261030`;
DELIMITER $$
CREATE PROCEDURE `migrate_job_add_time_to_create_time_20261030`()
BEGIN
    DECLARE finished boolean DEFAULT false;
    DECLARE current_table varchar(64);
    DECLARE legacy_count int DEFAULT 0;
    DECLARE columns_cursor CURSOR FOR
        SELECT `table_name`
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND column_name = 'add_time'
          AND table_name IN ('job_info', 'job_logglue');
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET finished = true;

    OPEN columns_cursor;
    migration_loop: LOOP
        FETCH columns_cursor INTO current_table;
        IF finished THEN
            LEAVE migration_loop;
        END IF;

        SELECT COUNT(*)
        INTO legacy_count
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = current_table
          AND column_name = 'create_time';

        IF legacy_count > 0 THEN
            SET @hk_job_migration_sql = CONCAT(
                    'UPDATE `', current_table, '` SET `create_time` = `add_time` WHERE `add_time` IS NOT NULL');
            PREPARE hk_job_migration_statement FROM @hk_job_migration_sql;
            EXECUTE hk_job_migration_statement;
            DEALLOCATE PREPARE hk_job_migration_statement;
        END IF;

        SET @hk_job_migration_sql = CONCAT('ALTER TABLE `', current_table, '` DROP COLUMN `add_time`');
        PREPARE hk_job_migration_statement FROM @hk_job_migration_sql;
        EXECUTE hk_job_migration_statement;
        DEALLOCATE PREPARE hk_job_migration_statement;
    END LOOP;
    CLOSE columns_cursor;
END$$
DELIMITER ;

CALL `migrate_job_add_time_to_create_time_20261030`();
DROP PROCEDURE `migrate_job_add_time_to_create_time_20261030`;
