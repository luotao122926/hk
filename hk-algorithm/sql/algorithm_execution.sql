-- 算法执行配置按业务类型和输入类型定位具体运行参数。
create table if not exists algorithm_execution_config
(
    config_id
    bigint
    not
    null
    comment
    '配置主键',
    business_type
    varchar
(
    64
) not null comment '算法业务类型',
    input_type varchar
(
    16
) not null comment '算法输入类型：JSON、FILE',
    algorithm_code varchar
(
    64
) not null comment '算法编码',
    algorithm_root varchar
(
    500
) not null comment '算法执行根目录',
    file_storage_type varchar
(
    32
) not null comment '算法文件存储类型',
    timeout_seconds bigint not null default 3600 comment '单次运行最大持续秒数',
    message_channel varchar
(
    32
) not null comment '算法内部事件消息通道',
    message_send_type varchar
(
    64
) null comment '次级消息发送类型',
    notify_enabled tinyint
(
    1
) not null default 0 comment '是否写入系统提示消息',
    local_file_policy varchar
(
    32
) not null default 'DELETE' comment '本地文件策略：DELETE、KEEP、KEEP_ON_FAILURE',
    result_upload_enabled tinyint
(
    1
) not null default 1 comment '是否将最终算法结果上传到文件服务器',
    message_prompt_type varchar
(
    32
) not null default 'AUTO' comment '系统消息提示类型',
    status char
(
    1
) not null default '0' comment '配置状态：0启用、1停用',
    create_by varchar
(
    64
) null comment '创建者',
    create_time datetime null comment '创建时间',
    update_by varchar
(
    64
) null comment '更新者',
    update_time datetime null comment '更新时间',
    remark varchar
(
    500
) null comment '备注',
    primary key
(
    config_id
),
    unique key uk_algorithm_execution_business_input
(
    business_type,
    input_type
)
    ) engine=innodb default charset=utf8mb4 comment='算法执行配置';

-- 算法执行日志是执行生命周期的唯一事实源。
create table if not exists algorithm_execution_log
(
    execution_id
    bigint
    not
    null
    comment
    '执行日志主键',
    config_id
    bigint
    null
    comment
    '本次执行选中的算法配置主键',
    algorithm_code
    varchar
(
    64
) not null comment '算法编码',
    business_type varchar
(
    64
) not null comment '业务类型',
    input_type varchar
(
    16
) not null comment '算法输入类型：JSON、FILE',
    file_storage_type varchar
(
    32
) not null comment '本次执行使用的文件存储类型',
    execution_status varchar
(
    32
) not null comment '执行生命周期状态',
    progress int null comment '执行进度',
    worker_id varchar
(
    128
) null comment '执行节点标识',
    pid bigint null comment '算法进程标识',
    lease_expire_time datetime null comment '执行租约到期时间',
    heartbeat_time datetime null comment '最近监控心跳时间',
    start_time datetime null comment '进程启动时间',
    complete_time datetime null comment '执行完成时间',
    timeout_seconds bigint not null comment '最大执行秒数',
    archive_file_key varchar
(
    500
) null comment '最终执行归档文件标识',
    error_message varchar
(
    2000
) null comment '执行异常或结果说明',
    create_by varchar
(
    64
) null comment '创建者',
    create_time datetime null comment '创建时间',
    update_by varchar
(
    64
) null comment '更新者',
    update_time datetime null comment '更新时间',
    remark varchar
(
    500
) null comment '备注',
    primary key
(
    execution_id
),
    key idx_algorithm_execution_business_status
(
    business_type,
    execution_status,
    execution_id
),
    key idx_algorithm_execution_worker_status
(
    worker_id,
    execution_status
),
    key idx_algorithm_execution_lease
(
    execution_status,
    lease_expire_time
)
    ) engine=innodb default charset=utf8mb4 comment='算法执行日志';
