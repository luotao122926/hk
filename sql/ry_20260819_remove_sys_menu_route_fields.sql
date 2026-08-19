/* 删除菜单表中已迁移至页面表的路由字段。 */

delete rc
from sys_role_column rc
         join sys_column c on c.column_id = rc.column_id
         join sys_page p on p.page_id = c.page_id
where p.path = 'menus'
  and c.column_code in ('component', 'query', 'routeName', 'menuType');

delete c
from sys_column c
         join sys_page p on p.page_id = c.page_id
where p.path = 'menus'
  and c.column_code in ('component', 'query', 'routeName', 'menuType');

alter table sys_menu
    drop column component,
    drop column `query`,
    drop column route_name,
    drop column menu_type;
