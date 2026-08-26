-- 物料主数据页面补充优先级及有效期列权限。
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
             select 'priority' column_code, '优先级' column_name, 'NUMBER' data_type, 17 order_num
             union all
             select 'validStartTime', '有效期开始时间', 'DATETIME', 18
             union all
             select 'validEndTime', '有效期结束时间', 'DATETIME', 19
         ) definition on 1 = 1
where page.route_name = 'items'
  and not exists (
      select 1
      from sys_column page_column
      where page_column.page_id = page.page_id
        and page_column.column_code = definition.column_code
  );

update sys_column page_column
join sys_page page on page.page_id = page_column.page_id
set page_column.order_num = case page_column.column_code
                                when 'status' then 20
                                when 'createBy' then 21
                                when 'createTime' then 22
                                when 'updateBy' then 23
                                when 'updateTime' then 24
                                when 'remark' then 25
                                else page_column.order_num
                            end
where page.route_name = 'items'
  and page_column.column_code in ('status', 'createBy', 'createTime', 'updateBy', 'updateTime', 'remark');

commit;
