/*
 * 注册任务管理菜单、Job 页面、按钮和列资源。
 *
 * 1. 使用稳定业务键定位资源，可重复执行；
 * 2. 复用既有 jobs 页面，保留现有页面及按钮/列角色授权；
 * 3. 仅迁移已有授权的菜单上下文，不向其他角色自动授权。
 */
set names utf8mb4;
start transaction;

set
@job_system_id := (
    select system_id
    from sys_system
    where system_code = 'system'
    order by system_id
    limit 1
);

set
@job_menu_id := (
    select menu_info.menu_id
    from sys_menu menu_info
             left join sys_system_menu system_menu
                       on system_menu.menu_id = menu_info.menu_id
                           and system_menu.system_id = @job_system_id
    where menu_info.parent_id = 0
      and (menu_info.path = 'job-management' or menu_info.menu_name = '任务管理')
    order by case when system_menu.system_id is not null then 0 else 1 end,
             case when menu_info.path = 'job-management' then 0 else 1 end,
             menu_info.menu_id
    limit 1
);

set
@job_menu_order_num := coalesce(
    (select order_num from sys_menu where menu_id = @job_menu_id),
    (select coalesce(max(order_num), 0) + 1 from sys_menu where parent_id = 0),
    1
);

insert into sys_menu(menu_name, parent_id, order_num, path, is_frame, is_cache,
                     visible, status, icon, create_by, create_time, remark)
select '任务管理',
       0,
       @job_menu_order_num,
       'job-management',
       1,
       0,
       '0',
       '0',
       'calendar-clock',
       'system',
       sysdate(),
       '任务调度管理目录'
where @job_system_id is not null
  and @job_menu_id is null;

set
@job_menu_inserted := row_count();
set
@job_menu_id := case
    when @job_menu_id is not null then @job_menu_id
    when @job_menu_inserted = 1 then last_insert_id()
    else null
end;

update sys_menu
set menu_name   = '任务管理',
    parent_id   = 0,
    order_num   = @job_menu_order_num,
    path        = 'job-management',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'calendar-clock',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '任务调度管理目录'
where menu_id = @job_menu_id;

insert
ignore into sys_system_menu(system_id, menu_id)
select @job_system_id, @job_menu_id
where @job_system_id is not null
  and @job_menu_id is not null;

drop
temporary table if exists tmp_job_page;
create
temporary table tmp_job_page
(
    route_name varchar(50)  not null primary key,
    page_name  varchar(50)  not null,
    path       varchar(200) not null,
    component  varchar(255) not null,
    order_num  int          not null,
    icon       varchar(100) not null,
    remark     varchar(500) not null
);

insert into tmp_job_page(route_name, page_name, path, component, order_num, icon, remark)
values ('jobs', '定时任务', 'job/tasks', 'hk-job/jobs/index', 1, 'timer', '定时任务调度管理页面'),
       ('executors', '执行器管理', 'job/executors', 'hk-job/executors/index', 2, 'server-cog',
        '任务执行器管理页面'),
       ('logs', '运行日志', 'job/logs', 'hk-job/logs/index', 3, 'scroll-text', '任务运行日志页面');

/* 定时任务页优先复用历史 jobs 页面，避免改变 page_id 和既有角色授权。 */
insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       definition.page_name,
       definition.order_num,
       definition.path,
       definition.component,
       '',
       definition.route_name,
       1,
       0,
       '0',
       '0',
       definition.icon,
       'system',
       sysdate(),
       definition.remark
from tmp_job_page definition
where @job_system_id is not null
  and not exists (select 1
                  from sys_page page_info
                  where page_info.route_name = definition.route_name
                     or page_info.path = definition.path
                     or (definition.route_name = 'jobs' and page_info.page_name = '定时任务'));

drop
temporary table if exists tmp_job_resolved_page;
create
temporary table tmp_job_resolved_page
(
    route_name varchar(50) not null primary key,
    page_id    bigint      not null
);

