-- Move resource ownership from association tables to direct parent references.
alter table sys_page
    add column menu_id bigint(20) null comment '菜单ID' after page_id;

update sys_page p
    join (select page_id, min (menu_id) menu_id from sys_menu_page group by page_id) mp
on mp.page_id = p.page_id
    set p.menu_id = mp.menu_id
where p.menu_id is null;

alter table sys_page
    add key idx_sys_page_menu (menu_id);

alter table sys_btn
    add column page_id bigint(20) null comment '页面ID' after btn_id;

update sys_btn b
    join (select btn_id, min (page_id) page_id from sys_page_btn group by btn_id) pb
on pb.btn_id = b.btn_id
    set b.page_id = pb.page_id
where b.page_id is null;

alter table sys_btn
drop index uk_sys_btn_perms,
drop
column perms,
    add key idx_sys_btn_page (page_id);

alter table sys_column
    add column page_id bigint(20) null comment '页面ID' after column_id;

update sys_column c
    join (select column_id, min (page_id) page_id from sys_page_column group by column_id) pc
on pc.column_id = c.column_id
    set c.page_id = pc.page_id
where c.page_id is null;

alter table sys_column
    add key idx_sys_column_page (page_id);

alter table sys_page_column
    add column menu_id bigint(20) null comment '菜单ID' after system_id;

update sys_page_column pc
    join sys_page p
on p.page_id = pc.page_id
    set pc.menu_id = p.menu_id
where pc.menu_id is null;

alter table sys_page_column
    add key idx_sys_page_column_menu (menu_id);
