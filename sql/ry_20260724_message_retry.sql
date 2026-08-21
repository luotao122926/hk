/*
 * 消息重试和消息页面资源。
 */
set
@system_id := (
    select system_id
    from sys_system
    where system_type = '0'
    order by system_id
    limit 1
);

set
@message_menu_id := (
    select menu_id
    from sys_menu
    where menu_name = '日志管理'
      and menu_type = 'M'
    order by menu_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name, is_frame,
                     is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '消息管理',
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
       '消息发件箱管理页面' where @system_id is not null
  and @message_menu_id is not null
  and not exists (select 1 from sys_page where route_name = 'messages');

set
@message_page_id := (
    select page_id
    from sys_page
    where route_name = 'messages'
    order by page_id
    limit 1
);

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @message_menu_id,
       @message_page_id where @system_id is not null
  and @message_menu_id is not null
  and @message_page_id is not null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select @message_page_id,
       '重发',
       1,
       '0',
       'system',
       sysdate(),
       '消息重发按钮' where @message_page_id is not null
  and not exists (select 1 from sys_btn where page_id = @message_page_id and btn_name = '重发');

set
@message_resend_btn_id := (
    select btn_id
    from sys_btn
    where page_id = @message_page_id
      and btn_name = '重发'
    order by btn_id
    limit 1
);

insert
ignore into sys_page_btn(system_id, menu_id, page_id, btn_id)
select @system_id,
       @message_menu_id,
       @message_page_id,
       @message_resend_btn_id where @system_id is not null
  and @message_menu_id is not null
  and @message_page_id is not null
  and @message_resend_btn_id is not null;
