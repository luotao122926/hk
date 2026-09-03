/*
 * 删除文件操作日志中已废弃的操作人员字段。
 * 已存在的数据库执行一次，首次建表使用 sys_file_operation_log.sql。
 */
ALTER TABLE sys_file_operation_log
    DROP COLUMN IF EXISTS oper_name;
