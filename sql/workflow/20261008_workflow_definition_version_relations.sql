-- 将工作流定义、表单版本和流程版本调整为显式主键关系。
-- 脚本可重复执行；执行前请备份业务库，并确保 20261008_workflow_business_definition_enum.sql 已执行。

drop procedure if exists migrate_workflow_definition_version_relations;

delimiter //

create procedure migrate_workflow_definition_version_relations()
begin
    declare column_count int default 0;
    declare object_count int default 0;
    declare invalid_count int default 0;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'definition_code';
    if column_count = 0 then
        alter table wf_business_definition add column definition_code varchar(64) null after business_type;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'definition_name';
    if column_count = 0 then
        alter table wf_business_definition add column definition_name varchar(128) null after definition_code;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'process_code';
    if column_count = 1 then
        update wf_business_definition
        set definition_code = coalesce(nullif(trim(definition_code), ''), lower(trim(process_code)));
    else
        update wf_business_definition
        set definition_code = coalesce(nullif(trim(definition_code), ''), concat('definition_', id));
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'process_name';
    if column_count = 1 then
        update wf_business_definition
        set definition_name = coalesce(nullif(trim(definition_name), ''), nullif(trim(process_name), ''));
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'business_name';
    if column_count = 1 then
        update wf_business_definition
        set definition_name = coalesce(nullif(trim(definition_name), ''), nullif(trim(business_name), ''), definition_code);
    else
        update wf_business_definition
        set definition_name = coalesce(nullif(trim(definition_name), ''), definition_code);
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_form_version'
      and column_name = 'definition_id';
    if column_count = 0 then
        alter table wf_form_version add column definition_id bigint null after id;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_form_version'
      and column_name = 'business_type';
    if column_count = 1 then
        update wf_form_version form_version
        inner join wf_business_definition definition
                on definition.business_type = form_version.business_type
        set form_version.definition_id = definition.id
        where form_version.definition_id is null;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_process_version'
      and column_name = 'definition_id';
    if column_count = 0 then
        alter table wf_process_version add column definition_id bigint null after id;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_process_version'
      and column_name = 'form_version_id';
    if column_count = 0 then
        alter table wf_process_version add column form_version_id bigint null after definition_id;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_process_version'
      and column_name = 'business_type';
    if column_count = 1 then
        update wf_process_version process_version
        inner join wf_business_definition definition
                on definition.business_type = process_version.business_type
        set process_version.definition_id = definition.id
        where process_version.definition_id is null;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'current_form_version_id';
    if column_count = 1 then
        update wf_process_version process_version
        inner join wf_business_definition definition on definition.id = process_version.definition_id
        set process_version.form_version_id = definition.current_form_version_id
        where process_version.form_version_id is null
          and definition.current_form_version_id is not null;
    end if;

    update wf_process_version process_version
    set process_version.form_version_id = (
        select form_version.id
        from wf_form_version form_version
        where form_version.definition_id = process_version.definition_id
        order by case when form_version.version_status = 'PUBLISHED' then 0 else 1 end,
                 form_version.version_no desc
        limit 1
    )
    where process_version.form_version_id is null;

    select count(1) into invalid_count
    from wf_business_definition
    where definition_code is null or trim(definition_code) = ''
       or definition_name is null or trim(definition_name) = '';
    if invalid_count > 0 then
        signal sqlstate '45000' set message_text = '存在无法迁移的流程定义编码或名称';
    end if;

    select count(1) into invalid_count
    from wf_form_version where definition_id is null;
    if invalid_count > 0 then
        signal sqlstate '45000' set message_text = '存在无法关联流程定义的表单版本';
    end if;

    select count(1) into invalid_count
    from wf_process_version
    where definition_id is null or form_version_id is null;
    if invalid_count > 0 then
        signal sqlstate '45000' set message_text = '存在无法关联流程定义或表单版本的流程版本';
    end if;

    select count(1) into invalid_count
    from wf_process_version process_version
    inner join wf_form_version form_version on form_version.id = process_version.form_version_id
    where form_version.definition_id <> process_version.definition_id;
    if invalid_count > 0 then
        signal sqlstate '45000' set message_text = '存在跨流程定义绑定的表单和流程版本';
    end if;

    select count(1) into object_count
    from information_schema.table_constraints
    where constraint_schema = database() and table_name = 'wf_form_version'
      and constraint_name = 'fk_wf_form_version_business_type';
    if object_count = 1 then
        alter table wf_form_version drop foreign key fk_wf_form_version_business_type;
    end if;

    select count(1) into object_count
    from information_schema.table_constraints
    where constraint_schema = database() and table_name = 'wf_process_version'
      and constraint_name = 'fk_wf_process_version_business_type';
    if object_count = 1 then
        alter table wf_process_version drop foreign key fk_wf_process_version_business_type;
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_form_version'
      and index_name = 'uk_wf_form_version_business_version';
    if object_count > 0 then
        alter table wf_form_version drop index uk_wf_form_version_business_version;
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'uk_wf_process_version_business_version';
    if object_count > 0 then
        alter table wf_process_version drop index uk_wf_process_version_business_version;
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_form_version'
      and index_name = 'idx_wf_form_version_status';
    select count(1) into invalid_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_form_version'
      and index_name = 'idx_wf_form_version_status'
      and ((seq_in_index = 1 and column_name = 'definition_id')
        or (seq_in_index = 2 and column_name = 'version_status'));
    if object_count > 0 and (object_count <> 2 or invalid_count <> 2) then
        alter table wf_form_version drop index idx_wf_form_version_status;
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'idx_wf_process_version_status';
    select count(1) into invalid_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'idx_wf_process_version_status'
      and ((seq_in_index = 1 and column_name = 'definition_id')
        or (seq_in_index = 2 and column_name = 'version_status'));
    if object_count > 0 and (object_count <> 2 or invalid_count <> 2) then
        alter table wf_process_version drop index idx_wf_process_version_status;
    end if;

    alter table wf_business_definition
        modify column definition_code varchar(64) not null,
        modify column definition_name varchar(128) not null;
    alter table wf_form_version modify column definition_id bigint not null;
    alter table wf_process_version
        modify column definition_id bigint not null,
        modify column form_version_id bigint not null;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_definition_code';
    if object_count = 0 then
        alter table wf_business_definition
            add unique key uk_wf_business_definition_code (definition_code);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_business_definition'
      and index_name = 'idx_wf_business_definition_type_status';
    if object_count = 0 then
        alter table wf_business_definition
            add key idx_wf_business_definition_type_status (business_type, status);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_form_version'
      and index_name = 'uk_wf_form_version_definition_version';
    if object_count = 0 then
        alter table wf_form_version
            add unique key uk_wf_form_version_definition_version (definition_id, version_no);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_form_version'
      and index_name = 'idx_wf_form_version_status';
    if object_count = 0 then
        alter table wf_form_version
            add key idx_wf_form_version_status (definition_id, version_status);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'uk_wf_process_version_definition_version';
    if object_count = 0 then
        alter table wf_process_version
            add unique key uk_wf_process_version_definition_version (definition_id, version_no);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'idx_wf_process_version_status';
    if object_count = 0 then
        alter table wf_process_version
            add key idx_wf_process_version_status (definition_id, version_status);
    end if;

    select count(1) into object_count
    from information_schema.statistics
    where table_schema = database() and table_name = 'wf_process_version'
      and index_name = 'idx_wf_process_version_form';
    if object_count = 0 then
        alter table wf_process_version
            add key idx_wf_process_version_form (form_version_id);
    end if;

    select count(1) into object_count
    from information_schema.table_constraints
    where constraint_schema = database() and table_name = 'wf_form_version'
      and constraint_name = 'fk_wf_form_version_definition';
    if object_count = 0 then
        alter table wf_form_version
            add constraint fk_wf_form_version_definition foreign key (definition_id)
                references wf_business_definition (id);
    end if;

    select count(1) into object_count
    from information_schema.table_constraints
    where constraint_schema = database() and table_name = 'wf_process_version'
      and constraint_name = 'fk_wf_process_version_definition';
    if object_count = 0 then
        alter table wf_process_version
            add constraint fk_wf_process_version_definition foreign key (definition_id)
                references wf_business_definition (id);
    end if;

    select count(1) into object_count
    from information_schema.table_constraints
    where constraint_schema = database() and table_name = 'wf_process_version'
      and constraint_name = 'fk_wf_process_version_form';
    if object_count = 0 then
        alter table wf_process_version
            add constraint fk_wf_process_version_form foreign key (form_version_id)
                references wf_form_version (id);
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_form_version'
      and column_name = 'business_type';
    if column_count = 1 then
        alter table wf_form_version drop column business_type;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_process_version'
      and column_name = 'business_type';
    if column_count = 1 then
        alter table wf_process_version drop column business_type;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'business_name';
    if column_count = 1 then
        alter table wf_business_definition drop column business_name;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'form_code';
    if column_count = 1 then
        alter table wf_business_definition drop column form_code;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'form_name';
    if column_count = 1 then
        alter table wf_business_definition drop column form_name;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'process_code';
    if column_count = 1 then
        alter table wf_business_definition drop column process_code;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'process_name';
    if column_count = 1 then
        alter table wf_business_definition drop column process_name;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'current_form_version_id';
    if column_count = 1 then
        alter table wf_business_definition drop column current_form_version_id;
    end if;

    select count(1) into column_count
    from information_schema.columns
    where table_schema = database() and table_name = 'wf_business_definition'
      and column_name = 'current_process_version_id';
    if column_count = 1 then
        alter table wf_business_definition drop column current_process_version_id;
    end if;
