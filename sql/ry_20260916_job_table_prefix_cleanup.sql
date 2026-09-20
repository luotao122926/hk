-- 将任务调度表从 hk_job_* 统一迁移为 job_*。
-- 已完成迁移或尚未初始化任务调度表时可重复执行；新旧表同时存在时中止，避免覆盖数据。
drop procedure if exists migrate_job_table_prefix;

delimiter
$$

create procedure migrate_job_table_prefix()
begin
    declare old_table_count int default 0;
    declare new_table_count int default 0;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_group';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_group';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_group and job_group both exist';
    elseif old_table_count > 0 then
        rename table hk_job_group to job_group;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_registry';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_registry';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_registry and job_registry both exist';
    elseif old_table_count > 0 then
        rename table hk_job_registry to job_registry;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_info';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_info';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_info and job_info both exist';
    elseif old_table_count > 0 then
        rename table hk_job_info to job_info;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_logglue';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_logglue';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_logglue and job_logglue both exist';
    elseif old_table_count > 0 then
        rename table hk_job_logglue to job_logglue;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_log';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_log';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_log and job_log both exist';
    elseif old_table_count > 0 then
        rename table hk_job_log to job_log;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_log_report';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_log_report';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_log_report and job_log_report both exist';
    elseif old_table_count > 0 then
        rename table hk_job_log_report to job_log_report;
    end if;

    select count(*) into old_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'hk_job_lock';
    select count(*) into new_table_count
    from information_schema.tables
    where table_schema = database() and table_name = 'job_lock';
    if old_table_count > 0 and new_table_count > 0 then
        signal sqlstate '45000' set message_text = 'hk_job_lock and job_lock both exist';
    elseif old_table_count > 0 then
        rename table hk_job_lock to job_lock;
    end if;
end$$

delimiter ;

call migrate_job_table_prefix();
drop procedure if exists migrate_job_table_prefix;
