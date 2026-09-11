/*
 * 补齐菜单管理的“所属系统”动态列，并同步列管理页面的新增按钮资源。
 *
 * 说明：
 * 1. 所属系统列只保存数据库配置，前端按 sys_column.data_source 读取，
 *    不在页面代码中写死选项。
 * 2. 列管理页面的按钮名称与标准页面统一为“新增”。
 * 3. 脚本可重复执行，不向任何角色自动授予权限。
 */
set names utf8mb4;
start transaction;

set @menu_page_id := (
    select page_id
    from sys_page
    where route_name = 'menus'
       or path = 'menus'
       or page_name = '菜单管理'
    order by case when route_name = 'menus' then 0 else 1 end, page_id
    limit 1
);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       data_source_params, order_num, status, create_by, create_time, remark)
select @menu_page_id,
       0,
       'systemId',
       '所属系统',
       'API',
       '/system/system/options',
       null,
       coalesce((select max(order_num) + 1
                 from sys_column
                 where page_id = @menu_page_id), 1),
       '0',
       'system',
       sysdate(),
       '菜单管理所属系统动态下拉数据源'
where @menu_page_id is not null
  and not exists (select 1
                  from sys_column
                  where page_id = @menu_page_id
                    and column_code = 'systemId');

update sys_column
set data_type = 'API',
    data_source = '/system/system/options',
    data_source_params = null,
    status = '0',
    update_by = 'system',
    update_time = sysdate()
where page_id = @menu_page_id
  and column_code = 'systemId';

set @column_page_id := (
    select page_id
    from sys_page
    where route_name = 'columns'
       or path = 'columns'
       or page_name = '列管理'
    order by case when route_name = 'columns' then 0 else 1 end, page_id
    limit 1
);

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select @column_page_id,
       '新增',
       coalesce((select min(order_num)
                 from sys_btn
                 where page_id = @column_page_id
                   and btn_name = '新增列'), 2),
       '0',
       'system',
       sysdate(),
       '列管理新增权限'
where @column_page_id is not null
  and not exists (select 1
                  from sys_btn
                  where page_id = @column_page_id
                    and btn_name = '新增');

update sys_btn
set status = '1',
    update_by = 'system',
    update_time = sysdate(),
    remark = '列管理按钮名称已统一为新增'
where page_id = @column_page_id
  and btn_name = '新增列'
  and exists (select 1
              from sys_btn
              where page_id = @column_page_id
                and btn_name = '新增');

commit;

select @menu_page_id menu_page_id,
       @column_page_id column_page_id;
