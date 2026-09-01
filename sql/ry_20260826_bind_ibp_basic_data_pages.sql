/*
 * 将全局基础数据页面绑定到 IBP 菜单。
 *
 * 当前关系模型：
 * 1. sys_system_menu(system_id, menu_id) 维护系统与菜单关系；
 * 2. sys_menu_page(menu_id, page_id) 维护全局菜单与页面关系，不再包含 system_id；
 * 3. sys_page、sys_btn、sys_column 是全局可复用资源，不按系统复制。
 *
 * 本脚本只补充关系数据，不创建页面、按钮、列，也不扩大角色权限，可重复执行。
 */
set names utf8mb4;
start transaction;

set
@ibp_system_id := (
    select system_id
    from sys_system
    where lower(system_code) = lower('IBP')
    order by system_id
    limit 1
);

drop
temporary table if exists tmp_ibp_basic_data_menu;
create
temporary table tmp_ibp_basic_data_menu
(
    menu_key  varchar(64)  not null primary key,
    menu_path varchar(200) not null unique
);

insert into tmp_ibp_basic_data_menu(menu_key, menu_path)
values ('basic-data', 'ibp-basic-data'),
       ('material-master-data', 'ibp-material-master-data'),
       ('standard-process-data', 'ibp-standard-process-data'),
       ('equipment-tool-information', 'ibp-equipment-tool-information');

drop
temporary table if exists tmp_ibp_basic_data_resolved_menu;
create
temporary table tmp_ibp_basic_data_resolved_menu
(
    menu_key varchar(64) not null primary key,
    menu_id  bigint      not null
);

insert into tmp_ibp_basic_data_resolved_menu(menu_key, menu_id)
select definition.menu_key, min(menu_info.menu_id)
from tmp_ibp_basic_data_menu definition
         join sys_menu menu_info on menu_info.path = definition.menu_path
where menu_info.status = '0'
group by definition.menu_key;

/* 系统与菜单仍通过 sys_system_menu 的 system_id、menu_id 进行绑定。 */
insert
ignore into sys_system_menu(system_id, menu_id)
select @ibp_system_id, resolved.menu_id
from tmp_ibp_basic_data_resolved_menu resolved
where @ibp_system_id is not null;

drop
temporary table if exists tmp_ibp_basic_data_page_binding;
create
temporary table tmp_ibp_basic_data_page_binding
(
    menu_key       varchar(64) not null,
    page_route_name varchar(50) not null primary key
);

insert into tmp_ibp_basic_data_page_binding(menu_key, page_route_name)
values ('basic-data', 'organizations'),
       ('basic-data', 'warehouses'),
       ('basic-data', 'customers'),
       ('material-master-data', 'items'),
       ('material-master-data', 'item-substitutes'),
       ('material-master-data', 'product-groups'),
       ('standard-process-data', 'production-lines'),
       ('equipment-tool-information', 'equipments'),
       ('equipment-tool-information', 'tools');

/* sys_menu_page 已移除 system_id，只保存可复用的菜单与页面关系。 */
insert
ignore into sys_menu_page(menu_id, page_id)
select resolved_menu.menu_id, page_info.page_id
from tmp_ibp_basic_data_page_binding binding
         join tmp_ibp_basic_data_resolved_menu resolved_menu
              on resolved_menu.menu_key = binding.menu_key
         join sys_page page_info on page_info.route_name = binding.page_route_name
where page_info.status = '0';

drop
temporary table if exists tmp_ibp_basic_data_page_binding;
drop
temporary table if exists tmp_ibp_basic_data_resolved_menu;
drop
temporary table if exists tmp_ibp_basic_data_menu;

commit;

select @ibp_system_id                                 system_id,
       (select count(*)
        from sys_system_menu system_menu
        where system_menu.system_id = @ibp_system_id) bound_menu_count,
       (select count(distinct menu_page.page_id)
        from sys_system_menu system_menu
                 join sys_menu_page menu_page on menu_page.menu_id = system_menu.menu_id
        where system_menu.system_id = @ibp_system_id) bound_page_count;
