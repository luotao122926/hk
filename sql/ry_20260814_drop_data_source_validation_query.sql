/*
 * 删除数据源配置表中的连接校验 SQL 字段。
 */
set names utf8mb4;

set
@validation_query_column_exists := (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_data_source_config'
      and column_name = 'validation_query'
);

set
@drop_validation_query_sql := if(
    @validation_query_column_exists > 0,
    'alter table sys_data_source_config drop column validation_query',
    'select 1'
);

prepare drop_validation_query_stmt from @drop_validation_query_sql;
execute drop_validation_query_stmt;
deallocate prepare drop_validation_query_stmt;
