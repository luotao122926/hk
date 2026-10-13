-- 一个工作流业务类型仅绑定一个业务定义；同一业务定义可保留多个画布版本。
-- 历史申请继续通过 wf_application.process_version_id 指向提交时使用的版本。
-- 若数据库已存在重复业务类型，本脚本会中止，需先确认并合并重复定义及其版本归属。

drop procedure if exists ensure_workflow_definition_business_type_unique;

delimiter //

create procedure ensure_workflow_definition_business_type_unique()
begin
    declare duplicate_count int default 0;
    declare index_count int default 0;

    select count(1)
    into duplicate_count
    from (
        select business_type
        from wf_business_definition
        group by business_type
        having count(1) > 1
    ) duplicates;

    if duplicate_count > 0 then
        signal sqlstate '45000'
            set message_text = 'wf_business_definition 存在重复 business_type，请先清理后重试';
    end if;

    select count(1)
    into index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'wf_business_definition'
      and index_name = 'uk_wf_business_definition_business_type';

    if index_count = 0 then
        alter table wf_business_definition
            add unique key uk_wf_business_definition_business_type (business_type);
    end if;
end//

delimiter ;

call ensure_workflow_definition_business_type_unique();
drop procedure if exists ensure_workflow_definition_business_type_unique;

-- 仅保留每个流程定义最新的已发布画布为当前发布状态，历史版本仍保留供申请详情读取。
update wf_process_version older
inner join wf_process_version newer
        on newer.definition_id = older.definition_id
       and newer.version_status = 'PUBLISHED'
       and (newer.version_no > older.version_no
            or (newer.version_no = older.version_no and newer.id > older.id))
set older.version_status = 'SUPERSEDED',
    older.update_time = current_timestamp
where older.version_status = 'PUBLISHED';

-- 版本状态筛选包含已替代状态，详情读取仍通过申请保存的流程版本标识完成。
update sys_column column_info
inner join sys_page page_info on page_info.page_id = column_info.page_id
set column_info.data_source = '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"},{"label":"已替代","value":"SUPERSEDED"}]'
where column_info.column_code = 'versionStatus'
  and page_info.route_name = 'workflow-processes';
