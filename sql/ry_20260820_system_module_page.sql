/*
 * 创建或修正系统模块管理页面，并绑定到系统管理平台的“系统管理”菜单。
 * 页面字段以 sys_system 和接口返回对象的交集为准，脚本可重复执行。
 */
set names utf8mb4;
start transaction;

set
@management_system_id := (
    select system_id
    from sys_system
    where system_code = 'system'
       or system_type = '0'
    order by case when system_code = 'system' then 0 else 1 end, system_id
    limit 1
);

set
@system_manage_menu_id := (
    select menu.menu_id
    from sys_menu menu
             join sys_system_menu relation on relation.menu_id = menu.menu_id
    where relation.system_id = @management_system_id
      and menu.menu_name = '系统管理'
      and menu.status = '0'
    order by menu.order_num, menu.menu_id
    limit 1
);

set
@system_module_page_id := (
    select page_id
    from sys_page
    where route_name = 'systems'
       or path = 'systems'
       or page_name = '系统模块管理'
    order by case when route_name = 'systems' then 0 else 1 end, page_id
    limit 1
);

set
@system_module_order_num := coalesce(
    (select page_info.order_num
     from sys_page page_info
              join sys_menu_page relation on relation.page_id = page_info.page_id
     where relation.system_id = @management_system_id
       and relation.menu_id = @system_manage_menu_id
       and page_info.page_id = @system_module_page_id
     limit 1),
    (select coalesce(max(page_info.order_num), 0) + 1
     from sys_page page_info
              join sys_menu_page relation on relation.page_id = page_info.page_id
     where relation.system_id = @management_system_id
       and relation.menu_id = @system_manage_menu_id),
    1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '系统模块管理',
       @system_module_order_num,
       'systems',
       'hk-system/systems/index',
       '',
       'systems',
       1,
       0,
       '0',
       '0',
       'blocks',
       'system',
       sysdate(),
       '维护 sys_system 系统模块数据' where @system_module_page_id is null
  and @management_system_id is not null
  and @system_manage_menu_id is not null;

set
@system_module_page_inserted := row_count();
set
@system_module_page_id := case
    when @system_module_page_id is not null then @system_module_page_id
    when @system_module_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set parent_id   = 0,
    page_name   = '系统模块管理',
    order_num   = @system_module_order_num,
    path        = 'systems',
    component   = 'hk-system/systems/index',
    `query`     = '',
    route_name  = 'systems',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'blocks',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '维护 sys_system 系统模块数据'
where page_id = @system_module_page_id;

drop
temporary table if exists tmp_system_module_roles;
create
temporary table tmp_system_module_roles
(
    role_id bigint not null primary key
);

insert
ignore into tmp_system_module_roles(role_id)
select role_id
from sys_role_page
where system_id = @management_system_id
  and page_id = @system_module_page_id;

delete
from sys_role_btn
where system_id = @management_system_id
  and page_id = @system_module_page_id;

delete
from sys_role_column
where system_id = @management_system_id
  and page_id = @system_module_page_id;

delete
from sys_role_page
where system_id = @management_system_id
  and page_id = @system_module_page_id;

delete
from sys_menu_page
where system_id = @management_system_id
  and page_id = @system_module_page_id;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @management_system_id,
       @system_manage_menu_id,
       @system_module_page_id where @management_system_id is not null
  and @system_manage_menu_id is not null
  and @system_module_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select role_id, @management_system_id, @system_manage_menu_id, @system_module_page_id
from tmp_system_module_roles
where @management_system_id is not null
  and @system_manage_menu_id is not null
  and @system_module_page_id is not null;

delete
from sys_btn
where page_id = @system_module_page_id
  and btn_name not in ('查询', '新增', '重置', '导出当前', '导出全部', '导出模板', '导入', '编辑', '删除');

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat('系统模块管理', expected.btn_name, '按钮')
from (select @system_module_page_id page_id, '查询' btn_name, 1 order_num
      union all
      select @system_module_page_id, '新增', 2
      union all
      select @system_module_page_id, '重置', 3
      union all
      select @system_module_page_id, '导出当前', 4
      union all
      select @system_module_page_id, '导出全部', 5
      union all
      select @system_module_page_id, '导出模板', 6
      union all
      select @system_module_page_id, '导入', 7
      union all
      select @system_module_page_id, '编辑', 8
      union all
      select @system_module_page_id, '删除', 9) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_btn button_info
                  where button_info.page_id = expected.page_id
                    and button_info.btn_name = expected.btn_name);

