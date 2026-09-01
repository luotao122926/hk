/*
 * 创建标准BOM数据表，并注册页面、按钮、列及IBP基础数据菜单映射。
 * 脚本使用稳定业务键定位资源，可重复执行，不自动扩大角色权限。
 */
set names utf8mb4;
start transaction;

create table if not exists `bom`
(
    `id`
    bigint
    not
    null
    auto_increment
    comment
    'BOM标识',
    `material_code`
    varchar
(
    64
) not null comment '物料编码',
    `material_name` varchar
(
    100
) not null comment '物料名称',
    `parent_material_code` varchar
(
    64
) not null comment '父件编码',
    `parent_material_name` varchar
(
    100
) not null comment '父件名称',
    `quantity` decimal
(
    18,
    6
) not null comment '数量',
    `virtual_part` char
(
    1
) not null default '0' comment '是否虚拟件（0否 1是）',
    `version` varchar
(
    64
) not null comment '版本号',
    `status` char
(
    1
) not null default '0' comment '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) default '' comment '创建者',
    `create_time` datetime default current_timestamp comment '创建时间',
    `update_by` varchar
(
    64
) default '' comment '更新者',
    `update_time` datetime default current_timestamp on update current_timestamp comment '更新时间',
    `remark` varchar
(
    500
) default null comment '备注',
    primary key
(
    `id`
),
    unique key `uk_bom_parent_material_version`
(
    `parent_material_code`,
    `material_code`,
    `version`
),
    key `idx_bom_material_name`
(
    `material_name`
),
    key `idx_bom_parent_material_name`
(
    `parent_material_name`
),
    key `idx_bom_status`
(
    `status`
)
    ) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment = '标准BOM数据表';

set
@bom_page_id := (
    select page_id
    from sys_page
    where route_name = 'ibp-standard-bom-data'
       or path = 'ibp/standard-bom-data'
    order by case when route_name = 'ibp-standard-bom-data' then 0 else 1 end, page_id
    limit 1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       '标准BOM数据',
       5,
       'ibp/standard-bom-data',
       'hk-basic-data/standard-bom-data/index',
       '',
       'ibp-standard-bom-data',
       1,
       0,
       '0',
       '0',
       'list-tree',
       'system',
       sysdate(),
       '标准BOM数据管理页面' where @bom_page_id is null;

set
@bom_page_id := coalesce(@bom_page_id, last_insert_id());

update sys_page
set parent_id   = 0,
    page_name   = '标准BOM数据',
    order_num   = 5,
    path        = 'ibp/standard-bom-data',
    component   = 'hk-basic-data/standard-bom-data/index',
    `query`     = '',
    route_name  = 'ibp-standard-bom-data',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'list-tree',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '标准BOM数据管理页面'
where page_id = @bom_page_id;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select @bom_page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat('标准BOM数据', expected.btn_name, '按钮')
from (select '新增' btn_name, 1 order_num
      union all
      select '查询', 2
      union all
      select '重置', 3
      union all
      select '编辑', 4
      union all
      select '删除', 5) expected
where @bom_page_id is not null
  and not exists (select 1
                  from sys_btn b
                  where b.page_id = @bom_page_id
                    and b.btn_name = expected.btn_name);

update sys_btn b
    join (select '新增' btn_name, 1 order_num
    union all select '查询', 2
    union all select '重置', 3
    union all select '编辑', 4
    union all select '删除', 5) expected
on expected.btn_name = b.btn_name
    set b.order_num = expected.order_num, b.status = '0', b.update_by = 'system', b.update_time = sysdate(), b.remark = concat('标准BOM数据', expected.btn_name, '按钮')
where b.page_id = @bom_page_id;

drop
temporary table if exists tmp_bom_column;
create
temporary table tmp_bom_column
(
    column_code varchar(64) not null primary key,
    column_name varchar(100) not null,
    data_type varchar(20) not null,
    data_source varchar(500) null,
    order_num int not null
);

insert into tmp_bom_column(column_code, column_name, data_type, data_source, order_num)
values ('id', 'BOM标识', 'NUMBER', null, 1),
       ('materialCode', '物料编码', 'STRING', null, 2),
       ('materialName', '物料名称', 'STRING', null, 3),
       ('parentMaterialCode', '父件编码', 'STRING', null, 4),
       ('parentMaterialName', '父件名称', 'STRING', null, 5),
       ('quantity', '数量', 'NUMBER', null, 6),
       ('virtualPart', '是否虚拟件', 'BOOLEAN', null, 7),
       ('version', '版本号', 'STRING', null, 8),
       ('status', '状态', 'ENUM', 'CommonStatus', 9),
       ('createBy', '创建人', 'STRING', null, 10),
       ('createTime', '创建时间', 'DATETIME', null, 11),
       ('updateBy', '更新人', 'STRING', null, 12),
       ('updateTime', '更新时间', 'DATETIME', null, 13),
       ('remark', '备注', 'STRING', null, 14);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select @bom_page_id,
       0,
       expected.column_code,
       expected.column_name,
       expected.data_type,
       expected.data_source,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       '标准BOM数据页面列权限'
from tmp_bom_column expected
where @bom_page_id is not null
  and not exists (select 1
                  from sys_column c
                  where c.page_id = @bom_page_id
                    and c.column_code = expected.column_code);

update sys_column c
    join tmp_bom_column expected
on expected.column_code = c.column_code
    set c.parent_id = 0, c.column_name = expected.column_name, c.data_type = expected.data_type, c.data_source = expected.data_source, c.order_num = expected.order_num, c.status = '0', c.update_by = 'system', c.update_time = sysdate(), c.remark = '标准BOM数据页面列权限'
where c.page_id = @bom_page_id;

/* 复用现有IBP基础数据菜单；找不到菜单时只保留页面资源。 */
insert
ignore into sys_menu_page(menu_id, page_id)
select menu_info.menu_id, @bom_page_id
from sys_menu menu_info
where menu_info.path = 'ibp-basic-data'
  and menu_info.status = '0'
  and @bom_page_id is not null;

drop
temporary table if exists tmp_bom_column;
commit;

select @bom_page_id                                                   page_id,
       (select count(*) from sys_btn where page_id = @bom_page_id)    button_count,
       (select count(*) from sys_column where page_id = @bom_page_id) column_count;
