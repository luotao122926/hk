-- 将业务数据源配置表的旧 system 字段统一迁移为 data_source_key。
-- 兼容仅存在 system、两列同时存在以及已经完成迁移三种数据库状态。
drop procedure if exists migrate_sys_data_source_config_key;

delimiter $$

create procedure migrate_sys_data_source_config_key()
begin
    declare system_column_count int default 0;
    declare data_source_key_column_count int default 0;
    declare data_source_key_index_count int default 0;

    select count(*)
    into system_column_count
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_data_source_config'
      and column_name = 'system';

    select count(*)
    into data_source_key_column_count
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_data_source_config'
      and column_name = 'data_source_key';

    if system_column_count > 0 and data_source_key_column_count = 0 then
        alter table sys_data_source_config
            change column system data_source_key varchar(64) not null comment '动态数据源键';
    elseif system_column_count > 0 and data_source_key_column_count > 0 then
        update sys_data_source_config
        set data_source_key = system
        where (data_source_key is null or trim(data_source_key) = '')
          and system is not null
          and trim(system) <> '';

        alter table sys_data_source_config
            drop column system;
    end if;

    select count(*)
    into data_source_key_index_count
    from information_schema.statistics
    where table_schema = database()
      and table_name = 'sys_data_source_config'
      and index_name = 'uk_sys_data_source_config_key';

    if data_source_key_index_count = 0 then
        alter table sys_data_source_config
            add unique key uk_sys_data_source_config_key (data_source_key);
    end if;
end$$

delimiter ;

call migrate_sys_data_source_config_key();
drop procedure if exists migrate_sys_data_source_config_key;
