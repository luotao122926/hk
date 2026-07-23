-- API authorization is token-based. Resource relations remain responsible for UI visibility.
alter table sys_menu drop column perms;
alter table sys_page drop column perms;
