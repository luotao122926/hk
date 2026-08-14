/*
 * 删除数据源配置表中的数据库类型字段。
 */
set names utf8mb4;

set @database_type_column_exists := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_data_source_config'
      and column_name = 'database_type'
);

set @drop_database_type_sql := if(
    @database_type_column_exists > 0,
    'alter table sys_data_source_config drop column database_type',
    'select 1'
);

prepare drop_database_type_stmt from @drop_database_type_sql;
execute drop_database_type_stmt;
deallocate prepare drop_database_type_stmt;