insert into tmp_job_resolved_page(route_name, page_id)
select definition.route_name, min(page_info.page_id)
from tmp_job_page definition
         join sys_page page_info
              on page_info.route_name = definition.route_name
                  or page_info.path = definition.path
                  or (definition.route_name = 'jobs' and page_info.page_name = '定时任务')
group by definition.route_name;

update sys_page page_info
    join tmp_job_resolved_page resolved on resolved.page_id = page_info.page_id
    join tmp_job_page definition on definition.route_name = resolved.route_name
set page_info.parent_id   = 0,
    page_info.page_name   = definition.page_name,
    page_info.order_num   = definition.order_num,
    page_info.path        = definition.path,
    page_info.component   = definition.component,
    page_info.`query`     = '',
    page_info.route_name  = definition.route_name,
    page_info.is_frame    = 1,
    page_info.is_cache    = 0,
    page_info.visible     = '0',
    page_info.status      = '0',
    page_info.icon        = definition.icon,
    page_info.update_by   = 'system',
    page_info.update_time = sysdate(),
    page_info.remark      = definition.remark;

drop
temporary table if exists tmp_job_button;
create
temporary table tmp_job_button
(
    route_name varchar(50) not null,
    btn_name   varchar(50) not null,
    order_num  int         not null,
    primary key (route_name, btn_name)
);

insert into tmp_job_button(route_name, btn_name, order_num)
values ('jobs', '新增', 1),
       ('jobs', '查询', 2),
       ('jobs', '重置', 3),
       ('jobs', '编辑', 4),
       ('jobs', '执行', 5),
       ('jobs', '启动', 6),
       ('jobs', '停止', 7),
       ('jobs', '删除', 8),
       ('executors', '新增', 1),
       ('executors', '编辑', 2),
       ('executors', '删除', 3),
       ('logs', '查询', 1),
       ('logs', '终止', 2);

/* 兼容旧版“新增任务/新增执行器”按钮，优先原位改名以保留按钮标识和角色授权。 */
update sys_btn legacy_button
    join tmp_job_resolved_page resolved on resolved.page_id = legacy_button.page_id
    left join sys_btn current_button
              on current_button.page_id = legacy_button.page_id and current_button.btn_name = '新增'
set legacy_button.btn_name     = '新增',
    legacy_button.update_by   = 'system',
    legacy_button.update_time = sysdate()
where current_button.btn_id is null
  and ((resolved.route_name = 'jobs' and legacy_button.btn_name = '新增任务')
    or (resolved.route_name = 'executors' and legacy_button.btn_name = '新增执行器'));

/* 新旧按钮同时存在时，先把旧按钮授权合并到新按钮，后续清理旧按钮。 */
insert ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select role_button.role_id,
       role_button.system_id,
       role_button.menu_id,
       role_button.page_id,
       current_button.btn_id
from sys_role_btn role_button
         join sys_btn legacy_button on legacy_button.btn_id = role_button.btn_id
         join tmp_job_resolved_page resolved on resolved.page_id = legacy_button.page_id
         join sys_btn current_button
              on current_button.page_id = legacy_button.page_id and current_button.btn_name = '新增'
where (resolved.route_name = 'jobs' and legacy_button.btn_name = '新增任务')
   or (resolved.route_name = 'executors' and legacy_button.btn_name = '新增执行器');

drop
temporary table if exists tmp_job_column;
create
temporary table tmp_job_column
(
    route_name  varchar(50)  not null,
    column_code varchar(64)  not null,
    column_name varchar(100) not null,
    data_type   varchar(20)  not null,
    order_num   int          not null,
    primary key (route_name, column_code)
);

