-- Add the owning menu to every page-button relation.
alter table sys_page_btn
    add column menu_id bigint(20) null comment '菜单ID' after system_id;

update sys_page_btn pb
    join (
    select system_id, page_id, min (menu_id) as menu_id
    from sys_menu_page
    group by system_id, page_id
    ) mp
on mp.system_id = pb.system_id and mp.page_id = pb.page_id
    set pb.menu_id = mp.menu_id
where pb.menu_id is null;

alter table sys_page_btn
    modify column menu_id bigint(20) not null comment '菜单ID',
drop
primary key,
    add primary key (system_id, menu_id, page_id, btn_id),
drop index idx_sys_page_btn_btn,
    add unique key uk_sys_page_btn_btn (btn_id),
    add key idx_sys_page_btn_page (page_id);
