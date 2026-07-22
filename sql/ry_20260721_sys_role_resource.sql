-- Role resource permissions: system -> menu -> page -> button.
create table if not exists sys_role_page
(
    role_id
    bigint
(
    20
) not null comment '角色ID',
    page_id bigint
(
    20
) not null comment '页面ID',
    primary key
(
    role_id,
    page_id
),
    key idx_sys_role_page_page
(
    page_id
)
    ) engine=innodb comment='角色和页面关联表';

create table if not exists sys_role_btn
(
    role_id
    bigint
(
    20
) not null comment '角色ID',
    btn_id bigint
(
    20
) not null comment '按钮ID',
    primary key
(
    role_id,
    btn_id
),
    key idx_sys_role_btn_btn
(
    btn_id
)
    ) engine=innodb comment='角色和按钮关联表';

-- Preserve the permissions inherited from existing role-system assignments.
insert
ignore into sys_role_menu (role_id, menu_id)
select distinct rs.role_id, sm.menu_id
from sys_role_system rs
         join sys_system_menu sm on sm.system_id = rs.system_id;

insert
ignore into sys_role_page (role_id, page_id)
select distinct rs.role_id, p.page_id
from sys_role_system rs
         join sys_system_menu sm on sm.system_id = rs.system_id
         join sys_page p on p.menu_id = sm.menu_id;

insert
ignore into sys_role_btn (role_id, btn_id)
select distinct rp.role_id, b.btn_id
from sys_role_page rp
         join sys_btn b on b.page_id = rp.page_id;
