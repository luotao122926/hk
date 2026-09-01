-- 菜单与页面改为全局多对多关系，系统范围由 sys_system_menu 推导。
-- 通过新旧表原子重命名缩短关系表不可用时间。

drop table if exists sys_menu_page_new_20260821;
drop table if exists sys_menu_page_backup_20260821;

create table sys_menu_page_new_20260821
(
    menu_id bigint(20) not null comment '菜单ID',
    page_id bigint(20) not null comment '页面ID',
    primary key (menu_id, page_id),
    key     idx_sys_menu_page_page (page_id)
) engine = innodb comment = '菜单和页面关联表';

insert
ignore into sys_menu_page_new_20260821 (menu_id, page_id)
select menu_id, page_id
from sys_menu_page;

rename
table sys_menu_page to sys_menu_page_backup_20260821,
    sys_menu_page_new_20260821 to sys_menu_page;

drop table sys_menu_page_backup_20260821;
