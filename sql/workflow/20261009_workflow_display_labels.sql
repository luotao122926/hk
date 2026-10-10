-- 工作流中文展示与查询枚举配置；可重复执行，不改动角色授权。
start transaction;

update sys_column c
join sys_page p on p.page_id = c.page_id
set c.data_type = 'ENUM',
    c.data_source = case
        when c.column_code = 'businessType' then 'WorkflowBusinessTypeEnum'
        when c.column_code = 'versionStatus' then 'WorkflowVersionStatus'
        when p.route_name = 'workflow-outbox' then 'WorkflowOutboxStatus'
        else 'WorkflowApplicationStatusEnum'
    end,
    c.data_source_params = null,
    c.update_by = 'system',
    c.update_time = sysdate()
where (c.column_code = 'businessType' and p.route_name in (
           'workflow-business-types', 'workflow-forms', 'workflow-processes',
           'workflow-start', 'workflow-applications', 'workflow-tasks'))
   or (c.column_code = 'status' and p.route_name in (
           'workflow-applications', 'workflow-tasks', 'workflow-outbox'))
   or (c.column_code = 'versionStatus' and p.route_name in (
           'workflow-forms', 'workflow-processes'));

update sys_column c
join sys_page p on p.page_id = c.page_id
set c.status = '1',
    c.remark = '乐观锁版本仅供后端并发校验，不作为展示或查询字段',
    c.update_by = 'system',
    c.update_time = sysdate()
where p.route_name like 'workflow-%'
  and c.column_code in ('version', 'applicationVersion');

commit;
