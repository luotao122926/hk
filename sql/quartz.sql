DROP TABLE IF EXISTS QRTZ_FIRED_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_PAUSED_TRIGGER_GRPS;
DROP TABLE IF EXISTS QRTZ_SCHEDULER_STATE;
DROP TABLE IF EXISTS QRTZ_LOCKS;
DROP TABLE IF EXISTS QRTZ_SIMPLE_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_SIMPROP_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_CRON_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_BLOB_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_TRIGGERS;
DROP TABLE IF EXISTS QRTZ_JOB_DETAILS;
DROP TABLE IF EXISTS QRTZ_CALENDARS;

create table QRTZ_JOB_DETAILS
(
    sched_name        varchar(120) not null comment '调度名称',
    job_name          varchar(200) not null comment '任务名称',
    job_group         varchar(200) not null comment '任务组名',
    description       varchar(250) null comment '相关介绍',
    job_class_name    varchar(250) not null comment '执行任务类名称',
    is_durable        varchar(1)   not null comment '是否持久化',
    is_nonconcurrent  varchar(1)   not null comment '是否并发',
    is_update_data    varchar(1)   not null comment '是否更新数据',
    requests_recovery varchar(1)   not null comment '是否接受恢复执行',
    job_data          blob null comment '存放持久化 job 对象',
    primary key (sched_name, job_name, job_group)
) engine=innodb comment = '任务详情信息表';

create table QRTZ_TRIGGERS
(
    sched_name     varchar(120) not null comment '调度名称',
    trigger_name   varchar(200) not null comment '触发器名称',
    trigger_group  varchar(200) not null comment '触发器组名',
    job_name       varchar(200) not null comment 'QRTZ_JOB_DETAILS 表 job_name 外键',
    job_group      varchar(200) not null comment 'QRTZ_JOB_DETAILS 表 job_group 外键',
    description    varchar(250) null comment '相关介绍',
    next_fire_time bigint(13) null comment '下次触发时间',
    prev_fire_time bigint(13) null comment '上次触发时间',
    priority       integer null comment '优先级',
    trigger_state  varchar(16)  not null comment '触发器状态',
    trigger_type   varchar(8)   not null comment '触发器类型',
    start_time     bigint(13) not null comment '开始时间',
    end_time       bigint(13) null comment '结束时间',
    calendar_name  varchar(200) null comment '日历名称',
    misfire_instr  smallint(2) null comment '补偿执行策略',
    job_data       blob null comment '存放持久化 job 对象',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, job_name, job_group) references QRTZ_JOB_DETAILS (sched_name, job_name, job_group)
) engine=innodb comment = '触发器详情信息表';

create table QRTZ_SIMPLE_TRIGGERS
(
    sched_name      varchar(120) not null comment '调度名称',
    trigger_name    varchar(200) not null comment '触发器名称',
    trigger_group   varchar(200) not null comment '触发器组名',
    repeat_count    bigint(7) not null comment '重复次数',
    repeat_interval bigint(12) not null comment '重复间隔',
    times_triggered bigint(10) not null comment '已触发次数',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS (sched_name, trigger_name, trigger_group)
) engine=innodb comment = '简单触发器信息表';

create table QRTZ_CRON_TRIGGERS
(
    sched_name      varchar(120) not null comment '调度名称',
    trigger_name    varchar(200) not null comment '触发器名称',
    trigger_group   varchar(200) not null comment '触发器组名',
    cron_expression varchar(200) not null comment 'Cron 表达式',
    time_zone_id    varchar(80) null comment '时区',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS (sched_name, trigger_name, trigger_group)
) engine=innodb comment = 'Cron 触发器表';

create table QRTZ_BLOB_TRIGGERS
(
    sched_name    varchar(120) not null comment '调度名称',
    trigger_name  varchar(200) not null comment '触发器名称',
    trigger_group varchar(200) not null comment '触发器组名',
    blob_data     blob null comment '存放持久化 Trigger 对象',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS (sched_name, trigger_name, trigger_group)
) engine=innodb comment = 'Blob 触发器表';

create table QRTZ_CALENDARS
(
    sched_name    varchar(120) not null comment '调度名称',
    calendar_name varchar(200) not null comment '日历名称',
    calendar      blob         not null comment '存放持久化 Calendar 对象',
    primary key (sched_name, calendar_name)
) engine=innodb comment = '日历信息表';

create table QRTZ_PAUSED_TRIGGER_GRPS
(
    sched_name    varchar(120) not null comment '调度名称',
    trigger_group varchar(200) not null comment '触发器组名',
    primary key (sched_name, trigger_group)
) engine=innodb comment = '暂停的触发器组表';

create table QRTZ_FIRED_TRIGGERS
(
    sched_name        varchar(120) not null comment '调度名称',
    entry_id          varchar(95)  not null comment '调度器实例 ID',
    trigger_name      varchar(200) not null comment '触发器名称',
    trigger_group     varchar(200) not null comment '触发器组名',
    instance_name     varchar(200) not null comment '调度器实例名',
    fired_time        bigint(13) not null comment '触发时间',
    sched_time        bigint(13) not null comment '计划时间',
    priority          integer      not null comment '优先级',
    state             varchar(16)  not null comment '状态',
    job_name          varchar(200) null comment '任务名称',
    job_group         varchar(200) null comment '任务组名',
    is_nonconcurrent  varchar(1) null comment '是否并发',
    requests_recovery varchar(1) null comment '是否接受恢复执行',
    primary key (sched_name, entry_id)
) engine=innodb comment = '已触发触发器表';

create table QRTZ_SCHEDULER_STATE
(
    sched_name        varchar(120) not null comment '调度名称',
    instance_name     varchar(200) not null comment '实例名称',
    last_checkin_time bigint(13) not null comment '上次检查时间',
    checkin_interval  bigint(13) not null comment '检查间隔',
    primary key (sched_name, instance_name)
) engine=innodb comment = '调度器状态表';

create table QRTZ_LOCKS
(
    sched_name varchar(120) not null comment '调度名称',
    lock_name  varchar(40)  not null comment '锁名称',
    primary key (sched_name, lock_name)
) engine=innodb comment = '锁信息表';

create table QRTZ_SIMPROP_TRIGGERS
(
    sched_name    varchar(120) not null comment '调度名称',
    trigger_name  varchar(200) not null comment '触发器名称',
    trigger_group varchar(200) not null comment '触发器组名',
    str_prop_1    varchar(512) null comment '字符串参数1',
    str_prop_2    varchar(512) null comment '字符串参数2',
    str_prop_3    varchar(512) null comment '字符串参数3',
    int_prop_1    int null comment '整型参数1',
    int_prop_2    int null comment '整型参数2',
    long_prop_1   bigint null comment '长整型参数1',
    long_prop_2   bigint null comment '长整型参数2',
    dec_prop_1    numeric(13, 4) null comment '小数参数1',
    dec_prop_2    numeric(13, 4) null comment '小数参数2',
    bool_prop_1   varchar(1) null comment '布尔参数1',
    bool_prop_2   varchar(1) null comment '布尔参数2',
    primary key (sched_name, trigger_name, trigger_group),
    foreign key (sched_name, trigger_name, trigger_group) references QRTZ_TRIGGERS (sched_name, trigger_name, trigger_group)
) engine=innodb comment = '同步机制行锁表';

commit;
