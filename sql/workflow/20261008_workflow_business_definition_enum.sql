-- 将工作流业务类型注册表更名为工作流业务定义表，并将业务类型选项切换为后端枚举。
-- 脚本可重复执行；旧表存在且新表不存在时执行原地重命名，已完成重命名时跳过。

drop procedure if exists migrate_workflow_business_definition;

delimiter //

create procedure migrate_workflow_business_definition()
begin
    declare old_table_count int default 0;
    declare new_table_count int default 0;
    declare old_index_count int default 0;
    declare new_index_count int default 0;
    declare unsupported_business_type_count int default 0;

    select count(1)
    into old_table_count
    from information_schema.tables
    where table_schema = database()
      and table_name = 'wf_business_type';

    select count(1)
    into new_table_count
    from information_schema.tables
    where table_schema = database()
      and table_name = 'wf_business_definition';

    if old_table_count = 1 and new_table_count = 0 then
        select count(1)
        into unsupported_business_type_count
        from wf_business_type
        where upper(trim(business_type)) not in ('PURCHASE');
        if unsupported_business_type_count > 0 then
            signal sqlstate '45000'
                set message_text = '存在尚未加入 WorkflowBusinessTypeEnum 的业务类型，请先补充后端枚举';
        end if;
        rename table wf_business_type to wf_business_definition;
    elseif old_table_count = 1 and new_table_count = 1 then
        signal sqlstate '45000'
            set message_text = 'wf_business_type 与 wf_business_definition 同时存在，请先确认数据归属';
    elseif old_table_count = 0 and new_table_count = 0 then
        signal sqlstate '45000'
            set message_text = '未找到可迁移的工作流业务定义表';
    else
        select count(1)
        into unsupported_business_type_count
        from wf_business_definition
        where upper(trim(business_type)) not in ('PURCHASE');
        if unsupported_business_type_count > 0 then
            signal sqlstate '45000'
                set message_text = '存在尚未加入 WorkflowBusinessTypeEnum 的业务类型，请先补充后端枚举';
        end if;
    end if;

    select count(1)
    into old_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_type_business_type';
    select count(1)
    into new_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_definition_business_type';
    if old_index_count > 0 and new_index_count = 0 then
        alter table wf_business_definition
            rename index uk_wf_business_type_business_type to uk_wf_business_definition_business_type;
    end if;

    select count(1)
    into old_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_type_form_code';
    select count(1)
    into new_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_definition_form_code';
    if old_index_count > 0 and new_index_count = 0 then
        alter table wf_business_definition
            rename index uk_wf_business_type_form_code to uk_wf_business_definition_form_code;
    end if;

    select count(1)
    into old_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_type_process_code';
    select count(1)
    into new_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_definition_process_code';
    if old_index_count > 0 and new_index_count = 0 then
        alter table wf_business_definition
            rename index uk_wf_business_type_process_code to uk_wf_business_definition_process_code;
    end if;

    select count(1)
    into old_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'idx_wf_business_type_extension_status';
    select count(1)
    into new_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'idx_wf_business_definition_extension_status';
    if old_index_count > 0 and new_index_count = 0 then
        alter table wf_business_definition
            rename index idx_wf_business_type_extension_status to idx_wf_business_definition_extension_status;
    end if;
end//

delimiter ;

call migrate_workflow_business_definition();
drop procedure if exists migrate_workflow_business_definition;

alter table wf_business_definition comment = '工作流业务定义';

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
