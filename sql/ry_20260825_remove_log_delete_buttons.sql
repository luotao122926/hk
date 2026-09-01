-- 日志管理页面不再提供单条删除和批量删除，清理对应按钮资源及角色授权。
set names utf8mb4;
start transaction;

drop
temporary table if exists removed_log_buttons;
create
temporary table removed_log_buttons (
    btn_id bigint not null primary key
);

insert
ignore into removed_log_buttons(btn_id)
select distinct button_info.btn_id
from sys_system system_info
         join sys_system_menu system_menu on system_menu.system_id = system_info.system_id
         join sys_menu_page menu_page on menu_page.menu_id = system_menu.menu_id
         join sys_page page_info on page_info.page_id = menu_page.page_id
         join sys_btn button_info on button_info.page_id = page_info.page_id
where system_info.system_code = 'system'
  and page_info.page_name in ('操作日志', '登录日志')
  and button_info.btn_name in ('删除', '删除选中');

delete
role_button
from sys_role_btn role_button
         join removed_log_buttons removed_button on removed_button.btn_id = role_button.btn_id;

delete
page_button
from sys_page_btn page_button
         join removed_log_buttons removed_button on removed_button.btn_id = page_button.btn_id;

delete
button_info
from sys_btn button_info
         join removed_log_buttons removed_button on removed_button.btn_id = button_info.btn_id;

drop
temporary table removed_log_buttons;
commit;
