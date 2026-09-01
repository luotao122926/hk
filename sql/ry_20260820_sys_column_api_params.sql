/**
 * 页面列增加 API 数据来源参数配置。
 */
set
@column_exists = (
    select count(1)
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_column'
      and column_name = 'data_source_params'
);

set
@add_column_sql = if(
    @column_exists = 0,
    'alter table sys_column add column data_source_params text null comment ''API数据来源参数配置'' after data_source',
    'select 1'
);

prepare add_column_statement from @add_column_sql;
execute add_column_statement;
deallocate prepare add_column_statement;

/**
 * 系统菜单和页面下拉需要使用当前路由的系统上下文。
 */
update sys_column
set data_source_params = '[{"name":"systemId","source":"CONTEXT","sourceField":"systemId","required":true}]',
    update_by          = 'system',
    update_time        = sysdate()
where data_type = 'API'
  and data_source in ('/system/menu/options', '/system/page/options');

/**
 * 页面下的按钮和列下拉需要使用当前查询对象中的页面标识。
 */
update sys_column
set data_source_params = '[{"name":"pageId","source":"QUERY_FIELD","sourceField":"pageId","required":true}]',
    update_by          = 'system',
    update_time        = sysdate()
where data_type = 'API'
  and data_source in ('/system/btn/options', '/system/column/options');

select column_id,
       page_id,
       column_code,
       data_source,
       data_source_params
from sys_column
where data_type = 'API'
order by page_id, order_num, column_id;
