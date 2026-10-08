-- 工作流业务类型已改为由工作流服务内的 WorkflowBusinessTypeEnum 统一定义。
-- 本兼容脚本将历史动态查询数据源切换为枚举，并清理不再使用的系统字典。
update sys_column column_info
join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.data_type = 'ENUM',
    column_info.data_source = 'WorkflowBusinessTypeEnum',
    column_info.data_source_params = null,
    column_info.update_by = 'system',
    column_info.update_time = sysdate(),
    column_info.remark = '工作流业务类型后端枚举下拉'
where page_info.route_name in (
    'workflow-business-types',
    'workflow-forms',
    'workflow-processes',
    'workflow-start',
    'workflow-applications',
    'workflow-tasks'
)
  and column_info.column_code = 'businessType';

delete from sys_dict_data
where dict_type = 'workflow_business_type';

delete from sys_dict_type
where dict_type = 'workflow_business_type';

commit;
