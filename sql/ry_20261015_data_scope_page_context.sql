-- 现有环境执行此迁移；新环境使用 ry_20261014_data_scope.sql。
-- 页面条件改为按 page_id 匹配，已有条件和值保持不变。
-- 部署后清理旧登录缓存并重新登录，重新生成按页面分组的数据权限快照。
set @drop_resource_sql = (
    select if(count(*) > 0,
        'alter table sys_data_scope_column drop column resource_code',
        'select 1')
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_data_scope_column'
      and column_name = 'resource_code'
);
prepare drop_resource_statement from @drop_resource_sql;
execute drop_resource_statement;
deallocate prepare drop_resource_statement;
