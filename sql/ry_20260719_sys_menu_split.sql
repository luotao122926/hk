-- sys_menu M/C/F split migration (MySQL 8+)
-- Keep original IDs so existing routes and audit references remain traceable.

set names utf8mb4;
set
foreign_key_checks = 0;
start transaction;

create table if not exists sys_page
(
    page_id
    bigint
(
    20
) not null auto_increment comment '页面ID',
    parent_id bigint
(
    20
) not null default 0 comment '父页面ID',
    page_name varchar
(
    50
) not null comment '页面名称',
    order_num int
(
    4
) not null default 0 comment '显示顺序',
    path varchar
(
    200
) not null default '' comment '路由地址',
    component varchar
(
    255
) default null comment '组件路径',
    `query` varchar
(
    255
) default null comment '路由参数',
    route_name varchar
(
    50
) not null default '' comment '路由名称',
    is_frame int
(
    1
) not null default 1 comment '是否外链（0是 1否）',
    is_cache int
(
    1
) not null default 0 comment '是否缓存（0缓存 1不缓存）',
    visible char
(
    1
) not null default '0' comment '显示状态（0显示 1隐藏）',
    status char
(
    1
) not null default '0' comment '页面状态（0正常 1停用）',
    perms varchar
(
    100
) default null comment '权限标识',
    icon varchar
(
    100
) not null default '#' comment '页面图标',
    create_by varchar
(
    64
) not null default '' comment '创建者',
    create_time datetime comment '创建时间',
    update_by varchar
(
    64
) not null default '' comment '更新者',
    update_time datetime comment '更新时间',
    remark varchar
(
    500
) default '' comment '备注',
    primary key
(
    page_id
),
    key idx_sys_page_parent
(
    parent_id
),
    key idx_sys_page_status
(
    status
)
    ) engine=innodb auto_increment=2000 comment='页面信息表';

create table if not exists sys_btn
(
    btn_id
    bigint
(
    20
) not null auto_increment comment '按钮ID',
    btn_name varchar
(
    50
) not null comment '按钮名称',
    perms varchar
(
    100
) not null default '' comment '权限标识',
    order_num int
(
    4
) not null default 0 comment '显示顺序',
    status char
(
    1
) not null default '0' comment '按钮状态（0正常 1停用）',
    create_by varchar
(
    64
) not null default '' comment '创建者',
    create_time datetime comment '创建时间',
    update_by varchar
(
    64
) not null default '' comment '更新者',
    update_time datetime comment '更新时间',
    remark varchar
(
    500
) default '' comment '备注',
    primary key
(
    btn_id
),
    unique key uk_sys_btn_perms
(
    perms
)
    ) engine=innodb auto_increment=2000 comment='按钮权限表';

create table if not exists sys_column
(
    column_id
    bigint
(
    20
) not null auto_increment comment '列ID',
    column_code varchar
(
    64
) not null comment '列编码',
    column_name varchar
(
    100
) not null comment '列名称',
    order_num int
(
    4
) not null default 0 comment '显示顺序',
    status char
(
    1
) not null default '0' comment '列状态（0正常 1停用）',
    create_by varchar
(
    64
) not null default '' comment '创建者',
    create_time datetime comment '创建时间',
    update_by varchar
(
    64
) not null default '' comment '更新者',
    update_time datetime comment '更新时间',
    remark varchar
(
    500
) default '' comment '备注',
    primary key
(
    column_id
),
    unique key uk_sys_column_code
(
    column_code
)
    ) engine=innodb auto_increment=100 comment='页面列定义表';

create table if not exists sys_menu_page
(
    system_id
    bigint
(
    20
) not null comment '系统ID',
    menu_id bigint
(
    20
) not null comment '菜单ID',
    page_id bigint
(
    20
) not null comment '页面ID',
    primary key
(
    system_id,
    menu_id,
    page_id
),
    key idx_sys_menu_page_page
(
    page_id
)
    ) engine=innodb comment='系统菜单和页面关联表';