insert into tmp_job_column(route_name, column_code, column_name, data_type, order_num)
values ('jobs', 'id', '任务编号', 'NUMBER', 1),
       ('jobs', 'jobGroup', '执行器', 'NUMBER', 2),
       ('jobs', 'name', '任务名称', 'STRING', 3),
       ('jobs', 'author', '负责人', 'STRING', 4),
       ('jobs', 'scheduleType', '调度类型', 'ENUM', 5),
       ('jobs', 'scheduleConf', '调度配置', 'STRING', 6),
       ('jobs', 'executorRouteStrategy', '路由策略', 'ENUM', 7),
       ('jobs', 'executorHandler', 'JobHandler', 'STRING', 8),
       ('jobs', 'executorParam', '任务参数', 'STRING', 9),
       ('jobs', 'executorBlockStrategy', '阻塞策略', 'ENUM', 10),
       ('jobs', 'executorTimeout', '任务超时', 'NUMBER', 11),
       ('jobs', 'executorFailRetryCount', '失败重试次数', 'NUMBER', 12),
       ('jobs', 'triggerStatus', '运行状态', 'NUMBER', 13),
       ('jobs', 'triggerNextTime', '下次执行时间', 'DATETIME', 14),

       ('executors', 'id', '执行器编号', 'NUMBER', 1),
       ('executors', 'appname', 'AppName', 'STRING', 2),
       ('executors', 'name', '执行器名称', 'STRING', 3),
       ('executors', 'addressType', '注册方式', 'NUMBER', 4),
       ('executors', 'addressList', '地址列表', 'STRING', 5),
       ('executors', 'accessToken', '访问令牌', 'STRING', 6),
       ('executors', 'updateTime', '更新时间', 'DATETIME', 7),

       ('logs', 'id', '日志编号', 'NUMBER', 1),
       ('logs', 'jobGroup', '执行器', 'NUMBER', 2),
       ('logs', 'jobId', '任务编号', 'NUMBER', 3),
       ('logs', 'logStatus', '日志状态', 'NUMBER', 4),
       ('logs', 'filterTime', '时间范围', 'DATA_INTERVAL', 5),
       ('logs', 'triggerTime', '触发时间', 'DATETIME', 6),
       ('logs', 'triggerCode', '触发结果', 'NUMBER', 7),
       ('logs', 'handleTime', '处理时间', 'DATETIME', 8),
       ('logs', 'handleCode', '处理结果', 'NUMBER', 9);

alter table tmp_job_column
    add column data_source varchar(255) null,
    add column data_source_params varchar(2000) null;

update tmp_job_column
set data_type          = 'API',
    data_source        = '/job/jobgroup/options',
    data_source_params = null
where column_code = 'jobGroup'
  and route_name in ('jobs', 'logs');

update tmp_job_column
set data_source = case column_code
                      when 'scheduleType' then 'ScheduleTypeEnum'
                      when 'executorRouteStrategy' then 'ExecutorRouteStrategyEnum'
                      when 'executorBlockStrategy' then 'ExecutorBlockStrategyEnum'
    end,
    data_source_params = null
where route_name = 'jobs'
  and column_code in ('scheduleType', 'executorRouteStrategy', 'executorBlockStrategy');

/* 保存当前授权，仅用于把已有授权移动到任务管理菜单上下文。 */
drop
temporary table if exists tmp_job_role_page;
create
temporary table tmp_job_role_page
(
    role_id   bigint not null,
    system_id bigint not null,
    menu_id   bigint not null,
    page_id   bigint not null,
    primary key (role_id, system_id, menu_id, page_id)
);

insert
ignore into tmp_job_role_page(role_id, system_id, menu_id, page_id)
select role_page.role_id, role_page.system_id, role_page.menu_id, role_page.page_id
from sys_role_page role_page
         join tmp_job_resolved_page resolved on resolved.page_id = role_page.page_id
where role_page.system_id = @job_system_id;

drop
temporary table if exists tmp_job_role_button;
create
temporary table tmp_job_role_button
(
    role_id bigint not null,
    page_id bigint not null,
    btn_id  bigint not null,
    primary key (role_id, page_id, btn_id)
);

