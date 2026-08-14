-- 统一业务数据源配置表审计人字段类型，兼容用户名形式的自动填充值。
drop procedure if exists migrate_sys_data_source_config_audit_columns;

delimiter $$

create procedure migrate_sys_data_source_config_audit_columns()
begin
    declare table_count int default 0;
    declare create_by_count int default 0;
    declare update_by_count int default 0;

    select count(*)
    into table_count
    from information_schema.tables
    where table_schema = database()
      and table_name = 'sys_data_source_config';

    if table_count > 0 then
        select count(*)
        into create_by_count
        from information_schema.columns
        where table_schema = database()
          and table_name = 'sys_data_source_config'
          and column_name = 'create_by';

        select count(*)
        into update_by_count
        from information_schema.columns
        where table_schema = database()
          and table_name = 'sys_data_source_config'
          and column_name = 'update_by';

        if create_by_count > 0 then
            alter table sys_data_source_config
                modify column create_by varchar(64) null default '' comment '创建者';
        end if;

        if update_by_count > 0 then
            alter table sys_data_source_config
                modify column update_by varchar(64) null default '' comment '更新者';
        end if;
    end if;
end$$

delimiter ;

call migrate_sys_data_source_config_audit_columns();
drop procedure if exists migrate_sys_data_source_config_audit_columns;
