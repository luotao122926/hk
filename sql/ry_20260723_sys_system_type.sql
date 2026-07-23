-- Add the system category used to separate the management console from business platforms.
alter table sys_system
    add column system_type char(1) not null default '1'
        comment 'system type (0 system management, 1 business platform)' after system_name;

update sys_system
set system_type = case when system_code = 'system' then '0' else '1' end;

create index idx_sys_system_type_status_order
    on sys_system (system_type, status, order_num);
