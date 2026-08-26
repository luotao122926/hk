-- 物料规格页面新增物料类型、物料来源列权限。
set names utf8mb4;
start transaction;

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select page.page_id,
       0,
       definition.column_code,
       definition.column_name,
       definition.data_type,
       null,
       definition.order_num,
       '0',
       'system',
       current_timestamp,
       concat(page.page_name, '页面列权限')
from sys_page page
         join (
             select 'materialType' column_code, '物料类型' column_name, 'STRING' data_type, 5 order_num
             union all
             select 'materialSource', '物料来源', 'STRING', 6
         ) definition on 1 = 1
where page.route_name = 'item-specifications'
  and not exists (
      select 1
      from sys_column page_column
      where page_column.page_id = page.page_id
        and page_column.column_code = definition.column_code
  );

update sys_column page_column
join sys_page page on page.page_id = page_column.page_id
set page_column.order_num = case page_column.column_code
                                when 'specification' then 7
                                when 'specificationData' then 8
                                when 'status' then 9
                                when 'createBy' then 10
                                when 'createTime' then 11
                                when 'updateBy' then 12
                                when 'updateTime' then 13
                                when 'remark' then 14
                                else page_column.order_num
                            end
where page.route_name = 'item-specifications'
  and page_column.column_code in ('specification', 'specificationData', 'status', 'createBy',
                                  'createTime', 'updateBy', 'updateTime', 'remark');

commit;
