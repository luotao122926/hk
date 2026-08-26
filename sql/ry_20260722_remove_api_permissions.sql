-- API 授权基于令牌，资源关系仍负责控制界面可见性。
alter table sys_menu drop column perms;
alter table sys_page drop column perms;
