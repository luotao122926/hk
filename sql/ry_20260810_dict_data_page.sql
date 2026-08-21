-- Add the dictionary data page below dictionary management.
-- The script is idempotent and preserves existing page IDs and grants.

set names utf8mb4;
start transaction;

set
@dict_parent_page_id := (
    select page_id
    from sys_page
    where page_name = '字典管理'
       or path in ('dict', 'dicts')
    order by case when page_name = '字典管理' then 0 else 1 end, page_id
    limit 1
);

insert into sys_page (parent_id, page_name, order_num, path, component, `query`, route_name,
                      is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select @dict_parent_page_id,
       '字典数据',
       1,
       'dict-data',
       'system/dict/data',
       null,
       'dict-data',
       1,
       0,
       '0',
       '0',
       'fluent-mdl2:dictionary',
       'system',
       sysdate(),
       '字典管理下级数据项页面'
from dual
where @dict_parent_page_id is not null
  and not exists (select 1
                  from sys_page
                  where route_name = 'dict-data'
                     or path = 'dict-data');

set
@dict_data_page_id := (
    select page_id
    from sys_page
    where route_name = 'dict-data'
       or path = 'dict-data'
    order by page_id
    limit 1
);

insert
ignore into sys_menu_page (system_id, menu_id, page_id)
select system_id, menu_id, @dict_data_page_id
from sys_menu_page
where page_id = @dict_parent_page_id
  and @dict_data_page_id is not null;

insert
ignore into sys_role_page (role_id, system_id, menu_id, page_id)
select role_id, system_id, menu_id, @dict_data_page_id
from sys_role_page
where page_id = @dict_parent_page_id
  and @dict_data_page_id is not null;

commit;

select page_id, parent_id, page_name, path, route_name, visible, status
from sys_page
where page_id = @dict_data_page_id;
