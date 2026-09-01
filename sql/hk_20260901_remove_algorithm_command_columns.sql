/**
 * 删除算法执行配置中的操作系统命令字段。
 */
ALTER TABLE algorithm_execution_config
    DROP COLUMN IF EXISTS windows_command,
    DROP COLUMN IF EXISTS linux_command;
