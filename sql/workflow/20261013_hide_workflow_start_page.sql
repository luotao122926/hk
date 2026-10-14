-- 隐藏所有平台中的“发起流程”入口；保留页面、资源关系、授权及后端提交接口。
-- 在存放 sys_page 的系统数据库执行，可重复执行；执行后重新登录刷新权限缓存。
set names utf8mb4;

start transaction;

update sys_page
set visible = '1',
    update_by = 'system',
    update_time = sysdate()
where binary lower(trim(both '/' from trim(route_name))) = binary 'workflow-start'
   or binary lower(trim(both '/' from trim(path))) = binary 'workflow/start'
   or binary lower(trim(both '/' from trim(component))) = binary 'hk-workflow/start/index';

commit;

-- 校验：命中页面的 visible 应全部为 1（隐藏）。
select page_id, page_name, route_name, path, visible
from sys_page
where binary lower(trim(both '/' from trim(route_name))) = binary 'workflow-start'
   or binary lower(trim(both '/' from trim(path))) = binary 'workflow/start'
   or binary lower(trim(both '/' from trim(component))) = binary 'hk-workflow/start/index';
