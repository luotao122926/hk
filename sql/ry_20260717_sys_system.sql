-- ----------------------------
-- 1、系统表
-- ----------------------------
drop table if exists sys_system;
create table sys_system (
    system_id   bigint(20) not null auto_increment comment '系统ID',
    system_code varchar(64) not null comment '系统编码',
    system_name varchar(100) not null comment '系统名称',
    icon        varchar(100) default '' comment '系统图标',
    path        varchar(255) default '' comment '路由路径',
    order_num   int(4) not null default 0 comment '显示顺序',
    status      char(1) not null default '0' comment '系统状态（0正常 1停用）',
    create_by   varchar(64) default '' comment '创建者',
    create_time datetime comment '创建时间',
    update_by   varchar(64) default '' comment '更新者',
    update_time datetime comment '更新时间',
    remark      varchar(500) default null comment '备注',
    primary key (system_id),
    unique key uk_sys_system_code (system_code),
    unique key uk_sys_system_name (system_name)
) engine=innodb auto_increment=100 comment='系统信息表';

-- ----------------------------
-- 2、角色和系统关联表
-- ----------------------------
drop table if exists sys_role_system;
create table sys_role_system (
    role_id   bigint(20) not null comment '角色ID',
    system_id bigint(20) not null comment '系统ID',
    primary key (role_id, system_id)
) engine=innodb comment='角色和系统关联表';
