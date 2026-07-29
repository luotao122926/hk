-- 执行前请备份算法执行日志表和容量槽表，停止算法任务提交与调度，并确认不存在运行中或收口中的任务。
alter table algorithm_execution_log
    drop column claim_token;

alter table algorithm_execution_slot
    drop index idx_algorithm_slot_execution,
    drop column claim_token,
    add key idx_algorithm_slot_execution (execution_id, worker_id);