create table if not exists sys_page_btn
(
    system_id
    bigint
(
    20
) not null comment '系统ID',
    menu_id bigint
(
    20
) not null comment '菜单ID',
    page_id bigint
(
    20
) not null comment '页面ID',
    btn_id bigint
(
    20
) not null comment '按钮ID',
    primary key
(
    system_id,
    menu_id,
    page_id,
    btn_id
),
    unique key uk_sys_page_btn_btn
(
    btn_id
),
    key idx_sys_page_btn_page
(
    page_id
)
    ) engine=innodb comment='系统页面和按钮关联表';

create table if not exists sys_page_column
(
    system_id
    bigint
(
    20
) not null comment '系统ID',
    page_id bigint
(
    20
) not null comment '页面ID',
    column_id bigint
(
    20
) not null comment '列ID',
    primary key
(
    system_id,
    page_id,
    column_id
),
    key idx_sys_page_column_column
(
    column_id
)
    ) engine=innodb comment='系统页面和列关联表';

insert
ignore into sys_page (
    page_id, parent_id, page_name, order_num, path, component, `query`, route_name,
    is_frame, is_cache, visible, status, perms, icon,
    create_by, create_time, update_by, update_time, remark
)
select c.menu_id,
       case when p.menu_type = 'C' then c.parent_id else 0 end,
       c.menu_name,
       c.order_num,
       c.path,
       c.component,
       c.`query`,
       c.route_name,
       c.is_frame,
       c.is_cache,
       c.visible,
       c.status,
       c.perms,
       c.icon,
       c.create_by,
       c.create_time,
       c.update_by,
       c.update_time,
       c.remark
from sys_menu c
         left join sys_menu p on p.menu_id = c.parent_id
where c.menu_type = 'C';

insert
ignore into sys_btn (
    btn_id, btn_name, perms, order_num, status,
    create_by, create_time, update_by, update_time, remark
)
select menu_id,
       menu_name,
       ifnull(perms, ''),
       order_num,
       status,
       create_by,
       create_time,
       update_by,
       update_time,
       remark
from sys_menu
where menu_type = 'F';

-- Resolve every page to its nearest directory. The old system-page relation
-- determines the system scope; nested pages retain their parent in sys_page.
insert
ignore into sys_menu_page (system_id, menu_id, page_id)
with recursive page_ancestor as (
    select c.menu_id as page_id, c.parent_id as ancestor_id, p.menu_type as ancestor_type
    from sys_menu c
    left join sys_menu p on p.menu_id = c.parent_id
    where c.menu_type = 'C'
    union all
    select pa.page_id, p.parent_id, pp.menu_type
    from page_ancestor pa
    join sys_menu p on p.menu_id = pa.ancestor_id and pa.ancestor_type = 'C'
    left join sys_menu pp on pp.menu_id = p.parent_id
)
select sp.system_id, pa.ancestor_id, pa.page_id
from page_ancestor pa
         join sys_menu m on m.menu_id = pa.ancestor_id and m.menu_type = 'M'
         join sys_system_menu sp on sp.menu_id = pa.page_id
         join sys_system_menu sm on sm.system_id = sp.system_id and sm.menu_id = pa.ancestor_id;

insert
ignore into sys_page_btn (system_id, menu_id, page_id, btn_id)
select mp.system_id, mp.menu_id, b.parent_id, b.menu_id
from sys_menu b
         join sys_menu p on p.menu_id = b.parent_id and p.menu_type = 'C'
         join sys_menu_page mp on mp.page_id = p.menu_id
where b.menu_type = 'F';

delete
sm
from sys_system_menu sm
join sys_menu m on m.menu_id = sm.menu_id
where m.menu_type in ('C', 'F');

delete
rm
from sys_role_menu rm
join sys_menu m on m.menu_id = rm.menu_id
where m.menu_type in ('C', 'F');

delete
from sys_menu
where menu_type in ('C', 'F');

