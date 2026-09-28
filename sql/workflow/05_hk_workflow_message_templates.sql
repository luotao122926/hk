/* 工作流消息模板，仅登记模板，不改变工作流通知通道路由。 */
set names utf8mb4;

insert into sys_message_template(template_code, channel, title, content, version, status,
                                 create_by, create_time, remark)
select 'WORKFLOW_TASK_CREATED', 'LOCAL', '${title}', '您有一条新的流程待办：${title}', 1, '0',
       'system', sysdate(), '工作流待办站内消息'
where not exists (select 1 from sys_message_template
                  where template_code = 'WORKFLOW_TASK_CREATED' and channel = 'LOCAL' and version = 1);

insert into sys_message_template(template_code, channel, title, content, version, status,
                                 create_by, create_time, remark)
select 'WORKFLOW_CC', 'LOCAL', '${title}', '您收到一条流程抄送：${title}', 1, '0',
       'system', sysdate(), '工作流抄送站内消息'
where not exists (select 1 from sys_message_template
                  where template_code = 'WORKFLOW_CC' and channel = 'LOCAL' and version = 1);

insert into sys_message_template(template_code, channel, title, content, version, status,
                                 create_by, create_time, remark)
select 'WORKFLOW_RESULT', 'LOCAL', '${title}', '流程 ${title} 的当前状态为 ${status}', 1, '0',
       'system', sysdate(), '工作流结果站内消息'
where not exists (select 1 from sys_message_template
                  where template_code = 'WORKFLOW_RESULT' and channel = 'LOCAL' and version = 1);
