-- 删除已废弃的工作流“表单设计”页面资源，在存放 sys_* 表的系统数据库执行。
-- 按路由/组件定位页面，再按 page_id 清理所有平台的关系；不按页面名称匹配。
-- 可重复执行，不删除工作流菜单，不修改 wf_*、ACT_*、FLW_* 表。
-- 执行后重新登录以刷新登录权限缓存。
set names utf8mb4;

drop temporary table if exists tmp_retired_workflow_form_page;
create temporary table tmp_retired_workflow_form_page (
    page_id bigint not null primary key
);

start transaction;

insert into tmp_retired_workflow_form_page(page_id)
select page_id
from sys_page
where binary lower(trim(both '/' from trim(route_name))) = binary 'workflow-forms'
   or binary lower(trim(both '/' from trim(path))) = binary 'workflow/forms'
   or binary lower(trim(both '/' from trim(component))) = binary 'hk-workflow/forms/index';

-- 本次实际清理的页面，空结果表示已经清理完成。
select p.page_id, p.page_name, p.route_name, p.path, p.component
from sys_page p
         join tmp_retired_workflow_form_page removed on removed.page_id = p.page_id;

delete permission_info
from sys_role_column permission_info
         join tmp_retired_workflow_form_page removed on removed.page_id = permission_info.page_id;

delete permission_info
from sys_role_btn permission_info
         join tmp_retired_workflow_form_page removed on removed.page_id = permission_info.page_id;

delete permission_info
from sys_role_page permission_info
         join tmp_retired_workflow_form_page removed on removed.page_id = permission_info.page_id;

-- 收藏表与旧版关系表仅在存在时清理，不要求补建已经删除的旧表。
set @retired_page_cleanup_sql = if(
    exists (select 1 from information_schema.tables
            where table_schema = database() and table_name = 'sys_user_favorite_page'),
    'delete favorite from sys_user_favorite_page favorite join tmp_retired_workflow_form_page removed on removed.page_id = favorite.page_id',
    'select 0 as skipped_favorite_cleanup'
);
prepare retired_page_cleanup from @retired_page_cleanup_sql;
execute retired_page_cleanup;
deallocate prepare retired_page_cleanup;

set @retired_page_cleanup_sql = if(
    exists (select 1 from information_schema.tables
            where table_schema = database() and table_name = 'sys_page_btn'),
    'delete relation_info from sys_page_btn relation_info join tmp_retired_workflow_form_page removed on removed.page_id = relation_info.page_id',
    'select 0 as skipped_legacy_button_cleanup'
);
prepare retired_page_cleanup from @retired_page_cleanup_sql;
execute retired_page_cleanup;
deallocate prepare retired_page_cleanup;

set @retired_page_cleanup_sql = if(
    exists (select 1 from information_schema.tables
            where table_schema = database() and table_name = 'sys_page_column'),
    'delete relation_info from sys_page_column relation_info join tmp_retired_workflow_form_page removed on removed.page_id = relation_info.page_id',
    'select 0 as skipped_legacy_column_cleanup'
);
prepare retired_page_cleanup from @retired_page_cleanup_sql;
execute retired_page_cleanup;
deallocate prepare retired_page_cleanup;

delete relation_info
from sys_menu_page relation_info
         join tmp_retired_workflow_form_page removed on removed.page_id = relation_info.page_id;

delete column_info
from sys_column column_info
         join tmp_retired_workflow_form_page removed on removed.page_id = column_info.page_id;

delete button_info
from sys_btn button_info
         join tmp_retired_workflow_form_page removed on removed.page_id = button_info.page_id;

-- 若曾绑定子页面，仅移除废弃父节点，保留其他页面并提升至原父级。
update sys_page child
         join sys_page parent_page on parent_page.page_id = child.parent_id
         join tmp_retired_workflow_form_page removed on removed.page_id = parent_page.page_id
set child.parent_id = parent_page.parent_id,
    child.update_by = 'system',
    child.update_time = sysdate();

delete page_info
from sys_page page_info
         join tmp_retired_workflow_form_page removed on removed.page_id = page_info.page_id;

commit;

-- 校验结果应为 0。
select count(*) as remaining_form_design_pages
from sys_page page_info
         join tmp_retired_workflow_form_page removed on removed.page_id = page_info.page_id;

drop temporary table tmp_retired_workflow_form_page;
set @retired_page_cleanup_sql = null;
