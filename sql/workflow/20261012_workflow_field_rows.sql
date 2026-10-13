-- 仅修改工作流业务表，不修改或清理 ACT_*、FLW_* 引擎表。
-- 不转换历史详情或流程模型，新流程应加载业务字段后重新发布。
set names utf8mb4;

delimiter $$
drop procedure if exists migrate_workflow_field_rows$$
create procedure migrate_workflow_field_rows()
begin
    if exists (select 1 from information_schema.table_constraints
               where constraint_schema = database() and table_name = 'wf_application'
                 and constraint_name = 'fk_wf_application_form') then
        alter table wf_application drop foreign key fk_wf_application_form;
    end if;
    if exists (select 1 from information_schema.table_constraints
               where constraint_schema = database() and table_name = 'wf_process_version'
                 and constraint_name = 'fk_wf_process_version_form') then
        alter table wf_process_version drop foreign key fk_wf_process_version_form;
    end if;
    if exists (select 1 from information_schema.statistics
               where table_schema = database() and table_name = 'wf_process_version'
                 and index_name = 'idx_wf_process_version_form') then
        alter table wf_process_version drop index idx_wf_process_version_form;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_process_version' and column_name = 'form_version_id') then
        alter table wf_process_version drop column form_version_id;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_application' and column_name = 'form_version_id') then
        alter table wf_application drop column form_version_id;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_application' and column_name = 'data_json') then
        alter table wf_application drop column data_json;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_application' and column_name = 'display_data_json') then
        alter table wf_application drop column display_data_json;
    end if;
    if exists (select 1 from information_schema.statistics
               where table_schema = database() and table_name = 'wf_application'
                 and index_name = 'idx_wf_application_form') then
        alter table wf_application drop index idx_wf_application_form;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_process_version' and column_name = 'form_version_no') then
        alter table wf_process_version drop column form_version_no;
    end if;
    if exists (select 1 from information_schema.columns
               where table_schema = database() and table_name = 'wf_application' and column_name = 'form_version_no') then
        alter table wf_application drop column form_version_no;
    end if;
    drop table if exists wf_form_version;
end$$
call migrate_workflow_field_rows()$$
drop procedure migrate_workflow_field_rows$$
delimiter ;

delete menu_page_relation
from sys_menu_page menu_page_relation
         inner join sys_page page_info on page_info.page_id = menu_page_relation.page_id
where page_info.route_name = 'workflow-forms';

delete from sys_column
where page_id in (select page_id from sys_page where route_name = 'workflow-forms');

delete from sys_btn
where page_id in (select page_id from sys_page where route_name = 'workflow-forms');

delete from sys_page where route_name = 'workflow-forms';

create table if not exists wf_application_data (
    id bigint not null,
    application_id bigint not null,
    parent_id bigint not null default 0,
    node_type varchar(16) not null,
    field_key varchar(64) not null,
    field_path varchar(700) not null,
    field_label varchar(100) not null,
    data_type varchar(16) not null,
    storage_value_json json null,
    display_value_json json null,
    order_num int not null default 0,
    field_config_json json not null,
    create_by varchar(64) null,
    create_time datetime null,
    update_by varchar(64) null,
    update_time datetime null,
    remark varchar(500) null,
    primary key (id),
    unique key uk_wf_application_data_path (application_id, field_path),
    key idx_wf_application_data_parent (application_id, parent_id, order_num),
    constraint fk_wf_application_data_application foreign key (application_id)
        references wf_application (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci comment='工作流申请字段数据快照';