update sys_btn button_info
    join (select @system_module_page_id page_id, '查询' btn_name, 1 order_num
    union all select @system_module_page_id, '新增', 2
    union all select @system_module_page_id, '重置', 3
    union all select @system_module_page_id, '导出当前', 4
    union all select @system_module_page_id, '导出全部', 5
    union all select @system_module_page_id, '导出模板', 6
    union all select @system_module_page_id, '导入', 7
    union all select @system_module_page_id, '编辑', 8
    union all select @system_module_page_id, '删除', 9) expected
on expected.page_id = button_info.page_id and expected.btn_name = button_info.btn_name
    set button_info.order_num = expected.order_num, button_info.status = '0', button_info.update_by = 'system', button_info.update_time = sysdate();

delete
from sys_column
where page_id = @system_module_page_id
  and column_code not in ('systemId', 'systemCode', 'systemName', 'systemType', 'icon', 'path', 'orderNum', 'status',
                          'createBy', 'createTime', 'updateBy', 'updateTime', 'remark');

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select expected.page_id,
       0,
       expected.column_code,
       expected.column_name,
       expected.data_type,
       expected.data_source,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       '系统模块管理页面字段'
from (select @system_module_page_id page_id,
             'systemId'             column_code,
             '系统编号'             column_name,
             'NUMBER'               data_type,
             null                   data_source,
             1                      order_num
      union all
      select @system_module_page_id, 'systemCode', '系统编码', 'STRING', null, 2
      union all
      select @system_module_page_id, 'systemName', '系统名称', 'STRING', null, 3
      union all
      select @system_module_page_id, 'systemType', '系统类型', 'STRING', null, 4
      union all
      select @system_module_page_id, 'icon', '图标', 'STRING', null, 5
      union all
      select @system_module_page_id, 'path', '路由路径', 'STRING', null, 6
      union all
      select @system_module_page_id, 'orderNum', '显示顺序', 'NUMBER', null, 7
      union all
      select @system_module_page_id, 'status', '状态', 'ENUM', 'CommonStatus', 8
      union all
      select @system_module_page_id, 'createBy', '创建人', 'STRING', null, 9
      union all
      select @system_module_page_id, 'createTime', '创建时间', 'DATETIME', null, 10
      union all
      select @system_module_page_id, 'updateBy', '更新人', 'STRING', null, 11
      union all
      select @system_module_page_id, 'updateTime', '更新时间', 'DATETIME', null, 12
      union all
      select @system_module_page_id, 'remark', '备注', 'STRING', null, 13) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_column column_info
                  where column_info.page_id = expected.page_id
                    and column_info.column_code = expected.column_code);

update sys_column column_info
    join (select @system_module_page_id page_id, 'systemId' column_code, '系统编号' column_name,
    'NUMBER' data_type, null data_source, 1 order_num
    union all select @system_module_page_id, 'systemCode', '系统编码', 'STRING', null, 2
    union all select @system_module_page_id, 'systemName', '系统名称', 'STRING', null, 3
    union all select @system_module_page_id, 'systemType', '系统类型', 'STRING', null, 4
    union all select @system_module_page_id, 'icon', '图标', 'STRING', null, 5
    union all select @system_module_page_id, 'path', '路由路径', 'STRING', null, 6
    union all select @system_module_page_id, 'orderNum', '显示顺序', 'NUMBER', null, 7
    union all select @system_module_page_id, 'status', '状态', 'ENUM', 'CommonStatus', 8
    union all select @system_module_page_id, 'createBy', '创建人', 'STRING', null, 9
    union all select @system_module_page_id, 'createTime', '创建时间', 'DATETIME', null, 10
    union all select @system_module_page_id, 'updateBy', '更新人', 'STRING', null, 11
    union all select @system_module_page_id, 'updateTime', '更新时间', 'DATETIME', null, 12
    union all select @system_module_page_id, 'remark', '备注', 'STRING', null, 13) expected
on expected.page_id = column_info.page_id and expected.column_code = column_info.column_code
    set column_info.parent_id = 0, column_info.column_name = expected.column_name, column_info.data_type = expected.data_type, column_info.data_source = expected.data_source, column_info.order_num = expected.order_num, column_info.status = '0', column_info.update_by = 'system', column_info.update_time = sysdate();

insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select roles.role_id, @management_system_id, @system_manage_menu_id, @system_module_page_id, button_info.btn_id
from tmp_system_module_roles roles
         join sys_btn button_info on button_info.page_id = @system_module_page_id and button_info.status = '0';

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select roles.role_id, @management_system_id, @system_manage_menu_id, @system_module_page_id, column_info.column_id
from tmp_system_module_roles roles
         join sys_column column_info on column_info.page_id = @system_module_page_id and column_info.status = '0';

drop
temporary table if exists tmp_system_module_roles;
commit;

select @management_system_id    system_id,
       @system_manage_menu_id   menu_id,
       @system_module_page_id   page_id,
       @system_module_order_num order_num;
