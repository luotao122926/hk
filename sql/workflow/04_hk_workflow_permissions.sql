/*
 * 工作流系统、菜单、页面、按钮和列资源。
 * 使用稳定编码定位资源，可重复执行；不自动扩大任何角色权限。
 */
set names utf8mb4;
start transaction;

insert into sys_system(system_code, system_name, icon, path, order_num, status, create_by, create_time, remark)
select 'workflow', '工作流', 'workflow', '/workflow',
       coalesce((select max(order_num) + 1 from sys_system system_info), 1),
       '0', 'system', sysdate(), '中心工作流管理与审批入口'
where not exists (select 1 from sys_system where system_code = 'workflow');

set @workflow_system_id := (select system_id from sys_system where system_code = 'workflow' limit 1);

insert into sys_menu(menu_name, parent_id, order_num, path, is_frame, is_cache,
                     visible, status, icon, create_by, create_time, remark)
select '工作流管理', 0, 1, 'workflow-management', 1, 0,
       '0', '0', 'workflow', 'system', sysdate(), '工作流管理目录'
where not exists (select 1 from sys_menu where parent_id = 0 and path = 'workflow-management');

set @workflow_menu_id := (
    select menu_id from sys_menu where parent_id = 0 and path = 'workflow-management'
    order by menu_id limit 1
);

insert ignore into sys_system_menu(system_id, menu_id)
values (@workflow_system_id, @workflow_menu_id);

drop temporary table if exists tmp_workflow_page;
create temporary table tmp_workflow_page (
    route_name varchar(50) not null primary key,
    page_name varchar(50) not null,
    path varchar(200) not null,
    component varchar(255) not null,
    order_num int not null,
    icon varchar(100) not null
);

insert into tmp_workflow_page(route_name, page_name, path, component, order_num, icon)
values ('workflow-business-types', '流程定义', 'workflow/business-types', 'hk-workflow/business-types/index', 1, 'workflow'),
       ('workflow-forms', '表单设计', 'workflow/forms', 'hk-workflow/forms/index', 2, 'form-input'),
       ('workflow-processes', '流程设计', 'workflow/processes', 'hk-workflow/processes/index', 3, 'git-branch'),
       ('workflow-start', '发起流程', 'workflow/start', 'hk-workflow/start/index', 4, 'circle-play'),
       ('workflow-applications', '我的申请', 'workflow/applications', 'hk-workflow/applications/index', 5, 'files'),
       ('workflow-tasks', '任务中心', 'workflow/tasks', 'hk-workflow/tasks/index', 6, 'list-checks'),
       ('workflow-outbox', '事件投递', 'workflow/outbox', 'hk-workflow/outbox/index', 8, 'send');

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0, definition.page_name, definition.order_num, definition.path, definition.component, '',
       definition.route_name, 1, 0, '0', '0', definition.icon, 'system', sysdate(),
       concat(definition.page_name, '页面')
from tmp_workflow_page definition
where not exists (select 1 from sys_page page_info
                  where page_info.route_name = definition.route_name or page_info.path = definition.path);

update sys_page page_info
    join tmp_workflow_page definition on definition.route_name = page_info.route_name
set page_info.page_name = definition.page_name,
    page_info.order_num = definition.order_num,
    page_info.path = definition.path,
    page_info.component = definition.component,
    page_info.icon = definition.icon,
    page_info.status = '0',
    page_info.visible = '0',
    page_info.update_by = 'system',
    page_info.update_time = sysdate();

insert ignore into sys_menu_page(menu_id, page_id)
select @workflow_menu_id, page_info.page_id
from sys_page page_info
         join tmp_workflow_page definition on definition.route_name = page_info.route_name;

drop temporary table if exists tmp_workflow_button;
create temporary table tmp_workflow_button (
    route_name varchar(50) not null,
    btn_name varchar(50) not null,
    order_num int not null,
    primary key (route_name, btn_name)
);

