/*
 * 将页面状态列和性别列统一绑定到公共枚举接口可识别的枚举类。
 */
set names utf8mb4;
start transaction;

update sys_column
set data_type   = 'ENUM',
    data_source = 'CommonStatus',
    update_by   = 'system',
    update_time = sysdate()
where lower(column_code) = 'status';

update sys_column page_column
    join sys_page page
on page.page_id = page_column.page_id
    set page_column.data_type = 'ENUM', page_column.data_source = 'BusinessStatus', page_column.update_by = 'system', page_column.update_time = sysdate()
where lower (page_column.column_code) = 'status'
  and page.page_name in ('操作日志'
    , '登录日志');

update sys_column
set data_type   = 'ENUM',
    data_source = 'UserSex',
    update_by   = 'system',
    update_time = sysdate()
where lower(column_code) in ('sex', 'gender')
   or column_name = '性别';

commit;

select column_id, page_id, column_code, column_name, data_type, data_source
from sys_column
where lower(column_code) in ('status', 'sex', 'gender')
   or column_name = '性别'
order by page_id, order_num, column_id;
