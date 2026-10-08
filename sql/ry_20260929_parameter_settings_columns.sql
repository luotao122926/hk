/**
 * 修复参数设置页面的列权限元数据。
 *
 * 历史列同步脚本误用了页面名称，导致 sys_column 未绑定到参数设置页面，
 * 动态查询栏无法生成字段。参数设置页面 ID 按系统页面迁移约定为 106。
 * 本脚本可重复执行，不会覆盖已有列或扩大角色列权限。
 */
set names utf8mb4;
set @parameter_page_id := 106;

insert into sys_column(page_id, column_code, column_name, data_type, order_num, status,
                       `create_by`, `create_time`, `update_by`, `update_time`, remark)
select page_info.page_id,
       inventory.column_code,
       inventory.column_name,
       inventory.data_type,
       inventory.order_num,
       '0',
       'system',
       sysdate(),
       '',
       null,
       '参数设置页面列权限元数据修复'
from (
         select 'configId' column_code, '参数编号' column_name, 'NUMBER' data_type, 1 order_num
         union all
         select 'configName', '参数名称', 'STRING', 2
         union all
         select 'configKey', '参数键名', 'STRING', 3
         union all
         select 'configValue', '参数键值', 'STRING', 4
         union all
         select 'configType', '系统内置', 'ENUM', 5
         union all
         select 'remark', '备注', 'STRING', 6
         union all
         select 'createTime', '创建时间', 'DATETIME', 7
         union all
         select 'createBy', '创建人', 'STRING', 11
         union all
         select 'updateBy', '更新人', 'STRING', 12
         union all
         select 'updateTime', '更新时间', 'DATETIME', 13
     ) inventory
         join sys_page page_info
              on page_info.page_id = @parameter_page_id
                  and page_info.status = '0'
         join sys_menu_page menu_page on menu_page.page_id = @parameter_page_id
         join sys_system_menu system_menu on system_menu.menu_id = menu_page.menu_id
         join sys_system system_info
              on system_info.system_id = system_menu.system_id
                  and system_info.system_code = 'system'
                  and system_info.status = '0'
where not exists (
    select 1
    from sys_column existing
    where existing.page_id = @parameter_page_id
      and existing.column_code = inventory.column_code
);

update sys_column column_info
    join (
        select 'configId' column_code, '参数编号' column_name, 'NUMBER' data_type, 1 order_num
        union all select 'configName', '参数名称', 'STRING', 2
        union all select 'configKey', '参数键名', 'STRING', 3
        union all select 'configValue', '参数键值', 'STRING', 4
        union all select 'configType', '系统内置', 'ENUM', 5
        union all select 'remark', '备注', 'STRING', 6
        union all select 'createTime', '创建时间', 'DATETIME', 7
        union all select 'createBy', '创建人', 'STRING', 11
        union all select 'updateBy', '更新人', 'STRING', 12
        union all select 'updateTime', '更新时间', 'DATETIME', 13
    ) inventory on inventory.column_code = column_info.column_code
set column_info.column_name = inventory.column_name,
    column_info.data_type = inventory.data_type,
    column_info.order_num = inventory.order_num,
    column_info.status = '0',
    column_info.update_by = 'system',
    column_info.update_time = sysdate()
where column_info.page_id = @parameter_page_id;
