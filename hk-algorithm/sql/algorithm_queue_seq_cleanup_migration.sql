-- 执行前请备份 algorithm_execution_log 表，并确认应用已经切换为 execution_id 排队。
alter table algorithm_execution_log
    drop index uk_algorithm_execution_business_seq,
    drop index idx_algorithm_execution_business_status,
    drop column queue_seq,
    add key idx_algorithm_execution_business_status (business_type, execution_status, execution_id);
