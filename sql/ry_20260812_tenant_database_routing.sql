-- 权限库租户目录、业务数据源配置及角色租户授权。
create table if not exists sys_data_source_config
(
    id                                bigint       not null auto_increment comment '配置主键',
    tenant_id                         varchar(20)  not null default '000000' comment '历史租户编号，保留兼容',
    system                            varchar(100)          default null comment '业务系统编码',
    data_source_key                   varchar(64)  not null comment '动态数据源键',
    database_type                     varchar(20)  not null comment '数据库类型',
    url                               varchar(500) not null comment 'JDBC连接地址',
    username                          varchar(100) not null comment '数据库用户名',
    password                          varchar(255) not null comment '数据库密码',
    driver_class_name                 varchar(255) not null comment 'JDBC驱动类名',
    initial_size                      int                   default 1 comment '初始化连接数',
    min_idle                          int                   default 1 comment '最小空闲连接数',
    max_active                        int                   default 20 comment '最大活动连接数',
    max_wait                          int                   default 60000 comment '获取连接最大等待时间',
    connect_timeout                   int                   default 30000 comment '建立连接超时时间',
    socket_timeout                    int                   default 60000 comment '读取超时时间',
    validation_query                  varchar(255)          default null comment '连接校验SQL',
    test_while_idle                   char(1)               default '1' comment '空闲时是否校验连接',
    test_on_borrow                    char(1)               default '0' comment '获取连接时是否校验连接',
    test_on_return                    char(1)               default '0' comment '归还连接时是否校验连接',
    keep_alive                        char(1)               default '1' comment '是否保持连接存活',
    time_between_eviction_runs_millis bigint                default 60000 comment '空闲连接检测间隔',
    min_evictable_idle_time_millis    bigint                default 300000 comment '连接最小空闲时间',
    max_evictable_idle_time_millis    bigint                default 900000 comment '连接最大空闲时间',
    connect_properties                varchar(1000)         default null comment 'JDBC扩展连接属性',
    status                            char(1)      not null default '0' comment '状态（0正常 1停用）',
    create_by                         varchar(64)            default '',
    create_time                       datetime,
    update_by                         varchar(64)            default '',
    update_time                       datetime,
    remark                            varchar(500)           default null,
    primary key (id),
    unique key uk_sys_data_source_config_key (data_source_key),
    key idx_sys_data_source_config_status (status)
) engine=innodb comment='业务数据源配置表';

create table if not exists sys_tenant
(
    tenant_id             bigint       not null auto_increment comment '租户ID',
    tenant_code           varchar(64)  not null comment '租户编码',
    tenant_name           varchar(128) not null comment '租户名称',
    data_source_key       varchar(64)  not null comment '数据源键',
    order_num             int          not null default 0 comment '显示顺序',
    status                char(1)      not null default '0' comment '状态（0正常 1停用）',
    create_by             varchar(64)           default '',
    create_time           datetime,
    update_by             varchar(64)           default '',
    update_time           datetime,
    remark                varchar(500)          default null,
    primary key (tenant_id),
    unique key uk_sys_tenant_code (tenant_code),
    unique key uk_sys_tenant_datasource (data_source_key),
    key idx_sys_tenant_status_sort (status, order_num)
) engine=innodb comment='租户目录表';

create table if not exists sys_role_tenant
(
    role_id   bigint not null comment '角色ID',
    tenant_id bigint not null comment '租户ID',
    primary key (role_id, tenant_id),
    key idx_sys_role_tenant_tenant (tenant_id)
) engine=innodb comment='角色和租户关联表';
