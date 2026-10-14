-- 移除申请轮次与申请链：每次新请求创建独立申请，提交准入由业务方控制。
-- 在工作流数据库执行。保留 applicant_id、request_id 唯一索引及 ACT_*/FLW_* 引擎表。
-- DDL 自动提交；请与后端代码同步发布。此脚本可重复执行。

drop procedure if exists hk_remove_workflow_application_rounds;
delimiter $$
create procedure hk_remove_workflow_application_rounds()
begin
    if exists (
        select 1 from information_schema.statistics
        where table_schema = database() and table_name = 'wf_application'
          and index_name = 'uk_wf_application_business_round'
    ) then
        alter table wf_application drop index uk_wf_application_business_round;
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'wf_application'
          and column_name = 'root_application_id'
    ) then
        alter table wf_application drop column root_application_id;
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'wf_application'
          and column_name = 'previous_application_id'
    ) then
        alter table wf_application drop column previous_application_id;
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_schema = database() and table_name = 'wf_application'
          and column_name = 'submit_round'
    ) then
        alter table wf_application drop column submit_round;
    end if;

    if exists (
        select 1 from information_schema.tables
        where table_schema = database() and table_name = 'wf_application'
    ) and not exists (
        select 1 from information_schema.statistics
        where table_schema = database() and table_name = 'wf_application'
          and index_name = 'idx_wf_application_business'
    ) then
        alter table wf_application add index idx_wf_application_business (business_type, business_id);
    end if;
end$$
delimiter ;
call hk_remove_workflow_application_rounds();
drop procedure hk_remove_workflow_application_rounds;
