-- 工作流模块页面列权限与动态查询字段补齐脚本。
--
-- 适用页面：流程定义、表单设计、流程设计、发起流程、我的申请、任务中心、事件投递。
-- 说明：
-- 1. 仅维护 sys_column，不创建或修改业务表，也不授予角色权限。
-- 2. 依赖对应 sys_page.route_name 已存在；页面不存在时不会插入孤立列。
-- 3. 执行前应确保 sys_column 已完成 page_id、parent_id、data_type、data_source、data_source_params 扩展。
-- 4. 脚本可重复执行，按 page_id + column_code 幂等补齐并同步元数据。

drop temporary table if exists tmp_workflow_all_page_column;
create temporary table tmp_workflow_all_page_column (
    route_name varchar(64) not null,
    column_code varchar(64) not null,
    column_name varchar(100) not null,
    data_type varchar(20) not null,
    data_source varchar(500) null,
    data_source_params varchar(1000) null,
    order_num int not null,
    remark varchar(255) not null,
    primary key (route_name, column_code)
);

insert into tmp_workflow_all_page_column
    (route_name, column_code, column_name, data_type, data_source, data_source_params, order_num, remark)
values
    -- 流程定义
    ('workflow-business-types', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 1, '工作流流程定义列表列'),
    ('workflow-business-types', 'businessName', '业务名称', 'STRING', null, null, 2, '工作流流程定义列表列'),
    ('workflow-business-types', 'formCode', '表单编码', 'STRING', null, null, 3, '工作流流程定义列表列'),
    ('workflow-business-types', 'formName', '表单名称', 'STRING', null, null, 4, '工作流流程定义列表列'),
    ('workflow-business-types', 'processCode', '流程编码', 'STRING', null, null, 5, '工作流流程定义列表列'),
    ('workflow-business-types', 'processName', '流程名称', 'STRING', null, null, 6, '工作流流程定义列表列'),
    ('workflow-business-types', 'currentFormVersionId', '当前表单版本标识', 'NUMBER', null, null, 7, '工作流流程定义关联字段'),
    ('workflow-business-types', 'currentFormVersionNo', '表单版本', 'NUMBER', null, null, 8, '工作流流程定义列表列'),
    ('workflow-business-types', 'currentFormVersionStatus', '表单版本状态', 'ENUM', 'WorkflowVersionStatus', null, 9, '工作流流程定义关联字段'),
    ('workflow-business-types', 'currentProcessVersionId', '当前流程版本标识', 'NUMBER', null, null, 10, '工作流流程定义关联字段'),
    ('workflow-business-types', 'currentProcessVersionNo', '流程版本', 'NUMBER', null, null, 11, '工作流流程定义列表列'),
    ('workflow-business-types', 'currentProcessVersionStatus', '流程版本状态', 'ENUM', 'WorkflowVersionStatus', null, 12, '工作流流程定义关联字段'),
    ('workflow-business-types', 'extensionService', '扩展服务', 'ENUM', 'WorkflowExtensionService', null, 13, '工作流流程定义列表列'),
    ('workflow-business-types', 'titleField', '标题字段', 'STRING', null, null, 14, '工作流流程定义关联字段'),
    ('workflow-business-types', 'status', '状态', 'ARRAY',
     '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', null, 15, '工作流流程定义列表列'),
    ('workflow-business-types', 'version', '乐观锁版本', 'NUMBER', null, null, 16, '工作流流程定义关联字段'),

    -- 表单设计
    ('workflow-forms', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 1, '工作流表单设计列表列'),
    ('workflow-forms', 'businessName', '业务名称', 'STRING', null, null, 2, '工作流表单设计列表列'),
    ('workflow-forms', 'formCode', '表单编码', 'STRING', null, null, 3, '工作流表单设计列表列'),
    ('workflow-forms', 'formName', '表单名称', 'STRING', null, null, 4, '工作流表单设计列表列'),
    ('workflow-forms', 'currentFormVersionNo', '当前版本', 'NUMBER', null, null, 5, '工作流表单设计列表列'),
    ('workflow-forms', 'status', '状态', 'ARRAY',
     '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', null, 6, '工作流表单设计列表列'),

    -- 流程设计
    ('workflow-processes', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 1, '工作流流程设计列表列'),
    ('workflow-processes', 'businessName', '业务名称', 'STRING', null, null, 2, '工作流流程设计列表列'),
    ('workflow-processes', 'processCode', '流程编码', 'STRING', null, null, 3, '工作流流程设计列表列'),
    ('workflow-processes', 'processName', '流程名称', 'STRING', null, null, 4, '工作流流程设计列表列'),
    ('workflow-processes', 'currentProcessVersionNo', '当前版本', 'NUMBER', null, null, 5, '工作流流程设计列表列'),
    ('workflow-processes', 'status', '状态', 'ARRAY',
     '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', null, 6, '工作流流程设计列表列'),

    -- 发起流程
    ('workflow-start', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 1, '工作流发起流程列表列'),
    ('workflow-start', 'businessName', '业务名称', 'STRING', null, null, 2, '工作流发起流程列表列'),
    ('workflow-start', 'currentFormVersionNo', '表单版本', 'NUMBER', null, null, 3, '工作流发起流程列表列'),
    ('workflow-start', 'currentProcessVersionNo', '流程版本', 'NUMBER', null, null, 4, '工作流发起流程列表列'),
    ('workflow-start', 'extensionService', '扩展服务', 'ENUM', 'WorkflowExtensionService', null, 5, '工作流发起流程列表列'),
    ('workflow-start', 'status', '状态', 'ARRAY',
     '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', null, 6, '工作流发起流程过滤字段'),

    -- 我的申请
    ('workflow-applications', 'applicationId', '申请标识', 'STRING', null, null, 1, '工作流我的申请列表列'),
    ('workflow-applications', 'title', '申请标题', 'STRING', null, null, 2, '工作流我的申请列表列'),
    ('workflow-applications', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 3, '工作流我的申请列表列'),
    ('workflow-applications', 'businessId', '业务标识', 'STRING', null, null, 4, '工作流我的申请列表列'),
    ('workflow-applications', 'status', '申请状态', 'ENUM', 'WorkflowApplicationStatus', null, 5, '工作流我的申请列表列'),
    ('workflow-applications', 'applicantName', '申请人', 'STRING', null, null, 6, '工作流我的申请关联字段'),
    ('workflow-applications', 'submittedAt', '提交时间', 'DATETIME', null, null, 7, '工作流我的申请列表列'),
    ('workflow-applications', 'finishedAt', '完成时间', 'DATETIME', null, null, 8, '工作流我的申请列表列'),
    ('workflow-applications', 'version', '申请版本', 'NUMBER', null, null, 9, '工作流我的申请关联字段'),

    -- 任务中心
    ('workflow-tasks', 'taskId', '任务标识', 'STRING', null, null, 1, '工作流任务中心关联字段'),
    ('workflow-tasks', 'applicationId', '申请标识', 'STRING', null, null, 2, '工作流任务中心列表列'),
    ('workflow-tasks', 'nodeCode', '节点编码', 'STRING', null, null, 3, '工作流任务中心列表列'),
    ('workflow-tasks', 'taskName', '当前节点', 'STRING', null, null, 4, '工作流任务中心列表列'),
    ('workflow-tasks', 'businessType', '业务类型', 'ENUM',
     'WorkflowBusinessTypeEnum', null, 5, '工作流任务中心列表列'),
    ('workflow-tasks', 'businessId', '业务标识', 'STRING', null, null, 6, '工作流任务中心列表列'),
    ('workflow-tasks', 'title', '申请标题', 'STRING', null, null, 7, '工作流任务中心列表列'),
    ('workflow-tasks', 'applicantName', '申请人', 'STRING', null, null, 8, '工作流任务中心列表列'),
    ('workflow-tasks', 'status', '流程状态', 'ENUM', 'WorkflowApplicationStatus', null, 9, '工作流任务中心列表列'),
    ('workflow-tasks', 'assignee', '办理人', 'STRING', null, null, 10, '工作流任务中心关联字段'),
    ('workflow-tasks', 'startedAt', '开始时间', 'DATETIME', null, null, 11, '工作流任务中心列表列'),
    ('workflow-tasks', 'completedAt', '完成时间', 'DATETIME', null, null, 12, '工作流任务中心列表列'),
    ('workflow-tasks', 'applicationVersion', '申请版本', 'NUMBER', null, null, 13, '工作流任务中心关联字段'),

    -- 事件投递
    ('workflow-outbox', 'id', '发件箱标识', 'NUMBER', null, null, 1, '工作流事件投递关联字段'),
    ('workflow-outbox', 'applicationId', '申请标识', 'NUMBER', null, null, 2, '工作流事件投递列表列'),
    ('workflow-outbox', 'eventId', '事件标识', 'STRING', null, null, 3, '工作流事件投递列表列'),
    ('workflow-outbox', 'eventType', '事件类型', 'ENUM', 'WorkflowEventType', null, 4, '工作流事件投递列表列'),
    ('workflow-outbox', 'seq', '事件序号', 'NUMBER', null, null, 5, '工作流事件投递列表列'),
    ('workflow-outbox', 'eventVersion', '事件版本', 'NUMBER', null, null, 6, '工作流事件投递关联字段'),
    ('workflow-outbox', 'targetService', '目标服务', 'STRING', null, null, 7, '工作流事件投递列表列'),
    ('workflow-outbox', 'status', '投递状态', 'ENUM', 'WorkflowOutboxStatus', null, 8, '工作流事件投递列表列'),
    ('workflow-outbox', 'retryCount', '重试次数', 'NUMBER', null, null, 9, '工作流事件投递列表列'),
    ('workflow-outbox', 'lastError', '最近错误', 'STRING', null, null, 10, '工作流事件投递列表列'),
    ('workflow-outbox', 'deliveredAt', '投递完成时间', 'DATETIME', null, null, 11, '工作流事件投递关联字段'),
    ('workflow-outbox', 'createTime', '创建时间', 'DATETIME', null, null, 12, '工作流事件投递关联字段');

insert into sys_column
    (page_id, parent_id, column_code, column_name, data_type, data_source,
     data_source_params, order_num, status, create_by, create_time, remark)
select page_info.page_id,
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
       definition.remark
from tmp_workflow_all_page_column definition
         join sys_page page_info on page_info.route_name = definition.route_name
where not exists (
    select 1
    from sys_column column_info
    where column_info.page_id = page_info.page_id
      and column_info.column_code = definition.column_code
);

update sys_column column_info
         join sys_page page_info on page_info.page_id = column_info.page_id
         join tmp_workflow_all_page_column definition
              on definition.route_name = page_info.route_name
             and definition.column_code = column_info.column_code
set column_info.parent_id = 0,
    column_info.column_name = definition.column_name,
    column_info.data_type = definition.data_type,
    column_info.data_source = definition.data_source,
    column_info.data_source_params = definition.data_source_params,
    column_info.order_num = definition.order_num,
    column_info.status = '0',
    column_info.update_by = 'system',
    column_info.update_time = sysdate(),
    column_info.remark = definition.remark;

drop temporary table if exists tmp_workflow_all_page_column;
commit;
