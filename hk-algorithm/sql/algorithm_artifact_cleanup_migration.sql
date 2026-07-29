-- 执行前请备份 algorithm_execution_artifact 和 algorithm_execution_log 表。
drop table if exists algorithm_execution_artifact;

alter table algorithm_execution_log
    drop column input_artifact_id,
    drop column output_artifact_id,
    drop column status_artifact_id,
    drop column log_artifact_id;
