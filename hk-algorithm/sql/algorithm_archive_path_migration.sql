-- 执行前请确认应用已经切换为按执行日志中的归档文件标识下载。
alter table algorithm_execution_log
    add column file_storage_type varchar(32) null comment '本次执行使用的文件存储类型' after input_type;

update algorithm_execution_log l
    left join algorithm_execution_config c
on c.config_id = l.config_id
    set l.file_storage_type = coalesce (c.file_storage_type, 'MINIO')
where l.file_storage_type is null;

alter table algorithm_execution_log
    modify column file_storage_type varchar (32) not null comment '本次执行使用的文件存储类型';

alter table algorithm_execution_log
    add column archive_file_key varchar(500) null comment '最终执行归档文件标识' after timeout_seconds;

update algorithm_execution_log
set archive_file_key = concat('algorithm/', business_type, '/', execution_id, '/execution.zip')
where execution_status in ('SUCCESS', 'FAILED', 'CANCELLED', 'TIMEOUT', 'ABNORMAL')
  and archive_file_key is null;

alter table algorithm_execution_log
drop
column version;
