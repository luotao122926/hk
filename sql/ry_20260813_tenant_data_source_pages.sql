/*
 * 新增租户管理与数据源配置页面，并绑定到系统管理平台菜单。
 */
set names utf8mb4;
start transaction;

set
@system_id := (
    select system_id
    from sys_system
    where system_code = 'system'
       or system_type = '0'
    order by case when system_code = 'system' then 0 else 1 end, system_id
    limit 1
);

set
@system_manage_menu_id := (
    select m.menu_id
    from sys_menu m
    join sys_system_menu sm on sm.menu_id = m.menu_id
    where sm.system_id = @system_id
      and m.menu_name = '系统管理'
      and m.menu_type = 'M'
      and m.status = '0'
    order by m.order_num, m.menu_id
    limit 1
);

set
@system_tool_menu_id := (
    select m.menu_id
    from sys_menu m
    join sys_system_menu sm on sm.menu_id = m.menu_id
    where sm.system_id = @system_id
      and m.menu_name = '系统工具'
      and m.menu_type = 'M'
      and m.status = '0'
    order by m.order_num, m.menu_id
    limit 1
);

set
@tenant_page_id := (
    select page_id
    from sys_page
    where page_name = '租户管理'
       or route_name = 'tenants'
       or path in ('tenants', 'tenant')
    order by case when page_name = '租户管理' then 0 else 1 end, page_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame,
                     is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '租户管理',
       6,
       'tenants',
       'hk-system/tenants/index',
       '',
       'tenants',
       1,
       0,
       '0',
       '0',
       'tenant',
       'system',
       sysdate(),
       '租户信息管理页面' where @tenant_page_id is null
  and @system_id is not null
  and @system_manage_menu_id is not null;

set
@tenant_page_inserted := row_count();
set
@tenant_page_id := case
    when @tenant_page_id is not null then @tenant_page_id
    when @tenant_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set page_name   = '租户管理',
    order_num   = 6,
    path        = 'tenants',
    component   = 'hk-system/tenants/index',
    `query`     = '',
    route_name  = 'tenants',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'tenant',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '租户信息管理页面'
where page_id = @tenant_page_id;

set
@data_source_page_id := (
    select page_id
    from sys_page
    where page_name = '数据源配置'
       or route_name = 'data-source-configs'
       or path in ('data-source-configs', 'dataSourceConfig')
    order by case when page_name = '数据源配置' then 0 else 1 end, page_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame,
                     is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '数据源配置',
       8,
       'data-source-configs',
       'hk-system/data-source-configs/index',
       '',
       'data-source-configs',
       1,
       0,
       '0',
       '0',
       'database',
       'system',
       sysdate(),
       '租户业务数据源配置页面' where @data_source_page_id is null
  and @system_id is not null
  and @system_tool_menu_id is not null;

set
@data_source_page_inserted := row_count();
set
@data_source_page_id := case
    when @data_source_page_id is not null then @data_source_page_id
    when @data_source_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set page_name   = '数据源配置',
    order_num   = 8,
    path        = 'data-source-configs',
    component   = 'hk-system/data-source-configs/index',
    `query`     = '',
    route_name  = 'data-source-configs',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'database',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '租户业务数据源配置页面'
where page_id = @data_source_page_id;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @system_manage_menu_id,
       @tenant_page_id where @system_id is not null
  and @system_manage_menu_id is not null
  and @tenant_page_id is not null;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @system_tool_menu_id,
       @data_source_page_id where @system_id is not null
  and @system_tool_menu_id is not null
  and @data_source_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select rm.role_id, rm.system_id, rm.menu_id, @tenant_page_id
from sys_role_menu rm
where rm.system_id = @system_id
  and rm.menu_id = @system_manage_menu_id
  and @tenant_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select rm.role_id, rm.system_id, rm.menu_id, @data_source_page_id
from sys_role_menu rm
where rm.system_id = @system_id
  and rm.menu_id = @system_tool_menu_id
  and @data_source_page_id is not null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat(expected.btn_name, '权限')
from (select @tenant_page_id page_id, '查询' btn_name, 1 order_num
      union all
      select @tenant_page_id, '新增租户', 2
      union all
      select @tenant_page_id, '重置', 3
      union all
      select @tenant_page_id, '编辑', 4
      union all
      select @tenant_page_id, '删除', 5
      union all
      select @data_source_page_id, '查询', 1
      union all
      select @data_source_page_id, '新增数据源', 2
      union all
      select @data_source_page_id, '重置', 3
      union all
      select @data_source_page_id, '编辑', 4
      union all
      select @data_source_page_id, '删除', 5) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_btn b
                  where b.page_id = expected.page_id
                    and b.btn_name = expected.btn_name);

update sys_btn b
    join (
    select @tenant_page_id page_id, '查询' btn_name, 1 order_num union all
    select @tenant_page_id, '新增租户', 2 union all
    select @tenant_page_id, '重置', 3 union all
    select @tenant_page_id, '编辑', 4 union all
    select @tenant_page_id, '删除', 5 union all
    select @data_source_page_id, '查询', 1 union all
    select @data_source_page_id, '新增数据源', 2 union all
    select @data_source_page_id, '重置', 3 union all
    select @data_source_page_id, '编辑', 4 union all
    select @data_source_page_id, '删除', 5
    ) expected
on expected.page_id = b.page_id and expected.btn_name = b.btn_name
    set b.order_num = expected.order_num, b.status = '0', b.update_by = 'system', b.update_time = sysdate();

commit;
