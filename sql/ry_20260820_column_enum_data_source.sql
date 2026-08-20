/*
 * 补齐基础数据页面枚举列的缓存 Key。
 * 枚举缓存由 CommonEnumFactory 按枚举简单类名建立索引。
 */
set names utf8mb4;
start transaction;

update sys_column page_column
    join sys_page page on page.page_id = page_column.page_id
set page_column.data_type = 'ENUM',
    page_column.data_source = 'CommonStatus',
    page_column.update_by = 'system',
    page_column.update_time = sysdate()
where page.route_name in (
    'production-lines',
    'organizations',
    'warehouses',
    'product-groups',
    'items',
    'item-substitutes',
    'item-specifications',
    'product-group-specifications',
    'equipments',
    'tools',
    'customers'
)
  and page_column.column_code = 'status';

update sys_column page_column
    join sys_page page on page.page_id = page_column.page_id
set page_column.data_type = 'ENUM',
    page_column.data_source = 'MaterialCategory',
    page_column.update_by = 'system',
    page_column.update_time = sysdate()
where page.route_name = 'items'
  and page_column.column_code = 'materialCategory';

commit;

select '基础数据枚举列缓存 Key 更新完成' result_message;