end//

delimiter ;

call migrate_workflow_definition_version_relations();
drop procedure if exists migrate_workflow_definition_version_relations;

delete legacy_button
from sys_btn legacy_button
inner join sys_page page_info on page_info.page_id = legacy_button.page_id
inner join sys_btn current_button
        on current_button.page_id = legacy_button.page_id
       and current_button.btn_name = '发布'
where page_info.route_name = 'workflow-processes'
  and legacy_button.btn_name = '联合发布';

update sys_btn button_info
inner join sys_page page_info on page_info.page_id = button_info.page_id
set button_info.btn_name = '发布',
    button_info.update_by = 'system',
    button_info.update_time = sysdate(),
    button_info.remark = '流程设计发布按钮'
where page_info.route_name = 'workflow-processes'
  and button_info.btn_name = '联合发布';

delete legacy_button
from sys_btn legacy_button
inner join sys_page page_info on page_info.page_id = legacy_button.page_id
inner join sys_btn current_button
        on current_button.page_id = legacy_button.page_id
       and current_button.btn_name = '编辑'
where page_info.route_name = 'workflow-business-types'
  and legacy_button.btn_name = '修改';

update sys_btn button_info
inner join sys_page page_info on page_info.page_id = button_info.page_id
set button_info.btn_name = '编辑',
    button_info.update_by = 'system',
    button_info.update_time = sysdate(),
    button_info.remark = '流程定义编辑按钮'
