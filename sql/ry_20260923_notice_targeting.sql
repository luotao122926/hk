/*
 * 系统通知增加来源幂等、定向接收和业务跳转能力。
 * 工作流站内通知统一写入 sys_notice，已读状态继续由 sys_notice_read 维护。
 */
drop procedure if exists migrate_system_notice_targeting;

delimiter $$

create procedure migrate_system_notice_targeting()
begin
    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'sys_notice' and column_name = 'source_type'
    ) then
        alter table sys_notice
            add column source_type varchar(32) null comment '通知来源类型' after status;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'sys_notice' and column_name = 'source_id'
    ) then
        alter table sys_notice
            add column source_id varchar(128) null comment '来源业务幂等标识' after source_type;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'sys_notice' and column_name = 'receiver_ids_json'
    ) then
        alter table sys_notice
            add column receiver_ids_json text null comment '定向接收用户标识JSON，空值表示全员' after source_id;
    end if;

    if not exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'sys_notice' and column_name = 'target_url'
    ) then
        alter table sys_notice
            add column target_url varchar(500) null comment '通知点击跳转地址' after receiver_ids_json;
    end if;

    if not exists (
        select 1 from information_schema.statistics
        where table_schema = database() and table_name = 'sys_notice'
          and index_name = 'uk_sys_notice_source'
    ) then
        alter table sys_notice
            add unique key uk_sys_notice_source (source_type, source_id);
    end if;
end$$

delimiter ;

call migrate_system_notice_targeting();
drop procedure if exists migrate_system_notice_targeting;

/* 删除旧工作流收件箱及独立通知页面资源。 */
drop table if exists wf_notification;

start transaction;

create temporary table target_removed_workflow_notice_pages(page_id bigint primary key);

insert ignore into target_removed_workflow_notice_pages(page_id)
select page_id
from sys_page
where route_name = 'workflow-notifications'
   or path = 'workflow/notifications'
   or component = 'hk-workflow/notifications/index';

delete role_column
from sys_role_column role_column
join target_removed_workflow_notice_pages target on target.page_id = role_column.page_id;

delete role_button
from sys_role_btn role_button
join target_removed_workflow_notice_pages target on target.page_id = role_button.page_id;

delete role_page
from sys_role_page role_page
join target_removed_workflow_notice_pages target on target.page_id = role_page.page_id;

delete page_button
from sys_page_btn page_button
join target_removed_workflow_notice_pages target on target.page_id = page_button.page_id;

delete menu_page
from sys_menu_page menu_page
join target_removed_workflow_notice_pages target on target.page_id = menu_page.page_id;

delete button_info
from sys_btn button_info
join target_removed_workflow_notice_pages target on target.page_id = button_info.page_id;

delete column_info
from sys_column column_info
join target_removed_workflow_notice_pages target on target.page_id = column_info.page_id;

delete page_info
from sys_page page_info
join target_removed_workflow_notice_pages target on target.page_id = page_info.page_id;

drop temporary table target_removed_workflow_notice_pages;
commit;
