-- 发起流程分类入口与流程定义图标增量迁移。
-- 仅添加图标字段及其列资源，不修改菜单绑定或既有角色授权。
set names utf8mb4;
set @workflow_icon_ddl = (
    select if(count(*) = 0,
        'alter table wf_business_definition add column icon varchar(512) not null default '''' comment ''发起流程图标：内置编码、字符或图片地址'' after definition_name',
        'select ''wf_business_definition.icon already exists'' as migration_status')
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition' and column_name = 'icon'
);
prepare workflow_icon_statement from @workflow_icon_ddl;
execute workflow_icon_statement;
deallocate prepare workflow_icon_statement;

start transaction;
insert into sys_column(page_id, parent_id, column_code, column_name, data_type, order_num,
                       status, create_by, create_time, remark)
select p.page_id, 0, 'icon', '流程图标', 'STRING', 6, '0', 'system', sysdate(),
       '发起流程入口图标配置'
from sys_page p
where p.route_name = 'workflow-business-types'
  and not exists (select 1 from sys_column c where c.page_id = p.page_id and c.column_code = 'icon');
commit;
