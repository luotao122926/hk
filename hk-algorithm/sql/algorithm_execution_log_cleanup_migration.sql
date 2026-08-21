-- 执行前请备份 algorithm_execution_log 表，并确认不存在依赖待删除列的自定义 SQL。
alter table algorithm_execution_log
drop index uk_algorithm_execution_request,
drop index uk_algorithm_execution_lane_seq,
drop index idx_algorithm_execution_lane_status,
drop
column request_id,
    drop
column algorithm_version,
    drop
column business_id,
    drop
column lane_key,
    drop
column algorithm_result_code,
    drop
column raw_status_code,
    drop
column last_status_sequence,
    drop
column invocation_mode,
    drop
column dispatch_mode,
    drop
column completion_modes,
    drop
column callback_code,
    drop
column notify_enabled,
    drop
column message_prompt_type,
    drop
column status_local_path,
    drop
column output_local_path,
    drop
column log_local_path,
    add key idx_algorithm_execution_business_status (business_type, execution_status, execution_id);
