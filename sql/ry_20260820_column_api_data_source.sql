/*
 * 将基础数据页面的关联标识列调整为 API 下拉数据源。
 * data_source 保存网关相对路径，接口统一返回 LabelValue 列表。
 */
set names utf8mb4;
start transaction;

update sys_column column_info
    join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.data_type = 'API',
    column_info.data_source = case
        when page_info.route_name in ('production-lines', 'warehouses')
            and column_info.column_code = 'orgId'
            then '/basic-data/organization/options/label-value'
        when page_info.route_name = 'organizations'
            and column_info.column_code = 'parentId'
            then '/basic-data/organization/options/label-value'
        when page_info.route_name in ('items', 'product-group-specifications')
            and column_info.column_code = 'productGroupId'
            then '/basic-data/productGroup/options/label-value'
        when page_info.route_name in ('item-substitutes', 'item-specifications')
            and column_info.column_code in ('itemId', 'substituteItemId')
            then '/basic-data/item/options/label-value'
        else column_info.data_source
    end,
    column_info.update_by = 'system',
    column_info.update_time = sysdate()
where (page_info.route_name in ('production-lines', 'warehouses') and column_info.column_code = 'orgId')
   or (page_info.route_name = 'organizations' and column_info.column_code = 'parentId')
   or (page_info.route_name in ('items', 'product-group-specifications')
       and column_info.column_code = 'productGroupId')
   or (page_info.route_name in ('item-substitutes', 'item-specifications')
       and column_info.column_code in ('itemId', 'substituteItemId'));

commit;

select page_info.route_name,
       column_info.column_code,
       column_info.data_type,
       column_info.data_source
from sys_column column_info
         join sys_page page_info on page_info.page_id = column_info.page_id
where column_info.data_type = 'API'
order by page_info.route_name, column_info.order_num;
