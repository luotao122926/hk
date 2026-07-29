-- 停止算法任务调度并确认不存在运行中的算法进程后执行。
alter table algorithm_execution_log
    drop column slot_id;

drop table if exists algorithm_execution_slot;
