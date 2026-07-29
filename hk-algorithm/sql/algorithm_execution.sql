-- 算法执行日志是执行生命周期的唯一事实源。
create table if not exists algorithm_execution_log (
    execution_id bigint not null comment '执行日志主键',
    algorithm_code varchar(64) not null comment '算法编码',
    business_type varchar(64) not null comment '业务类型',
    execution_status varchar(32) not null comment '执行生命周期状态',
    progress int null comment '执行进度',
    worker_id varchar(128) null comment '执行节点标识',
    pid bigint null comment '算法进程标识',
    slot_id bigint null comment '容量槽主键',
    lease_expire_time datetime null comment '执行租约到期时间',
    heartbeat_time datetime null comment '最近监控心跳时间',
    start_time datetime null comment '进程启动时间',
    complete_time datetime null comment '执行完成时间',
    timeout_seconds bigint not null comment '最大执行秒数',
    version int not null default 0 comment '乐观锁版本号',
    error_message varchar(2000) null comment '执行异常或结果说明',
    create_by varchar(64) null comment '创建者',
    create_time datetime null comment '创建时间',
    update_by varchar(64) null comment '更新者',
    update_time datetime null comment '更新时间',
    remark varchar(500) null comment '备注',
    primary key (execution_id),
    key idx_algorithm_execution_business_status (business_type, execution_status, execution_id),
    key idx_algorithm_execution_worker_status (worker_id, execution_status),
    key idx_algorithm_execution_lease (execution_status, lease_expire_time)
) engine=innodb default charset=utf8mb4 comment='算法执行日志';

create table if not exists algorithm_execution_slot (
    slot_id bigint not null auto_increment comment '容量槽主键',
    slot_no int not null comment '容量槽顺序编号',
    slot_status varchar(16) not null comment '容量槽状态',
    execution_id bigint null comment '占用槽的执行日志主键',
    worker_id varchar(128) null comment '占用槽的执行节点',
    lease_expire_time datetime null comment '容量槽租约到期时间',
    update_time datetime null comment '更新时间',
    primary key (slot_id),
    unique key uk_algorithm_slot_no (slot_no),
    key idx_algorithm_slot_status (slot_status, slot_no),
    key idx_algorithm_slot_execution (execution_id, worker_id)
) engine=innodb default charset=utf8mb4 comment='算法执行分布式容量槽';
