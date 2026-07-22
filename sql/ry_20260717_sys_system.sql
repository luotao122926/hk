-- ----------------------------
-- 1、系统表
-- ----------------------------
drop table if exists sys_system;
create table sys_system
(
    system_id   bigint(20) not null auto_increment comment '系统ID',
    system_code varchar(64)  not null comment '系统编码',
    system_name varchar(100) not null comment '系统名称',
    icon        varchar(100)          default '' comment '系统图标',
    path        varchar(255)          default '' comment '路由路径',
    order_num   int(4) not null default 0 comment '显示顺序',
    status      char(1)      not null default '0' comment '系统状态（0正常 1停用）',
    create_by   varchar(64)           default '' comment '创建者',
    create_time datetime comment '创建时间',
    update_by   varchar(64)           default '' comment '更新者',
    update_time datetime comment '更新时间',
    remark      varchar(500)          default null comment '备注',
    primary key (system_id),
    unique key uk_sys_system_code (system_code),
    unique key uk_sys_system_name (system_name)
) engine=innodb auto_increment=100 comment='系统信息表';

insert into sys_system (system_id, system_code, system_name, icon, path, order_num, status, create_by, create_time,
                        remark)
values (100, 'system', '系统管理', 'system', '/system', 0, '0', 'system', sysdate(), '现有菜单默认所属系统');

insert into sys_system (system_code, system_name, order_num, status, create_by, create_time, update_by, update_time)
values ('IBP', 'IBP', 1, '0', 'system', sysdate(), 'system', sysdate()),
       ('MP', 'MP', 2, '0', 'system', sysdate(), 'system', sysdate()),
       ('MRP', 'MRP', 3, '0', 'system', sysdate(), 'system', sysdate()),
       ('SC', 'SC', 4, '0', 'system', sysdate(), 'system', sysdate());

-- ----------------------------
-- 2、角色和系统关联表
-- ----------------------------
drop table if exists sys_role_system;
create table sys_role_system
(
    role_id   bigint(20) not null comment '角色ID',
    system_id bigint(20) not null comment '系统ID',
    primary key (role_id, system_id)
) engine=innodb comment='角色和系统关联表';

insert into sys_role_system (role_id, system_id)
select role_id, 100
from sys_role
where del_flag = '0';

-- ----------------------------
-- 3、系统和菜单关联表
-- ----------------------------
drop table if exists sys_system_menu;
create table sys_system_menu
(
    system_id bigint(20) not null comment '系统ID',
    menu_id   bigint(20) not null comment '菜单ID',
    primary key (system_id, menu_id),
    key       idx_sys_system_menu_menu (menu_id)
) engine=innodb comment='系统和菜单关联表';

insert into sys_system_menu (system_id, menu_id)
select 100, menu_id
from sys_menu
where menu_type in ('M', 'C');
