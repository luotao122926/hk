-- 工作流流程定义页的权限列与动态查询字段补齐。
-- 页面组件只读取当前页面的 sys_column 权限元数据，迁移不授予任何角色权限。
insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       data_source_params, order_num, status, create_by, create_time, remark)
select page_info.page_id, 0, definition.column_code, definition.column_name, definition.data_type,
       definition.data_source, null, definition.order_num, '0', 'system', sysdate(), '流程定义页面查询与展示列'
from sys_page page_info
         join (
    select 'businessType' column_code, '业务类型' column_name, 'ENUM' data_type,
           'WorkflowBusinessTypeEnum' data_source, 1 order_num
    union all select 'businessName', '业务名称', 'STRING', null, 2
    union all select 'formCode', '表单编码', 'STRING', null, 3
    union all select 'processCode', '流程编码', 'STRING', null, 4
    union all select 'extensionService', '扩展服务', 'STRING', null, 5
    union all select 'status', '状态', 'ENUM', null, 6
    union all select 'currentFormVersionNo', '表单版本', 'NUMBER', null, 7
    union all select 'currentProcessVersionNo', '流程版本', 'NUMBER', null, 8
) definition
where page_info.route_name = 'workflow-business-types'
  and page_info.status = '0'
  and not exists (
    select 1
    from sys_column column_info
    where column_info.page_id = page_info.page_id
      and column_info.column_code = definition.column_code
  );

-- 保证历史脚本已插入但字段属性不完整时，仍与当前页面契约一致。
update sys_column column_info
join sys_page page_info on page_info.page_id = column_info.page_id
join (
    select 'businessType' column_code, '业务类型' column_name, 'ENUM' data_type,
           'WorkflowBusinessTypeEnum' data_source, 1 order_num
    union all select 'businessName', '业务名称', 'STRING', null, 2
    union all select 'formCode', '表单编码', 'STRING', null, 3
    union all select 'processCode', '流程编码', 'STRING', null, 4
    union all select 'extensionService', '扩展服务', 'STRING', null, 5
    union all select 'status', '状态', 'ENUM', null, 6
    union all select 'currentFormVersionNo', '表单版本', 'NUMBER', null, 7
    union all select 'currentProcessVersionNo', '流程版本', 'NUMBER', null, 8
) definition on definition.column_code = column_info.column_code
set column_info.parent_id = 0,
    column_info.column_name = definition.column_name,
    column_info.data_type = definition.data_type,
    column_info.data_source = definition.data_source,
    column_info.order_num = definition.order_num,
    column_info.status = '0',
    column_info.update_by = 'system',
    column_info.update_time = sysdate(),
    column_info.remark = '流程定义页面查询与展示列'
where page_info.route_name = 'workflow-business-types';

commit;