-- Add the three management pages and their action permissions to the system
-- management system. IDs are generated by MySQL and relations resolve by perms.
insert into sys_page (parent_id, page_name, order_num, path, component, route_name, is_frame, is_cache,
                      visible, status, perms, icon, create_by, create_time, remark)
select 0,
       '页面管理',
       20,
       'pages',
       'hk-system/page/index',
       'SystemPages',
       1,
       0,
       '0',
       '0',
       'system:page:list',
       'tree-table',
       'system',
       sysdate(),
       '页面管理'
from dual
where not exists (select 1 from sys_page where perms = 'system:page:list');
insert into sys_page (parent_id, page_name, order_num, path, component, route_name, is_frame, is_cache,
                      visible, status, perms, icon, create_by, create_time, remark)
select 0,
       '按钮管理',
       21,
       'buttons',
       'hk-system/btn/index',
       'SystemButtons',
       1,
       0,
       '0',
       '0',
       'system:btn:list',
       'button',
       'system',
       sysdate(),
       '按钮管理'
from dual
where not exists (select 1 from sys_page where perms = 'system:btn:list');
insert into sys_page (parent_id, page_name, order_num, path, component, route_name, is_frame, is_cache,
                      visible, status, perms, icon, create_by, create_time, remark)
select 0,
       '列管理',
       22,
       'columns',
       'hk-system/column/index',
       'SystemColumns',
       1,
       0,
       '0',
       '0',
       'system:column:list',
       'list',
       'system',
       sysdate(),
       '列管理'
from dual
where not exists (select 1 from sys_page where perms = 'system:column:list');

insert
ignore into sys_btn (btn_name,perms,order_num,status,create_by,create_time,remark) values
    ('页面查询','system:page:query',1,'0','system',sysdate(),'页面查询权限'),
    ('页面新增','system:page:add',2,'0','system',sysdate(),'页面新增权限'),
    ('页面修改','system:page:edit',3,'0','system',sysdate(),'页面修改权限'),
    ('页面删除','system:page:remove',4,'0','system',sysdate(),'页面删除权限'),
    ('页面导出','system:page:export',5,'0','system',sysdate(),'页面导出权限'),
    ('按钮查询','system:btn:query',1,'0','system',sysdate(),'按钮查询权限'),
    ('按钮新增','system:btn:add',2,'0','system',sysdate(),'按钮新增权限'),
    ('按钮修改','system:btn:edit',3,'0','system',sysdate(),'按钮修改权限'),
    ('按钮删除','system:btn:remove',4,'0','system',sysdate(),'按钮删除权限'),
    ('按钮导出','system:btn:export',5,'0','system',sysdate(),'按钮导出权限'),
    ('列查询','system:column:query',1,'0','system',sysdate(),'列查询权限'),
    ('列新增','system:column:add',2,'0','system',sysdate(),'列新增权限'),
    ('列修改','system:column:edit',3,'0','system',sysdate(),'列修改权限'),
    ('列删除','system:column:remove',4,'0','system',sysdate(),'列删除权限'),
    ('列导出','system:column:export',5,'0','system',sysdate(),'列导出权限');

insert
ignore into sys_menu_page(system_id,menu_id,page_id)
select s.system_id, m.menu_id, p.page_id
from sys_system s
         join sys_menu m on m.parent_id = 0 and m.menu_type = 'M' and m.path = 'hk-system'
         join sys_page p on p.perms in ('system:page:list', 'system:btn:list', 'system:column:list')
where s.system_code = 'system';

insert
ignore into sys_page_btn(system_id,menu_id,page_id,btn_id)
select s.system_id, m.menu_id, p.page_id, b.btn_id
from sys_system s
         join sys_menu m on m.parent_id = 0 and m.menu_type = 'M' and m.path = 'hk-system'
         join sys_page p on p.perms in ('system:page:list', 'system:btn:list', 'system:column:list')
         join sys_btn b on substring_index(p.perms, ':', 2) = substring_index(b.perms, ':', 2)
where s.system_code = 'system'
  and b.perms like 'system:%';

commit;
set
foreign_key_checks = 1;
