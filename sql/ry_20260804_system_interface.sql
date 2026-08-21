/*
 * 将旧 Swagger 外链“系统接口”迁移为第三方接口配置管理页面。
 */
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
@interface_page_id := (
    select page_id
    from sys_page
    where page_name = '系统接口'
       or route_name in ('interfaces', 'swagger')
       or path in ('interfaces', 'swagger', 'http://localhost:8080/swagger-ui/index.html')
    order by case when page_name = '系统接口' then 0 else 1 end, page_id
    limit 1
);

set
@interface_menu_id := (
    select menu_id
    from (
        select mp.menu_id, 0 as priority
        from sys_menu_page mp
        where mp.system_id = @system_id
          and mp.page_id = @interface_page_id
        union all
        select m.menu_id, 1 as priority
        from sys_menu m
        join sys_system_menu sm on sm.menu_id = m.menu_id
        where sm.system_id = @system_id
          and m.menu_name = '系统工具'
          and m.menu_type = 'M'
          and m.status = '0'
    ) candidates
    order by priority, menu_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame,
                     is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '系统接口',
       2,
       'interfaces',
       'hk-system/interfaces/index',
       '',
       'interfaces',
       1,
       0,
       '0',
       '0',
       'api',
       'system',
       sysdate(),
       '第三方接口配置管理页面' where @interface_page_id is null
  and @system_id is not null
  and @interface_menu_id is not null;

set
@interface_page_inserted := row_count();
set
@interface_page_id := case
    when @interface_page_id is not null then @interface_page_id
    when @interface_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set page_name   = '系统接口',
    path        = 'interfaces',
    component   = 'hk-system/interfaces/index',
    `query`     = '',
    route_name  = 'interfaces',
    is_frame    = 1,
    visible     = '0',
    status      = '0',
    icon        = 'api',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '第三方接口配置管理页面'
where page_id = @interface_page_id;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @interface_menu_id,
       @interface_page_id where @system_id is not null
  and @interface_menu_id is not null
  and @interface_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select rm.role_id, rm.system_id, rm.menu_id, @interface_page_id
from sys_role_menu rm
where rm.system_id = @system_id
  and rm.menu_id = @interface_menu_id
  and @interface_page_id is not null;

commit;