insert
ignore into tmp_job_role_button(role_id, page_id, btn_id)
select role_button.role_id, role_button.page_id, role_button.btn_id
from sys_role_btn role_button
         join tmp_job_resolved_page resolved on resolved.page_id = role_button.page_id
         join sys_btn button_info on button_info.btn_id = role_button.btn_id
         join tmp_job_button definition
              on definition.route_name = resolved.route_name
                  and definition.btn_name = button_info.btn_name
where role_button.system_id = @job_system_id;

drop
temporary table if exists tmp_job_role_column;
create
temporary table tmp_job_role_column
(
    role_id   bigint not null,
    page_id   bigint not null,
    column_id bigint not null,
    primary key (role_id, page_id, column_id)
);

insert
ignore into tmp_job_role_column(role_id, page_id, column_id)
select role_column.role_id, role_column.page_id, role_column.column_id
from sys_role_column role_column
         join tmp_job_resolved_page resolved on resolved.page_id = role_column.page_id
         join sys_column column_info on column_info.column_id = role_column.column_id
         join tmp_job_column definition
              on definition.route_name = resolved.route_name
                  and definition.column_code = column_info.column_code
where role_column.system_id = @job_system_id;

/* 清理页面不再声明的按钮及其角色授权。 */
delete role_button
from sys_role_btn role_button
         join sys_btn button_info on button_info.btn_id = role_button.btn_id
         join tmp_job_resolved_page resolved on resolved.page_id = button_info.page_id
         left join tmp_job_button definition
                   on definition.route_name = resolved.route_name
                       and definition.btn_name = button_info.btn_name
where definition.btn_name is null;

delete button_info
from sys_btn button_info
         join tmp_job_resolved_page resolved on resolved.page_id = button_info.page_id
         left join tmp_job_button definition
                   on definition.route_name = resolved.route_name
                       and definition.btn_name = button_info.btn_name
where definition.btn_name is null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select resolved.page_id,
       definition.btn_name,
       definition.order_num,
       '0',
       'system',
       sysdate(),
       concat(page_definition.page_name, definition.btn_name, '按钮')
from tmp_job_button definition
         join tmp_job_resolved_page resolved on resolved.route_name = definition.route_name
         join tmp_job_page page_definition on page_definition.route_name = definition.route_name
where not exists (select 1
                  from sys_btn button_info
                  where button_info.page_id = resolved.page_id
                    and button_info.btn_name = definition.btn_name);

update sys_btn button_info
    join tmp_job_resolved_page resolved on resolved.page_id = button_info.page_id
    join tmp_job_button definition
         on definition.route_name = resolved.route_name and definition.btn_name = button_info.btn_name
    join tmp_job_page page_definition on page_definition.route_name = definition.route_name
set button_info.order_num   = definition.order_num,
    button_info.status      = '0',
    button_info.update_by   = 'system',
    button_info.update_time = sysdate(),
    button_info.remark      = concat(page_definition.page_name, definition.btn_name, '按钮');

/* 清理页面不再声明的列及其角色授权。 */
delete role_column
from sys_role_column role_column
         join sys_column column_info on column_info.column_id = role_column.column_id
         join tmp_job_resolved_page resolved on resolved.page_id = column_info.page_id
         left join tmp_job_column definition
                   on definition.route_name = resolved.route_name
                       and definition.column_code = column_info.column_code
where definition.column_code is null;

delete column_info
from sys_column column_info
         join tmp_job_resolved_page resolved on resolved.page_id = column_info.page_id
         left join tmp_job_column definition
                   on definition.route_name = resolved.route_name
                       and definition.column_code = column_info.column_code
where definition.column_code is null;

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source, data_source_params,
                       order_num, status, create_by, create_time, remark)
select resolved.page_id,
       0,
       definition.column_code,
       definition.column_name,
       definition.data_type,
       definition.data_source,
       definition.data_source_params,
       definition.order_num,
       '0',
       'system',
       sysdate(),
       concat(page_definition.page_name, '页面列权限')
