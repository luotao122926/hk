-- 工作流测试实例清洗（MySQL 8）。
-- 在工作流中心数据库执行完整文件；执行前停止 workflow 服务及所有流程提交入口。
-- 清空当前库全部流程申请、审批记录、待办/已办、投递记录、引擎运行和历史数据。
-- 保留 wf_business_definition、wf_process_version、Flowable 部署和 ACT_GE_PROPERTY。
-- 保留所有表结构、菜单、页面、按钮、列和权限配置，不重新初始化引擎。
-- 本文件只提供清洗脚本，不应与 hk_workflow.sql 或 hk_workflow_init.sql 一起执行。

select database() as workflow_database;

delimiter $$

drop procedure if exists hk_clear_workflow_instances_20261014$$
create procedure hk_clear_workflow_instances_20261014()
begin
    declare finished boolean default false;
    declare target_table varchar(64);
    declare target_column varchar(64);
    declare original_fk_checks int default 1;

    declare table_cursor cursor for
        select tables.table_name
        from information_schema.tables tables
        inner join tmp_hk_workflow_cleanup_tables targets
            on upper(tables.table_name) = targets.table_name
        where tables.table_schema = database() and tables.table_type = 'BASE TABLE'
        order by targets.delete_order;

    -- 仅收集待删除的运行/历史记录引用的二进制数据，不全量清空 ACT_GE_BYTEARRAY。
    declare bytearray_cursor cursor for
        select columns.table_name, columns.column_name
        from information_schema.columns columns
        inner join tmp_hk_workflow_cleanup_tables targets
            on upper(columns.table_name) = targets.table_name
        where columns.table_schema = database()
          and upper(columns.column_name) in (
              'BYTEARRAY_ID_', 'EXCEPTION_STACK_ID_', 'CUSTOM_VALUES_ID_',
              'ADV_HANDLER_CFG_ID_', 'CONTENT_ID_', 'BATCH_DOC_ID_', 'RESULT_DOC_ID_'
          );

    declare continue handler for not found set finished = true;
    declare exit handler for sqlexception
    begin
        rollback;
        set session foreign_key_checks = original_fk_checks;
        drop temporary table if exists tmp_hk_workflow_cleanup_bytes;
        drop temporary table if exists tmp_hk_workflow_cleanup_children;
        drop temporary table if exists tmp_hk_workflow_cleanup_tables;
        resignal;
    end;

    set original_fk_checks = @@session.foreign_key_checks;
    if database() is null then
        signal sqlstate '45000' set message_text = '请先选择工作流中心数据库';
    end if;

    drop temporary table if exists tmp_hk_workflow_cleanup_tables;
    create temporary table tmp_hk_workflow_cleanup_tables (
        table_name varchar(64) character set utf8mb4 collate utf8mb4_bin primary key,
        delete_order int not null
    ) engine = InnoDB;

    -- 明确的删除白名单；未安装的可选引擎表会自动跳过。
    insert into tmp_hk_workflow_cleanup_tables (table_name, delete_order) values
        ('WF_EVENT_OUTBOX', 10),
        ('WF_OPERATION_LOG', 20),
        ('WF_APPLICATION_DATA', 30),
        ('WF_APPLICATION', 40),
        ('ACT_RU_HISTORY_JOB', 50),
        ('ACT_RU_EXTERNAL_JOB', 60),
        ('ACT_RU_DEADLETTER_JOB', 70),
        ('ACT_RU_SUSPENDED_JOB', 80),
        ('ACT_RU_TIMER_JOB', 90),
        ('ACT_RU_JOB', 100),
        ('FLW_RU_BATCH_PART', 110),
        ('FLW_RU_BATCH', 120),
        ('ACT_RU_VARIABLE', 130),
        ('ACT_RU_IDENTITYLINK', 140),
        ('ACT_RU_ENTITYLINK', 150),
        ('ACT_RU_EVENT_SUBSCR', 160),
        ('ACT_RU_ACTINST', 170),
        ('ACT_RU_TASK', 180),
        ('ACT_RU_EXECUTION', 190),
        ('ACT_HI_DETAIL', 200),
        ('ACT_HI_COMMENT', 210),
        ('ACT_HI_ATTACHMENT', 220),
        ('ACT_HI_VARINST', 230),
        ('ACT_HI_ACTINST', 240),
        ('ACT_HI_TASKINST', 250),
        ('ACT_HI_TSK_LOG', 260),
        ('ACT_HI_IDENTITYLINK', 270),
        ('ACT_HI_ENTITYLINK', 280),
        ('ACT_HI_PROCINST', 290),
        ('ACT_EVT_LOG', 300);

    -- DELETE 的回滚依赖 InnoDB；不能把非事务表混入清洗。
    if exists (
        select 1 from information_schema.tables tables
        inner join tmp_hk_workflow_cleanup_tables targets
            on upper(tables.table_name) = targets.table_name
        where tables.table_schema = database() and tables.engine <> 'InnoDB'
    ) then
        signal sqlstate '45000' set message_text = '清洗目标包含非 InnoDB 表，请先检查';
    end if;

    -- MySQL 同一条语句不能重复打开同一临时表，单独保留子表白名单副本。
    drop temporary table if exists tmp_hk_workflow_cleanup_children;
    create temporary table tmp_hk_workflow_cleanup_children like tmp_hk_workflow_cleanup_tables;
    insert into tmp_hk_workflow_cleanup_children select * from tmp_hk_workflow_cleanup_tables;

    -- 避免关闭外键后留下清洗范围以外的悬空引用。
    if exists (
        select 1 from information_schema.key_column_usage relations
        inner join tmp_hk_workflow_cleanup_tables targets
            on upper(relations.referenced_table_name) = targets.table_name
        where relations.referenced_table_schema = database()
          and not exists (
              select 1 from tmp_hk_workflow_cleanup_children children
              where relations.table_schema = database()
                and upper(relations.table_name) = children.table_name
          )
    ) then
        signal sqlstate '45000' set message_text = '存在清洗范围外的外键引用，请先检查关联表';
    end if;

    create temporary table tmp_hk_workflow_cleanup_bytes (
        id varchar(64) character set utf8mb4 collate utf8mb4_bin primary key
    ) engine = InnoDB;

    start transaction;
    open bytearray_cursor;
    collect_bytes: loop
        fetch bytearray_cursor into target_table, target_column;
        if finished then
            leave collect_bytes;
        end if;
        set @hk_workflow_cleanup_sql = concat(
            'insert ignore into tmp_hk_workflow_cleanup_bytes (id) select `',
            replace(target_column, '`', '``'), '` from `', replace(target_table, '`', '``'),
            '` where `', replace(target_column, '`', '``'), '` is not null'
        );
        prepare hk_workflow_cleanup_statement from @hk_workflow_cleanup_sql;
        execute hk_workflow_cleanup_statement;
        deallocate prepare hk_workflow_cleanup_statement;
    end loop;
    close bytearray_cursor;

    set finished = false;
    set session foreign_key_checks = 0;
    open table_cursor;
    delete_instances: loop
        fetch table_cursor into target_table;
        if finished then
            leave delete_instances;
        end if;
        set @hk_workflow_cleanup_sql = concat('delete from `', replace(target_table, '`', '``'), '`');
        prepare hk_workflow_cleanup_statement from @hk_workflow_cleanup_sql;
        execute hk_workflow_cleanup_statement;
        deallocate prepare hk_workflow_cleanup_statement;
    end loop;
    close table_cursor;

    -- 部署文件及模型编辑源仍需保留；只删除本次实例引用的二进制记录。
    delete bytes from ACT_GE_BYTEARRAY bytes
    inner join tmp_hk_workflow_cleanup_bytes cleanup
        on convert(bytes.ID_ using utf8mb4) collate utf8mb4_bin = cleanup.id
    where bytes.DEPLOYMENT_ID_ is null
      and not exists (
          select 1 from ACT_RE_MODEL model
          where model.EDITOR_SOURCE_VALUE_ID_ = bytes.ID_
             or model.EDITOR_SOURCE_EXTRA_VALUE_ID_ = bytes.ID_
      )
      and not exists (
          select 1 from ACT_PROCDEF_INFO info where info.INFO_JSON_ID_ = bytes.ID_
      );

    commit;
    set session foreign_key_checks = original_fk_checks;
    drop temporary table tmp_hk_workflow_cleanup_bytes;
    drop temporary table tmp_hk_workflow_cleanup_children;
    drop temporary table tmp_hk_workflow_cleanup_tables;
    set @hk_workflow_cleanup_sql = null;
end$$

call hk_clear_workflow_instances_20261014()$$
drop procedure hk_clear_workflow_instances_20261014$$

delimiter ;

-- 以下实例/申请计数应全部为 0；定义和发布版本数量保持不变。
select 'wf_application' as table_name, count(*) as remaining from wf_application
union all select 'wf_application_data', count(*) from wf_application_data
union all select 'wf_operation_log', count(*) from wf_operation_log
union all select 'wf_event_outbox', count(*) from wf_event_outbox
union all select 'ACT_RU_EXECUTION', count(*) from ACT_RU_EXECUTION
union all select 'ACT_RU_TASK', count(*) from ACT_RU_TASK
union all select 'ACT_HI_PROCINST', count(*) from ACT_HI_PROCINST
union all select 'ACT_HI_TASKINST', count(*) from ACT_HI_TASKINST;

select 'wf_business_definition' as retained_table, count(*) as retained_rows from wf_business_definition
union all select 'wf_process_version', count(*) from wf_process_version
union all select 'ACT_RE_PROCDEF', count(*) from ACT_RE_PROCDEF;
