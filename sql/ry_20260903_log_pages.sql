/* 日志管理页面：消息日志、上传文件日志及列定义。仅建立页面资源和菜单页面关系，不授予角色权限。 */
start transaction;

set
@log_menu_id := (select menu_id from sys_menu where menu_name = '日志管理' and menu_type = 'M' order by menu_id limit 1);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame, is_cache, visible,
                     status, icon, create_by, create_time, remark)
select 0,
       '消息日志',
       3,
       'messages',
       'hk-system/messages/index',
       '',
       'messages',
       1,
       0,
       '0',
       '0',
       'message',
       'system',
       sysdate(),
       '消息发送与消费日志' where @log_menu_id is not null and not exists (select 1 from sys_page where route_name = 'messages');

update sys_page
set page_name   = '消息日志',
    remark      = '消息发送与消费日志',
    update_by   = 'system',
    update_time = sysdate()
where route_name = 'messages';

insert
ignore into sys_menu_page(menu_id, page_id)
select @log_menu_id, page_id
from sys_page
where route_name = 'messages'
  and @log_menu_id is not null;

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame, is_cache, visible,
                     status, icon, create_by, create_time, remark)
select 0,
       '上传文件日志',
       4,
       'file-operation-logs',
       'hk-system/file-operation-logs/index',
       '',
       'file-operation-logs',
       1,
       0,
       '0',
       '0',
       'upload',
       'system',
       sysdate(),
       '文件上传、下载及存储操作日志' where @log_menu_id is not null and not exists (select 1 from sys_page where route_name = 'file-operation-logs');

set
@message_page_id := (select page_id from sys_page where route_name = 'messages' order by page_id limit 1);
set
@file_page_id := (select page_id from sys_page where route_name = 'file-operation-logs' order by page_id limit 1);
insert
ignore into sys_menu_page(menu_id, page_id)
select @log_menu_id, @file_page_id where @log_menu_id is not null and @file_page_id is not null;

insert into sys_column(page_id, column_code, column_name, data_type, order_num, status, create_by, create_time, remark)
select @message_page_id,
       v.code,
       v.name,
       v.type,
       v.sort,
       '0',
       'system',
       sysdate(),
       '消息日志返回字段'
from (select 'outboxId' code, '发件箱ID' name, 'NUMBER' type, 1 sort
      union all
      select 'messageId', '消息ID', 'STRING', 2
      union all
      select 'businessType', '业务类型', 'STRING', 3
      union all
      select 'topic', '主题', 'STRING', 4
      union all
      select 'channel', '通道', 'STRING', 5
      union all
      select 'status', '状态', 'ENUM', 6
      union all
      select 'retryCount', '重发次数', 'NUMBER', 7
      union all
      select 'errorMessage', '错误信息', 'STRING', 8
      union all
      select 'consumedTime', '消费时间', 'DATETIME', 9
      union all
      select 'createTime', '创建时间', 'DATETIME', 10) v
where @message_page_id is not null
  and not exists (select 1 from sys_column c where c.page_id = @message_page_id and c.column_code = v.code);

insert into sys_column(page_id, column_code, column_name, data_type, order_num, status, create_by, create_time, remark)
select @file_page_id,
       v.code,
       v.name,
       v.type,
       v.sort,
       '0',
       'system',
       sysdate(),
       '上传文件日志返回字段'
from (select 'fileLogId' code, '日志编号' name, 'NUMBER' type, 1 sort
      union all
      select 'businessType', '业务类型', 'STRING', 2
      union all
      select 'operationType', '操作类型', 'ENUM', 3
      union all
      select 'status', '状态', 'ENUM', 4
      union all
      select 'storageType', '存储方式', 'STRING', 5
      union all
      select 'fileName', '文件名称', 'STRING', 6
      union all
      select 'fileKey', '文件标识', 'STRING', 7
      union all
      select 'fileSize', '文件大小', 'NUMBER', 8
      union all
      select 'totalCount', '总数量', 'NUMBER', 9
      union all
      select 'successCount', '成功数量', 'NUMBER', 10
      union all
      select 'errorCount', '失败数量', 'NUMBER', 11
      union all
      select 'operName', '操作人', 'STRING', 12
      union all
      select 'costTime', '耗时', 'NUMBER', 13
      union all
      select 'createTime', '创建时间', 'DATETIME', 14) v
where @file_page_id is not null
  and not exists (select 1 from sys_column c where c.page_id = @file_page_id and c.column_code = v.code);

commit;
