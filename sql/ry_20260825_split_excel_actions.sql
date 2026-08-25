-- 将系统管理平台现有导出入口拆分为导出当前、导出全部、导出模板，并新增独立导入权限。
-- 旧“导出”角色授权平移到三个新导出按钮；“导入”仅保留已有同名授权，不扩大角色权限。
set names utf8mb4;
start transaction;

drop temporary table if exists target_excel_pages;
create temporary table target_excel_pages
(
    page_id   bigint       not null primary key,
    page_name varchar(100) not null
);

insert ignore into target_excel_pages(page_id, page_name)
select distinct page_info.page_id, page_info.page_name
from sys_system system_info
         join sys_system_menu system_menu on system_menu.system_id = system_info.system_id
         join sys_menu_page menu_page on menu_page.menu_id = system_menu.menu_id
         join sys_page page_info on page_info.page_id = menu_page.page_id
where system_info.system_code = 'system'
  and page_info.page_name in (
                              '系统模块管理', '字典管理', '字典类型', '字典数据', '参数设置', '参数配置',
                              '通知公告', '定时任务', '操作日志', '登录日志'
    );

drop temporary table if exists old_export_role_grants;
create temporary table old_export_role_grants
(
    role_id   bigint not null,
    system_id bigint not null,
    menu_id   bigint not null,
    page_id   bigint not null,
    primary key (role_id, system_id, menu_id, page_id)
);

insert ignore into old_export_role_grants(role_id, system_id, menu_id, page_id)
select role_button.role_id, role_button.system_id, role_button.menu_id, role_button.page_id
from sys_role_btn role_button
         join sys_btn button_info on button_info.btn_id = role_button.btn_id
         join target_excel_pages target_page on target_page.page_id = button_info.page_id
where button_info.btn_name = '导出';

drop temporary table if exists expected_excel_buttons;
create temporary table expected_excel_buttons
(
    page_id   bigint       not null,
    btn_name  varchar(100) not null,
    order_num int          not null,
    primary key (page_id, btn_name)
);

insert into expected_excel_buttons(page_id, btn_name, order_num)
select page_id, '导出当前', 90 from target_excel_pages
union all
select page_id, '导出全部', 91 from target_excel_pages
union all
select page_id, '导出模板', 92 from target_excel_pages
union all
select page_id, '导入', 93 from target_excel_pages;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat(expected.btn_name, '权限')
from expected_excel_buttons expected
where not exists (select 1
                  from sys_btn button_info
                  where button_info.page_id = expected.page_id
                    and button_info.btn_name = expected.btn_name);

update sys_btn button_info
    join expected_excel_buttons expected
      on expected.page_id = button_info.page_id and expected.btn_name = button_info.btn_name
set button_info.order_num = expected.order_num,
    button_info.status = '0',
    button_info.update_by = 'system',
    button_info.update_time = sysdate();

insert ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select old_grant.role_id,
       old_grant.system_id,
       old_grant.menu_id,
       old_grant.page_id,
       button_info.btn_id
from old_export_role_grants old_grant
         join sys_btn button_info on button_info.page_id = old_grant.page_id
where button_info.btn_name in ('导出当前', '导出全部', '导出模板');

drop temporary table if exists removed_export_buttons;
create temporary table removed_export_buttons
(
    btn_id bigint not null primary key
);

insert ignore into removed_export_buttons(btn_id)
select button_info.btn_id
from sys_btn button_info
         join target_excel_pages target_page on target_page.page_id = button_info.page_id
where button_info.btn_name = '导出';

delete role_button
from sys_role_btn role_button
         join removed_export_buttons removed_button on removed_button.btn_id = role_button.btn_id;

delete page_button
from sys_page_btn page_button
         join removed_export_buttons removed_button on removed_button.btn_id = page_button.btn_id;

delete button_info
from sys_btn button_info
         join removed_export_buttons removed_button on removed_button.btn_id = button_info.btn_id;

drop temporary table removed_export_buttons;
drop temporary table expected_excel_buttons;
drop temporary table old_export_role_grants;
drop temporary table target_excel_pages;
commit;
