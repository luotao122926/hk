-- 工作流技术 ID 仅用于接口关联、路由和审批操作，不作为展示或查询字段。
-- 可重复执行；保留列记录及角色授权关系，不修改业务数据。
start transaction;

update sys_column c
join sys_page p on p.page_id = c.page_id
set c.status = '1',
    c.remark = '技术标识仅用于后台关联，不作为展示或查询字段',
    c.update_by = 'system',
    c.update_time = sysdate()
where p.route_name like 'workflow-%'
  and c.column_code in ('id', 'applicationId', 'taskId', 'businessId', 'eventId');

commit;
