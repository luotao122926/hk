-- 上下文资源权限，请在现有系统与菜单拆分迁移后执行。
alter table sys_page drop column menu_id;

create table sys_role_menu
(
    role_id   bigint(20) not null,
    system_id bigint(20) not null,
    menu_id   bigint(20) not null,
    primary key (role_id, system_id, menu_id),
    key       idx_sys_role_menu_system_menu (system_id, menu_id)
) engine=innodb comment='role system menu permission';

create table sys_role_page
(
    role_id   bigint(20) not null,
    system_id bigint(20) not null,
    menu_id   bigint(20) not null,
    page_id   bigint(20) not null,
    primary key (role_id, system_id, menu_id, page_id),
    key       idx_sys_role_page_scope (system_id, menu_id, page_id)
) engine=innodb comment='role system menu page permission';

create table sys_role_btn
(
    role_id   bigint(20) not null,
    system_id bigint(20) not null,
    menu_id   bigint(20) not null,
    page_id   bigint(20) not null,
    btn_id    bigint(20) not null,
    primary key (role_id, system_id, menu_id, page_id, btn_id),
    key       idx_sys_role_btn_scope (system_id, menu_id, page_id, btn_id)
) engine=innodb comment='role page button display permission';

create table if not exists sys_role_column
(
    role_id
    bigint
(
    20
) not null comment '角色标识',
    system_id bigint
(
    20
) not null comment '系统标识',
    menu_id bigint
(
    20
) not null comment '菜单标识',
    page_id bigint
(
    20
) not null comment '页面标识',
    column_id bigint
(
    20
) not null comment '页面列标识',
    primary key
(
    role_id,
    system_id,
    menu_id,
    page_id,
    column_id
),
    key idx_sys_role_column_scope
(
    system_id,
    menu_id,
    page_id,
    column_id
)
    ) engine=innodb comment='role page column display permission';

-- 根据旧版角色资源模型回填上下文数据。
insert
ignore into sys_role_menu(role_id, system_id, menu_id)
select distinct rm.role_id, sm.system_id, rm.menu_id
from sys_role_menu_legacy rm
         join sys_system_menu sm on sm.menu_id = rm.menu_id;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select distinct rp.role_id, mp.system_id, mp.menu_id, rp.page_id
from sys_role_page_legacy rp
         join sys_menu_page mp on mp.page_id = rp.page_id
         join sys_role_menu rm on rm.role_id = rp.role_id
    and rm.system_id = mp.system_id
    and rm.menu_id = mp.menu_id;

insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select distinct rb.role_id, rp.system_id, rp.menu_id, rp.page_id, rb.btn_id
from sys_role_btn_legacy rb
         join sys_role_page rp on rp.role_id = rb.role_id
         join sys_page_btn pb on pb.system_id = rp.system_id
    and pb.menu_id = rp.menu_id
    and pb.page_id = rp.page_id
    and pb.btn_id = rb.btn_id;

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select distinct rp.role_id, rp.system_id, rp.menu_id, rp.page_id, c.column_id
from sys_role_page rp
         join sys_column c on c.page_id = rp.page_id;

-- 旧版模型没有角色与列的关联关系，因此为已有页面授权分配当前页面绑定的全部列；
-- 迁移后管理员可以缩小授权范围，避免现有角色的列被静默隐藏。