from tmp_job_column definition
         join tmp_job_resolved_page resolved on resolved.route_name = definition.route_name
         join tmp_job_page page_definition on page_definition.route_name = definition.route_name
where not exists (select 1
                  from sys_column column_info
                  where column_info.page_id = resolved.page_id
                    and column_info.column_code = definition.column_code);

update sys_column column_info
    join tmp_job_resolved_page resolved on resolved.page_id = column_info.page_id
    join tmp_job_column definition
         on definition.route_name = resolved.route_name and definition.column_code = column_info.column_code
    join tmp_job_page page_definition on page_definition.route_name = definition.route_name
set column_info.parent_id   = 0,
    column_info.column_name = definition.column_name,
    column_info.data_type   = definition.data_type,
    column_info.data_source = definition.data_source,
    column_info.data_source_params = definition.data_source_params,
    column_info.order_num   = definition.order_num,
    column_info.status      = '0',
    column_info.update_by   = 'system',
    column_info.update_time = sysdate(),
    column_info.remark      = concat(page_definition.page_name, '页面列权限');

/* 页面仅保留在任务管理菜单下。 */
delete menu_page
from sys_menu_page menu_page
         join sys_system_menu system_menu on system_menu.menu_id = menu_page.menu_id
         join tmp_job_resolved_page resolved on resolved.page_id = menu_page.page_id
where system_menu.system_id = @job_system_id
  and menu_page.menu_id <> @job_menu_id;

insert
ignore into sys_menu_page(menu_id, page_id)
select @job_menu_id, resolved.page_id
from tmp_job_resolved_page resolved
where @job_menu_id is not null;

/* 只迁移已经拥有页面权限的角色，不给其他角色新增权限。 */
delete role_button
from sys_role_btn role_button
         join tmp_job_resolved_page resolved on resolved.page_id = role_button.page_id
where role_button.system_id = @job_system_id;

delete role_column
from sys_role_column role_column
         join tmp_job_resolved_page resolved on resolved.page_id = role_column.page_id
where role_column.system_id = @job_system_id;

delete role_page
from sys_role_page role_page
         join tmp_job_resolved_page resolved on resolved.page_id = role_page.page_id
where role_page.system_id = @job_system_id;

insert
ignore into sys_role_menu(role_id, system_id, menu_id)
select distinct saved.role_id, @job_system_id, @job_menu_id
from tmp_job_role_page saved
where @job_system_id is not null
  and @job_menu_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select distinct saved.role_id, @job_system_id, @job_menu_id, saved.page_id
from tmp_job_role_page saved
where @job_system_id is not null
  and @job_menu_id is not null;

insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select saved.role_id, @job_system_id, @job_menu_id, saved.page_id, saved.btn_id
from tmp_job_role_button saved
         join sys_btn button_info
              on button_info.btn_id = saved.btn_id and button_info.page_id = saved.page_id
where @job_system_id is not null
  and @job_menu_id is not null;

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select saved.role_id, @job_system_id, @job_menu_id, saved.page_id, saved.column_id
from tmp_job_role_column saved
         join sys_column column_info
              on column_info.column_id = saved.column_id and column_info.page_id = saved.page_id
where @job_system_id is not null
  and @job_menu_id is not null;

drop
temporary table if exists tmp_job_role_column;
drop
temporary table if exists tmp_job_role_button;
drop
temporary table if exists tmp_job_role_page;
drop
temporary table if exists tmp_job_column;
drop
temporary table if exists tmp_job_button;
drop
temporary table if exists tmp_job_resolved_page;
drop
temporary table if exists tmp_job_page;

commit;

select @job_system_id system_id,
       @job_menu_id   menu_id,
       (select count(*)
        from sys_menu_page menu_page
        where menu_page.menu_id = @job_menu_id) page_count;
