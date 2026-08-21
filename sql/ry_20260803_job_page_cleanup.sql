/*
 * 定时任务页面资源及无效控制台页面清理。
 */
start transaction;

create
temporary table target_removed_pages(page_id bigint primary key);

insert
ignore into target_removed_pages(page_id)
select page_id
from sys_page
where lower(page_name) in ('表单构建', 'sentinel控制台', 'nacos控制台', 'admin控制台');

delete
rc
from sys_role_column rc
join target_removed_pages target on target.page_id = rc.page_id;

delete
rb
from sys_role_btn rb
join target_removed_pages target on target.page_id = rb.page_id;

delete
rp
from sys_role_page rp
join target_removed_pages target on target.page_id = rp.page_id;

delete
pb
from sys_page_btn pb
join target_removed_pages target on target.page_id = pb.page_id;

delete
mp
from sys_menu_page mp
join target_removed_pages target on target.page_id = mp.page_id;

delete
b
from sys_btn b
join target_removed_pages target on target.page_id = b.page_id;

delete
c
from sys_column c
join target_removed_pages target on target.page_id = c.page_id;

delete
p
from sys_page p
join target_removed_pages target on target.page_id = p.page_id;

drop
temporary table target_removed_pages;

set
@system_id := (
    select system_id
    from sys_system
    where system_type = '0'
    order by system_id
    limit 1
);

set
@monitor_menu_id := (
    select menu_id
    from sys_menu
    where menu_name = '系统监控'
      and menu_type = 'M'
      and status = '0'
    order by menu_id
    limit 1
);

set
@job_page_id := (
    select page_id
    from sys_page
    where page_name = '定时任务'
       or route_name = 'jobs'
    order by case when route_name = 'jobs' then 0 else 1 end, page_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame,
                     is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '定时任务',
       2,
       'jobs',
       'hk-system/jobs/index',
       '',
       'jobs',
       1,
       0,
       '0',
       '0',
       'timer',
       'system',
       sysdate(),
       '定时任务调度管理页面' where @job_page_id is null
  and @system_id is not null
  and @monitor_menu_id is not null;

set
@job_page_inserted := row_count();
set
@job_page_id := case
    when @job_page_id is not null then @job_page_id
    when @job_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set page_name   = '定时任务',
    path        = 'jobs',
    component   = 'hk-system/jobs/index',
    route_name  = 'jobs',
    is_frame    = 1,
    visible     = '0',
    status      = '0',
    icon        = 'timer',
    update_by   = 'system',
    update_time = sysdate()
where page_id = @job_page_id;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @monitor_menu_id,
       @job_page_id where @system_id is not null
  and @monitor_menu_id is not null
  and @job_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select rm.role_id, rm.system_id, rm.menu_id, @job_page_id
from sys_role_menu rm
where rm.system_id = @system_id
  and rm.menu_id = @monitor_menu_id
  and @job_page_id is not null;

commit;