insert into tmp_workflow_button(route_name, btn_name, order_num)
values ('workflow-business-types', '查询', 1), ('workflow-business-types', '新增', 2),
       ('workflow-business-types', '修改', 3), ('workflow-business-types', '启用', 4),
       ('workflow-business-types', '停用', 5), ('workflow-business-types', '表单设计', 6),
       ('workflow-business-types', '流程设计', 7), ('workflow-business-types', '查看版本', 8),
       ('workflow-business-types', '联合发布', 9),
       ('workflow-forms', '查询', 1), ('workflow-forms', '保存草稿', 2),
       ('workflow-processes', '查询', 1), ('workflow-processes', '保存草稿', 2),
       ('workflow-processes', '联合发布', 3),
       ('workflow-start', '查询', 1),
       ('workflow-applications', '查询', 1), ('workflow-applications', '查看详情', 2),
       ('workflow-tasks', '查询', 1), ('workflow-tasks', '同意', 2),
       ('workflow-tasks', '拒绝', 3), ('workflow-tasks', '退回', 4),
       ('workflow-tasks', '转办', 5), ('workflow-tasks', '委派', 6),
       ('workflow-outbox', '查询', 1), ('workflow-outbox', '人工重投', 2);

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select page_info.page_id, definition.btn_name, definition.order_num, '0', 'system', sysdate(),
       concat(page_info.page_name, definition.btn_name, '按钮')
from tmp_workflow_button definition
         join sys_page page_info on page_info.route_name = definition.route_name
where not exists (select 1 from sys_btn button_info
                  where button_info.page_id = page_info.page_id and button_info.btn_name = definition.btn_name);

drop temporary table if exists tmp_workflow_column;
create temporary table tmp_workflow_column (
    route_name varchar(50) not null,
    column_code varchar(64) not null,
    column_name varchar(100) not null,
    data_type varchar(20) not null,
    order_num int not null,
    primary key (route_name, column_code)
);

insert into tmp_workflow_column(route_name, column_code, column_name, data_type, order_num)
values ('workflow-business-types', 'businessType', '业务类型', 'STRING', 1),
       ('workflow-business-types', 'businessName', '业务名称', 'STRING', 2),
       ('workflow-business-types', 'currentFormVersionNo', '表单版本', 'NUMBER', 3),
       ('workflow-business-types', 'currentProcessVersionNo', '流程版本', 'NUMBER', 4),
       ('workflow-business-types', 'extensionService', '扩展服务', 'STRING', 5),
       ('workflow-business-types', 'status', '状态', 'ENUM', 6),
       ('workflow-applications', 'title', '申请标题', 'STRING', 1),
       ('workflow-applications', 'businessType', '业务类型', 'STRING', 2),
       ('workflow-applications', 'businessId', '业务标识', 'STRING', 3),
       ('workflow-applications', 'status', '状态', 'ENUM', 4),
       ('workflow-applications', 'submittedAt', '提交时间', 'DATETIME', 5),
       ('workflow-tasks', 'title', '申请标题', 'STRING', 1),
       ('workflow-tasks', 'businessType', '业务类型', 'STRING', 2),
       ('workflow-tasks', 'taskName', '当前节点', 'STRING', 3),
       ('workflow-tasks', 'applicantName', '申请人', 'STRING', 4),
       ('workflow-tasks', 'status', '状态', 'ENUM', 5),
       ('workflow-outbox', 'applicationId', '申请标识', 'NUMBER', 1),
       ('workflow-outbox', 'eventType', '事件类型', 'ENUM', 2),
       ('workflow-outbox', 'targetService', '目标服务', 'STRING', 3),
       ('workflow-outbox', 'status', '投递状态', 'ENUM', 4),
       ('workflow-outbox', 'retryCount', '重试次数', 'NUMBER', 5),
       ('workflow-outbox', 'lastError', '最近错误', 'STRING', 6);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       data_source_params, order_num, status, create_by, create_time, remark)
select page_info.page_id, 0, definition.column_code, definition.column_name, definition.data_type,
       null, null, definition.order_num, '0', 'system', sysdate(), concat(page_info.page_name, '页面列权限')
from tmp_workflow_column definition
         join sys_page page_info on page_info.route_name = definition.route_name
where not exists (select 1 from sys_column column_info
                  where column_info.page_id = page_info.page_id and column_info.column_code = definition.column_code);

drop temporary table if exists tmp_workflow_column;
drop temporary table if exists tmp_workflow_button;
drop temporary table if exists tmp_workflow_page;
commit;
