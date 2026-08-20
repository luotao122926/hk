/*
 * 将系统管理页面中真正的关联查询字段调整为分页 API 下拉数据源。
 * 仅更新关联字段，不修改各列表自身的主键展示列。
 */
set names utf8mb4;
start transaction;

update sys_column column_info
    join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.data_type = 'API',
    column_info.data_source = case
        when (page_info.route_name = 'menus' or page_info.page_name = '菜单管理')
            and column_info.column_code = 'parentId' then '/system/menu/options'
        when (page_info.route_name = 'pages' or page_info.page_name = '页面管理')
            and column_info.column_code = 'systemId' then '/system/system/options'
        when (page_info.route_name = 'pages' or page_info.page_name = '页面管理')
            and column_info.column_code = 'menuId' then '/system/menu/options'
        when (page_info.route_name = 'pages' or page_info.page_name = '页面管理')
            and column_info.column_code = 'parentId' then '/system/page/options'
        when (page_info.route_name = 'buttons' or page_info.page_name = '按钮管理')
            and column_info.column_code = 'pageId' then '/system/page/options'
        when (page_info.route_name = 'columns' or page_info.page_name = '列管理')
            and column_info.column_code = 'pageId' then '/system/page/options'
        when (page_info.route_name = 'columns' or page_info.page_name = '列管理')
            and column_info.column_code = 'parentId' then '/system/column/options'
        when column_info.column_code = 'deptId' then '/system/dept/options'
        when column_info.column_code = 'postId' then '/system/post/options'
        when column_info.column_code = 'roleId' then '/system/role/options'
        when column_info.column_code = 'userId' then '/system/user/options'
        when column_info.column_code = 'dictId' then '/system/dict/type/options'
        when column_info.column_code = 'noticeId' then '/system/notice/options'
        when column_info.column_code = 'tenantId' then '/system/tenant/options'
        when column_info.column_code = 'btnId' then '/system/btn/options'
        when column_info.column_code = 'columnId' then '/system/column/options'
        else column_info.data_source
    end,
    column_info.update_by = 'system',
    column_info.update_time = sysdate()
where ((page_info.route_name = 'menus' or page_info.page_name = '菜单管理')
        and column_info.column_code = 'parentId')
   or ((page_info.route_name = 'pages' or page_info.page_name = '页面管理')
        and column_info.column_code in ('systemId', 'menuId', 'parentId'))
   or ((page_info.route_name = 'buttons' or page_info.page_name = '按钮管理')
        and column_info.column_code = 'pageId')
   or ((page_info.route_name = 'columns' or page_info.page_name = '列管理')
        and column_info.column_code in ('pageId', 'parentId'))
   or (column_info.column_code = 'deptId'
       and coalesce(page_info.route_name, '') <> 'depts')
   or (column_info.column_code = 'postId'
       and coalesce(page_info.route_name, '') <> 'posts')
   or (column_info.column_code = 'roleId'
       and coalesce(page_info.route_name, '') <> 'roles')
   or (column_info.column_code = 'dictId'
       and coalesce(page_info.route_name, '') <> 'dicts')
   or (column_info.column_code = 'tenantId'
       and coalesce(page_info.route_name, '') <> 'tenants')
   or (column_info.column_code = 'btnId'
       and coalesce(page_info.route_name, '') <> 'buttons')
   or (column_info.column_code = 'columnId'
       and coalesce(page_info.route_name, '') <> 'columns')
   or (column_info.column_code = 'userId'
       and coalesce(page_info.route_name, '') not in ('users', 'role-users'))
   or (column_info.column_code = 'noticeId'
       and coalesce(page_info.route_name, '') <> 'notices');

commit;

select page_info.page_name,
       page_info.route_name,
       column_info.column_code,
       column_info.data_type,
       column_info.data_source
from sys_column column_info
         join sys_page page_info on page_info.page_id = column_info.page_id
where column_info.data_type = 'API'
  and column_info.data_source like '/system/%'
order by page_info.page_id, column_info.order_num, column_info.column_id;
