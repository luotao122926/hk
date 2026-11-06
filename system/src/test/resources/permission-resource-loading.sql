create table sys_system (
    id bigint primary key, system_code varchar(50), system_name varchar(50), system_type varchar(1),
    icon varchar(50), path varchar(50), order_num int, status varchar(1) default '0'
);
create table sys_menu (
    id bigint primary key, menu_name varchar(50), parent_id bigint default 0,
    icon varchar(50), path varchar(50), order_num int, status varchar(1) default '0'
);
create table sys_page (
    id bigint primary key, page_name varchar(50), parent_id bigint default 0,
    icon varchar(50), path varchar(50), component varchar(50), route_name varchar(50),
    order_num int, status varchar(1) default '0'
);
create table sys_btn (
    id bigint primary key, page_id bigint, btn_name varchar(50), order_num int, status varchar(1) default '0'
);
create table sys_column (
    id bigint primary key, page_id bigint, parent_id bigint default 0, column_code varchar(50),
    column_name varchar(50), data_type varchar(20), data_source varchar(50), data_source_params varchar(50),
    order_num int, status varchar(1) default '0'
);
create table sys_system_menu (system_id bigint, menu_id bigint, primary key(system_id, menu_id));
create table sys_menu_page (menu_id bigint, page_id bigint, primary key(menu_id, page_id));
create table sys_role (
    id bigint primary key, role_name varchar(50), role_key varchar(50), role_sort int, data_scope varchar(2),
    menu_check_strictly boolean, dept_check_strictly boolean, status varchar(1), del_flag varchar(1),
    create_by varchar(50), create_time timestamp, update_by varchar(50), update_time timestamp, remark varchar(50)
);
create table sys_user_role (user_id bigint, role_id bigint);
create table sys_role_system (role_id bigint, system_id bigint);
create table sys_role_menu (role_id bigint, system_id bigint, menu_id bigint);
create table sys_role_page (role_id bigint, system_id bigint, menu_id bigint, page_id bigint);
create table sys_role_btn (role_id bigint, system_id bigint, menu_id bigint, page_id bigint, btn_id bigint);
create table sys_role_column (role_id bigint, system_id bigint, menu_id bigint, page_id bigint, column_id bigint);

insert into sys_system values
    (1,'system-one','System One','0','system-icon','system-one',20,'0'),
    (2,'system-two','System Two','0',null,null,10,'0'),
    (3,'business','Business','1',null,null,0,'0'),
    (4,'disabled','Disabled','0',null,null,0,'1');
insert into sys_menu(id,menu_name,parent_id,order_num,status) values
    (10,'Main',0,20,'0'), (20,'Other',0,10,'0'), (30,'Not granted',0,null,'0'),
    (40,'Child 40',10,10,'0'), (50,'Child 50',10,10,'0'), (60,'Disabled',0,0,'1'),
    (70,'Menu only',0,10,'0'), (80,'Missing parent',999,10,'0');
insert into sys_page(id,page_name,parent_id,order_num,status) values
    (100,'No active columns',0,20,'0'), (200,'Shared',0,10,'0'), (300,'No column grants',0,null,'0'),
    (400,'Child 400',200,10,'0'), (500,'Child 500',200,20,'0'), (600,'Disabled',0,0,'1'),
    (700,'Unbound',0,0,'0'), (800,'Missing parent',999,10,'0'), (900,'No page grants',0,0,'0');
update sys_page set path='page-200', component='pages/200', route_name='Page200', icon='page-icon' where id=200;
insert into sys_btn values
    (1,200,'Button 1',20,'0'), (2,200,'Button 2',10,'0'), (3,200,'Button 3',null,'0'),
    (4,200,'Disabled',0,'1'), (5,100,'Other page',0,'0'), (6,900,'Unauthorized page',0,'0');
insert into sys_column(id,page_id,parent_id,column_code,column_name,data_type,data_source,data_source_params,order_num,status) values
    (1,200,0,'column-1','Column 1','number',null,null,20,'0'),
    (2,200,1,'column-2','Column 2','string','source-2','{}',10,'0'),
    (3,200,0,'column-3','Column 3','string',null,null,null,'0'),
    (4,100,0,'disabled','Disabled','string',null,null,0,'1'),
    (5,300,0,'no-grants','No grants','string',null,null,0,'0'),
    (6,900,0,'unauthorized','Unauthorized page','string',null,null,0,'0');
insert into sys_system_menu values
    (1,10),(1,20),(1,30),(1,40),(1,50),(1,60),(1,70),(1,80),(2,10),(3,10),(4,10);
insert into sys_menu_page values
    (10,100),(10,200),(10,300),(10,400),(10,500),(10,600),(10,800),(10,900),(20,200),(30,200),(60,200);
insert into sys_role(id,role_key,status,del_flag) values
    (11,'role-a','0','0'),(12,'role-b','0','0'),(13,'disabled','1','0'),(14,'deleted','0','2'),
    (15,'no-system','0','0'),(16,'menu-only','0','0'),(17,'system-only','0','0');
insert into sys_user_role values (2,11),(2,12),(2,11),(2,13),(2,14),(3,15),(5,16),(6,17);
insert into sys_role_system values (11,1),(12,1),(12,2),(12,3),(12,4),(13,9),(16,1),(17,1);
insert into sys_role_menu values
    (11,1,10),(11,1,20),(12,1,20),(12,1,40),(12,1,50),(12,1,60),(12,1,70),(12,1,80),
    (12,2,10),(12,2,20),(12,3,10),(12,4,10),(12,9,10),(13,1,30),(14,1,30),(16,1,70);
insert into sys_role_page values
    (11,1,10,100),(11,1,10,200),(11,1,10,300),(11,1,10,400),
    (12,1,10,200),(12,1,10,500),(12,1,10,600),(12,1,10,700),(12,1,10,800),
    (12,1,20,200),(12,2,10,200),(12,2,20,200),(12,3,10,200),(12,4,10,200),(12,9,10,200),
    (12,1,30,200),(12,1,60,200);
insert into sys_role_btn values
    (11,1,10,200,1),(12,1,10,200,1),(12,1,10,200,2),(12,1,20,200,2),(12,2,10,200,3),
    (12,3,10,200,1),(12,4,10,200,1),(12,9,10,200,1),(12,1,30,200,1),(12,1,60,200,1),
    (12,1,10,200,4),(12,1,10,200,5),(12,1,10,900,6);
insert into sys_role_column values
    (11,1,10,200,1),(12,1,10,200,1),(12,1,10,200,2),(12,2,10,200,3),
    (12,4,10,200,1),(12,9,10,200,1),(12,1,30,200,1),(12,1,60,200,1),
    (12,1,10,100,4),(12,1,10,900,6);
