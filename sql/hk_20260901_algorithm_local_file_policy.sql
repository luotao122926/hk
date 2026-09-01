/**
 * 将算法本地结果删除开关升级为可扩展的清理策略。
 */
ALTER TABLE algorithm_execution_config
    ADD COLUMN IF NOT EXISTS local_file_policy VARCHAR(32) NOT NULL DEFAULT 'DELETE'
        COMMENT '本地文件策略：DELETE、KEEP、KEEP_ON_FAILURE'
        AFTER notify_enabled;

SET @has_delete_local_result = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'algorithm_execution_config'
      AND column_name = 'delete_local_result'
);

SET @migrate_local_file_policy_sql = IF(
    @has_delete_local_result > 0,
    'UPDATE algorithm_execution_config SET local_file_policy = CASE WHEN delete_local_result = 0 THEN ''KEEP'' ELSE ''DELETE'' END',
    'SELECT 1'
);

PREPARE migrate_local_file_policy_statement FROM @migrate_local_file_policy_sql;
EXECUTE migrate_local_file_policy_statement;
DEALLOCATE PREPARE migrate_local_file_policy_statement;

ALTER TABLE algorithm_execution_config
    DROP COLUMN IF EXISTS delete_local_result;