where page_info.route_name = 'workflow-business-types'
  and button_info.btn_name = '修改';

delete button_info
from sys_btn button_info
inner join sys_page page_info on page_info.page_id = button_info.page_id
where page_info.route_name = 'workflow-business-types'
  and button_info.btn_name in ('联合发布', '表单设计', '流程设计', '查看版本');

update sys_column column_info
inner join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.column_code = case
        when page_info.route_name = 'workflow-business-types' and column_info.column_code = 'processCode' then 'definitionCode'
        when page_info.route_name = 'workflow-business-types' and column_info.column_code = 'businessName' then 'definitionName'
        when page_info.route_name = 'workflow-forms' and column_info.column_code = 'formCode' then 'definitionCode'
        when page_info.route_name = 'workflow-forms' and column_info.column_code = 'formName' then 'definitionName'
        when page_info.route_name = 'workflow-processes' and column_info.column_code = 'processCode' then 'definitionCode'
        when page_info.route_name = 'workflow-processes' and column_info.column_code = 'processName' then 'definitionName'
        when page_info.route_name = 'workflow-start' and column_info.column_code = 'businessName' then 'definitionName'
        when page_info.route_name = 'workflow-start' and column_info.column_code = 'currentProcessVersionNo' then 'versionNo'
        when page_info.route_name = 'workflow-start' and column_info.column_code = 'currentFormVersionNo' then 'formVersionNo'
        else column_info.column_code
    end,
    column_info.update_by = 'system',
    column_info.update_time = sysdate()
where (page_info.route_name = 'workflow-business-types' and column_info.column_code in ('processCode', 'businessName'))
   or (page_info.route_name = 'workflow-forms' and column_info.column_code in ('formCode', 'formName'))
   or (page_info.route_name = 'workflow-processes' and column_info.column_code in ('processCode', 'processName'))
   or (page_info.route_name = 'workflow-start'
       and column_info.column_code in ('businessName', 'currentProcessVersionNo', 'currentFormVersionNo'));

drop temporary table if exists tmp_workflow_definition_column;
create temporary table tmp_workflow_definition_column (
    route_name varchar(50) not null,
    column_code varchar(64) not null,
    column_name varchar(100) not null,
    data_type varchar(20) not null,
    order_num int not null,
    primary key (route_name, column_code)
);

