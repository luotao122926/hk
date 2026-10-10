-- 修复 luogu 已有发起流程页面权限，但缺少新增“提交申请”按钮授权的问题。
-- 仅补齐测试角色 100 的既有页面范围，不授予其他角色或新的页面权限。
start transaction;

insert ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select distinct role_page.role_id, role_page.system_id, role_page.menu_id,
                role_page.page_id, button_info.btn_id
from sys_user user_info
join sys_user_role user_role on user_role.user_id = user_info.user_id
join sys_role_page role_page on role_page.role_id = user_role.role_id
join sys_page page_info on page_info.page_id = role_page.page_id
join sys_btn button_info on button_info.page_id = page_info.page_id
where user_info.user_name = 'luogu'
  and user_role.role_id = 100
  and page_info.route_name = 'workflow-start'
  and button_info.btn_name = '提交申请'
  and button_info.status = '0';

commit;

-- 退出后重新登录，以重新生成服务器会话和浏览器权限资源缓存。