insert into tmp_workflow_definition_column(route_name, column_code, column_name, data_type, order_num)
values ('workflow-business-types', 'businessType', '业务类型', 'ENUM', 1),
       ('workflow-business-types', 'definitionCode', '定义编码', 'STRING', 2),
       ('workflow-business-types', 'definitionName', '定义名称', 'STRING', 3),
       ('workflow-business-types', 'extensionService', '扩展服务', 'ENUM', 4),
       ('workflow-business-types', 'status', '状态', 'ARRAY', 5),
       ('workflow-forms', 'businessType', '业务类型', 'ENUM', 1),
       ('workflow-forms', 'definitionCode', '定义编码', 'STRING', 2),
       ('workflow-forms', 'definitionName', '定义名称', 'STRING', 3),
       ('workflow-forms', 'versionNo', '表单版本', 'NUMBER', 4),
       ('workflow-forms', 'versionStatus', '版本状态', 'ARRAY', 5),
       ('workflow-forms', 'createTime', '创建时间', 'DATETIME', 6),
       ('workflow-processes', 'businessType', '业务类型', 'ENUM', 1),
       ('workflow-processes', 'definitionCode', '定义编码', 'STRING', 2),
       ('workflow-processes', 'definitionName', '定义名称', 'STRING', 3),
       ('workflow-processes', 'versionNo', '流程版本', 'NUMBER', 4),
       ('workflow-processes', 'versionStatus', '版本状态', 'ARRAY', 5),
       ('workflow-processes', 'formVersionNo', '表单版本', 'NUMBER', 6),
       ('workflow-processes', 'createTime', '创建时间', 'DATETIME', 7),
       ('workflow-start', 'definitionName', '流程定义', 'STRING', 1),
       ('workflow-start', 'businessType', '业务类型', 'ENUM', 2),
       ('workflow-start', 'versionNo', '流程版本', 'NUMBER', 3),
       ('workflow-start', 'formVersionNo', '表单版本', 'NUMBER', 4),
       ('workflow-start', 'extensionService', '扩展服务', 'STRING', 5);

delete column_info
from sys_column column_info
inner join sys_page page_info on page_info.page_id = column_info.page_id
where page_info.route_name in ('workflow-business-types', 'workflow-forms', 'workflow-processes', 'workflow-start')
  and not exists (
      select 1
      from tmp_workflow_definition_column expected
      where expected.route_name = page_info.route_name
        and expected.column_code = column_info.column_code
  );

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       data_source_params, order_num, status, create_by, create_time, remark)
select page_info.page_id, 0, expected.column_code, expected.column_name, expected.data_type,
       case
           when expected.column_code = 'businessType' then 'WorkflowBusinessTypeEnum'
           when expected.column_code = 'extensionService'
                and expected.route_name = 'workflow-business-types' then 'WorkflowExtensionService'
           when expected.column_code = 'status'
                and expected.route_name in ('workflow-business-types', 'workflow-forms', 'workflow-processes')
               then '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]'
           when expected.column_code = 'versionStatus'
                and expected.route_name = 'workflow-processes'
               then '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"},{"label":"已替代","value":"SUPERSEDED"}]'
           when expected.column_code = 'versionStatus'
               then '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"}]'
           else null
       end,
       null, expected.order_num, '0', 'system', sysdate(), '工作流最终关系模型列权限'
from tmp_workflow_definition_column expected
inner join sys_page page_info on page_info.route_name = expected.route_name
where not exists (
    select 1 from sys_column existing
    where existing.page_id = page_info.page_id
      and existing.column_code = expected.column_code
);

update sys_column column_info
inner join sys_page page_info on page_info.page_id = column_info.page_id
inner join tmp_workflow_definition_column expected
        on expected.route_name = page_info.route_name
       and expected.column_code = column_info.column_code
set column_info.column_name = expected.column_name,
    column_info.data_type = expected.data_type,
    column_info.data_source = case
        when expected.column_code = 'businessType' then 'WorkflowBusinessTypeEnum'
        when expected.column_code = 'extensionService'
             and expected.route_name = 'workflow-business-types' then 'WorkflowExtensionService'
        when expected.column_code = 'status'
             and expected.route_name in ('workflow-business-types', 'workflow-forms', 'workflow-processes')
            then '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]'
        when expected.column_code = 'versionStatus'
             and expected.route_name = 'workflow-processes'
            then '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"},{"label":"已替代","value":"SUPERSEDED"}]'
        when expected.column_code = 'versionStatus'
            then '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"}]'
        else null
    end,
    column_info.data_source_params = null,
    column_info.order_num = expected.order_num,
    column_info.update_by = 'system',
    column_info.update_time = sysdate();

drop temporary table if exists tmp_workflow_definition_column;

commit;
