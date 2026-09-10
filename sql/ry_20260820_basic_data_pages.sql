/*
 * 基础数据模块页面资源汇总脚本。
 *
 * 覆盖页面：产线、组织、仓库、产品组、物料主数据、物料替代料、物料规格、
 * 产品组规格、设备、工具、客户。
 *
 * 本脚本可重复执行，只创建或校正页面、按钮和列数据，
 * 不创建菜单，不绑定系统、菜单和页面；只为已拥有页面权限的角色补齐按钮和列授权。
 */
set names utf8mb4;
start transaction;

/*
 * 历史 IBP 脚本曾为同一业务组件创建系统专属页面。页面资源应当全局复用，
 * 因此直接校正原记录，保留 page_id 以及既有菜单、角色关联。
 */
drop
temporary table if exists tmp_basic_data_legacy_page;
create
temporary table tmp_basic_data_legacy_page
(
    legacy_route_name varchar(50) not null primary key,
    route_name        varchar(50) not null
);

insert into tmp_basic_data_legacy_page(legacy_route_name, route_name)
values ('ibp-production-organization', 'organizations'),
       ('ibp-warehouse-information', 'warehouses'),
       ('ibp-customer-information', 'customers'),
       ('ibp-material-data', 'items'),
       ('ibp-substitute-material-data', 'item-substitutes'),
       ('ibp-product-group', 'product-groups'),
       ('ibp-production-line', 'production-lines'),
       ('ibp-equipment-information', 'equipments'),
       ('ibp-tooling-information', 'tools');

update sys_page page
    join tmp_basic_data_legacy_page legacy
on legacy.legacy_route_name = page.route_name
    left join sys_page canonical on canonical.route_name = legacy.route_name
    set page.route_name = legacy.route_name
where canonical.page_id is null;

drop
temporary table if exists tmp_basic_data_page;
create
temporary table tmp_basic_data_page
(
    page_name  varchar(50)  not null,
    route_path varchar(200) not null,
    component  varchar(255) not null,
    route_name varchar(50)  not null primary key,
    order_num  int          not null,
    icon       varchar(100) not null,
    remark     varchar(500) null
);

insert into tmp_basic_data_page(page_name, route_path, component, route_name, order_num, icon, remark)
values ('产线管理', 'production-lines', 'hk-basic-data/production-lines/index', 'production-lines', 1, 'git-branch',
        '产线基础资料管理页面'),
       ('组织管理', 'organizations', 'hk-basic-data/organizations/index', 'organizations', 2, 'network',
        '组织层级管理页面'),
       ('仓库管理', 'warehouses', 'hk-basic-data/warehouses/index', 'warehouses', 3, 'warehouse',
        '仓库基础资料管理页面'),
       ('产品组管理', 'product-groups', 'hk-basic-data/product-groups/index', 'product-groups', 4, 'boxes',
        '产品组基础资料管理页面'),
       ('物料主数据', 'items', 'hk-basic-data/items/index', 'items', 5, 'package', '物料主数据管理页面'),
       ('物料替代料', 'item-substitutes', 'hk-basic-data/item-substitutes/index', 'item-substitutes', 6, 'replace',
        '物料替代关系管理页面'),
       ('物料规格', 'item-specifications', 'hk-basic-data/item-specifications/index', 'item-specifications', 7,
        'list-tree', '物料规格管理页面'),
       ('产品组规格', 'product-group-specifications', 'hk-basic-data/product-group-specifications/index',
        'product-group-specifications', 8, 'list-checks', '产品组规格管理页面'),
       ('设备管理', 'equipments', 'hk-basic-data/equipments/index', 'equipments', 9, 'monitor-cog',
        '设备基础资料管理页面'),
       ('工具管理', 'tools', 'hk-basic-data/tools/index', 'tools', 10, 'wrench', '工具基础资料管理页面'),
       ('客户管理', 'customers', 'hk-basic-data/customers/index', 'customers', 11, 'users', '客户基础资料管理页面');

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       definition.page_name,
       definition.order_num,
       definition.route_path,
       definition.component,
       '',
       definition.route_name,
       1,
       0,
       '0',
       '0',
       definition.icon,
       'system',
       sysdate(),
       definition.remark
from tmp_basic_data_page definition
where not exists (select 1
                  from sys_page page
                  where page.route_name = definition.route_name
                     or page.path = definition.route_path);

update sys_page page
    join tmp_basic_data_page definition
on page.route_name = definition.route_name or page.path = definition.route_path
    set page.parent_id = 0, page.page_name = definition.page_name, page.order_num = definition.order_num, page.path = definition.route_path, page.component = definition.component, page.`query` = '', page.route_name = definition.route_name, page.is_frame = 1, page.is_cache = 0, page.visible = '0', page.status = '0', page.icon = definition.icon, page.update_by = 'system', page.update_time = sysdate(), page.remark = definition.remark;

drop
temporary table if exists tmp_basic_data_button;
create
temporary table tmp_basic_data_button
(
    route_name varchar(50) not null,
    btn_name   varchar(50) not null,
    order_num  int         not null,
    primary key (route_name, btn_name)
);

insert into tmp_basic_data_button(route_name, btn_name, order_num)
values ('production-lines', '新增', 1),
       ('production-lines', '查询', 2),
       ('production-lines', '重置', 3),
       ('production-lines', '编辑', 4),
       ('production-lines', '删除', 5),
       ('organizations', '新增', 1),
       ('organizations', '查询', 2),
       ('organizations', '重置', 3),
       ('organizations', '编辑', 4),
       ('organizations', '删除', 5),
       ('warehouses', '新增', 1),
       ('warehouses', '查询', 2),
       ('warehouses', '重置', 3),
       ('warehouses', '编辑', 4),
       ('warehouses', '删除', 5),
       ('product-groups', '新增', 1),
       ('product-groups', '查询', 2),
       ('product-groups', '重置', 3),
       ('product-groups', '编辑', 4),
       ('product-groups', '删除', 5),
       ('items', '新增', 1),
       ('items', '查询', 2),
       ('items', '重置', 3),
       ('items', '编辑', 4),
       ('items', '删除', 5),
       ('item-substitutes', '新增', 1),
       ('item-substitutes', '查询', 2),
       ('item-substitutes', '重置', 3),
       ('item-substitutes', '编辑', 4),
       ('item-substitutes', '删除', 5),
       ('item-specifications', '新增', 1),
       ('item-specifications', '查询', 2),
       ('item-specifications', '重置', 3),
       ('item-specifications', '编辑', 4),
       ('item-specifications', '删除', 5),
       ('product-group-specifications', '新增', 1),
       ('product-group-specifications', '查询', 2),
       ('product-group-specifications', '重置', 3),
       ('product-group-specifications', '编辑', 4),
       ('product-group-specifications', '删除', 5),
       ('equipments', '新增', 1),
       ('equipments', '查询', 2),
       ('equipments', '重置', 3),
       ('equipments', '编辑', 4),
       ('equipments', '删除', 5),
       ('tools', '新增', 1),
       ('tools', '查询', 2),
       ('tools', '重置', 3),
       ('tools', '编辑', 4),
       ('tools', '删除', 5),
       ('customers', '新增', 1),
       ('customers', '查询', 2),
       ('customers', '重置', 3),
       ('customers', '编辑', 4),
       ('customers', '删除', 5);

/* 校正旧脚本中使用通用“新增”名称的按钮，并保留原按钮标识及角色授权。 */
update sys_btn button
    join sys_page page
on page.page_id = button.page_id
    join tmp_basic_data_button definition
    on definition.route_name = page.route_name and definition.order_num = 1
    left join sys_btn existing_button
    on existing_button.page_id = button.page_id
    and existing_button.btn_name = definition.btn_name
    set button.btn_name = definition.btn_name, button.order_num = definition.order_num, button.status = '0', button.update_by = 'system', button.update_time = sysdate()
where button.btn_name = '新增'
  and existing_button.btn_id is null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select page.page_id,
       definition.btn_name,
       definition.order_num,
       '0',
       'system',
       sysdate(),
       concat(page.page_name, definition.btn_name, '按钮')
from tmp_basic_data_button definition
         join sys_page page on page.route_name = definition.route_name
where not exists (select 1
                  from sys_btn button
                  where button.page_id = page.page_id
                    and button.btn_name = definition.btn_name);

update sys_btn button
    join sys_page page
on page.page_id = button.page_id
    join tmp_basic_data_button definition
    on definition.route_name = page.route_name and definition.btn_name = button.btn_name
    set button.order_num = definition.order_num, button.status = '0', button.update_by = 'system', button.update_time = sysdate(), button.remark = concat(page.page_name, definition.btn_name, '按钮');

drop
temporary table if exists tmp_basic_data_column;
create
temporary table tmp_basic_data_column
(
    route_name  varchar(50)  not null,
    column_code varchar(64)  not null,
    column_name varchar(100) not null,
    data_type   varchar(20)  not null,
    order_num   int          not null,
    primary key (route_name, column_code)
);

insert into tmp_basic_data_column(route_name, column_code, column_name, data_type, order_num)
values ('production-lines', 'id', '产线标识', 'NUMBER', 1),
       ('production-lines', 'lineCode', '产线编码', 'STRING', 2),
       ('production-lines', 'lineName', '产线名称', 'STRING', 3),
       ('production-lines', 'orgId', '组织标识', 'NUMBER', 4),
       ('production-lines', 'orgCode', '组织编码', 'STRING', 5),
       ('production-lines', 'orgName', '组织名称', 'STRING', 6),
       ('production-lines', 'status', '状态', 'ENUM', 7),
       ('production-lines', 'createBy', '创建人', 'STRING', 8),
       ('production-lines', 'createTime', '创建时间', 'DATETIME', 9),
       ('production-lines', 'updateBy', '更新人', 'STRING', 10),
       ('production-lines', 'updateTime', '更新时间', 'DATETIME', 11),
       ('production-lines', 'remark', '备注', 'STRING', 12),

       ('organizations', 'id', '组织标识', 'NUMBER', 1),
       ('organizations', 'orgCode', '组织代码', 'STRING', 2),
       ('organizations', 'orgName', '组织名称', 'STRING', 3),
       ('organizations', 'parentId', '上级组织', 'NUMBER', 4),
       ('organizations', 'status', '状态', 'ENUM', 5),
       ('organizations', 'createBy', '创建人', 'STRING', 6),
       ('organizations', 'createTime', '创建时间', 'DATETIME', 7),
       ('organizations', 'updateBy', '更新人', 'STRING', 8),
       ('organizations', 'updateTime', '更新时间', 'DATETIME', 9),
       ('organizations', 'remark', '备注', 'STRING', 10),

       ('warehouses', 'id', '仓库标识', 'NUMBER', 1),
       ('warehouses', 'warehouseCode', '仓库代码', 'STRING', 2),
       ('warehouses', 'warehouseName', '仓库名称', 'STRING', 3),
       ('warehouses', 'orgId', '组织标识', 'NUMBER', 4),
       ('warehouses', 'orgCode', '组织代码', 'STRING', 5),
       ('warehouses', 'orgName', '组织名称', 'STRING', 6),
       ('warehouses', 'warehouseAddress', '仓库地址', 'STRING', 7),
       ('warehouses', 'status', '状态', 'ENUM', 8),
       ('warehouses', 'createBy', '创建人', 'STRING', 9),
       ('warehouses', 'createTime', '创建时间', 'DATETIME', 10),
       ('warehouses', 'updateBy', '更新人', 'STRING', 11),
       ('warehouses', 'updateTime', '更新时间', 'DATETIME', 12),
       ('warehouses', 'remark', '备注', 'STRING', 13),

       ('product-groups', 'id', '产品组标识', 'NUMBER', 1),
       ('product-groups', 'productGroupCode', '产品组代码', 'STRING', 2),
       ('product-groups', 'productGroupName', '产品组名称', 'STRING', 3),
       ('product-groups', 'customSpecEnabled', '自定义规格', 'BOOLEAN', 4),
       ('product-groups', 'status', '状态', 'ENUM', 5),
       ('product-groups', 'createBy', '创建人', 'STRING', 6),
       ('product-groups', 'createTime', '创建时间', 'DATETIME', 7),
       ('product-groups', 'updateBy', '更新人', 'STRING', 8),
       ('product-groups', 'updateTime', '更新时间', 'DATETIME', 9),
       ('product-groups', 'remark', '备注', 'STRING', 10),

       ('items', 'id', '物料标识', 'NUMBER', 1),
       ('items', 'materialCode', '物料代码', 'STRING', 2),
       ('items', 'materialName', '物料名称', 'STRING', 3),
       ('items', 'productGroupId', '产品组标识', 'NUMBER', 4),
       ('items', 'productGroupCode', '产品组代码', 'STRING', 5),
       ('items', 'productGroupName', '产品组名称', 'STRING', 6),
       ('items', 'manufacturingEnabled', '制造属性', 'BOOLEAN', 7),
       ('items', 'purchasingEnabled', '采购属性', 'BOOLEAN', 8),
       ('items', 'materialCategory', '物料类别', 'ENUM', 9),
       ('items', 'unit', '计量单位', 'STRING', 10),
       ('items', 'grade', '等级', 'NUMBER', 11),
       ('items', 'packagingType', '包装类型', 'STRING', 12),
       ('items', 'manufacturingCycle', '制造周期', 'NUMBER', 13),
       ('items', 'purchasingCycle', '采购周期', 'NUMBER', 14),
       ('items', 'keyMaterial', '关键物料', 'BOOLEAN', 15),
       ('items', 'customSpecEnabled', '自定义规格', 'BOOLEAN', 16),
       ('items', 'status', '状态', 'ENUM', 17),
       ('items', 'createBy', '创建人', 'STRING', 18),
       ('items', 'createTime', '创建时间', 'DATETIME', 19),
       ('items', 'updateBy', '更新人', 'STRING', 20),
       ('items', 'updateTime', '更新时间', 'DATETIME', 21),
       ('items', 'remark', '备注', 'STRING', 22),

       ('item-substitutes', 'id', '替代关系标识', 'NUMBER', 1),
       ('item-substitutes', 'itemId', '物料标识', 'NUMBER', 2),
       ('item-substitutes', 'itemCode', '物料代码', 'STRING', 3),
       ('item-substitutes', 'itemName', '物料名称', 'STRING', 4),
       ('item-substitutes', 'substituteItemId', '替代料标识', 'NUMBER', 5),
       ('item-substitutes', 'substituteItemCode', '替代料代码', 'STRING', 6),
       ('item-substitutes', 'substituteItemName', '替代料名称', 'STRING', 7),
       ('item-substitutes', 'effectiveTime', '生效时间', 'DATETIME', 8),
       ('item-substitutes', 'status', '状态', 'ENUM', 9),
       ('item-substitutes', 'createBy', '创建人', 'STRING', 10),
       ('item-substitutes', 'createTime', '创建时间', 'DATETIME', 11),
       ('item-substitutes', 'updateBy', '更新人', 'STRING', 12),
       ('item-substitutes', 'updateTime', '更新时间', 'DATETIME', 13),
       ('item-substitutes', 'remark', '备注', 'STRING', 14),

       ('item-specifications', 'id', '物料规格标识', 'NUMBER', 1),
       ('item-specifications', 'itemId', '物料标识', 'NUMBER', 2),
       ('item-specifications', 'itemCode', '物料代码', 'STRING', 3),
       ('item-specifications', 'itemName', '物料名称', 'STRING', 4),
       ('item-specifications', 'specification', '规格', 'STRING', 5),
       ('item-specifications', 'specificationData', '规格数据', 'STRING', 6),
       ('item-specifications', 'status', '状态', 'ENUM', 7),
       ('item-specifications', 'createBy', '创建人', 'STRING', 8),
       ('item-specifications', 'createTime', '创建时间', 'DATETIME', 9),
       ('item-specifications', 'updateBy', '更新人', 'STRING', 10),
       ('item-specifications', 'updateTime', '更新时间', 'DATETIME', 11),
       ('item-specifications', 'remark', '备注', 'STRING', 12),

       ('product-group-specifications', 'id', '产品组规格标识', 'NUMBER', 1),
       ('product-group-specifications', 'productGroupId', '产品组标识', 'NUMBER', 2),
       ('product-group-specifications', 'productGroupCode', '产品组代码', 'STRING', 3),
       ('product-group-specifications', 'productGroupName', '产品组名称', 'STRING', 4),
       ('product-group-specifications', 'specification', '规格', 'STRING', 5),
       ('product-group-specifications', 'specificationData', '规格数据', 'STRING', 6),
       ('product-group-specifications', 'status', '状态', 'ENUM', 7),
       ('product-group-specifications', 'createBy', '创建人', 'STRING', 8),
       ('product-group-specifications', 'createTime', '创建时间', 'DATETIME', 9),
       ('product-group-specifications', 'updateBy', '更新人', 'STRING', 10),
       ('product-group-specifications', 'updateTime', '更新时间', 'DATETIME', 11),
       ('product-group-specifications', 'remark', '备注', 'STRING', 12),

       ('equipments', 'id', '设备标识', 'NUMBER', 1),
       ('equipments', 'equipmentCode', '设备代码', 'STRING', 2),
       ('equipments', 'equipmentName', '设备名称', 'STRING', 3),
       ('equipments', 'arrivalTime', '到货时间', 'DATETIME', 4),
       ('equipments', 'status', '状态', 'ENUM', 5),
       ('equipments', 'createBy', '创建人', 'STRING', 6),
       ('equipments', 'createTime', '创建时间', 'DATETIME', 7),
       ('equipments', 'updateBy', '更新人', 'STRING', 8),
       ('equipments', 'updateTime', '更新时间', 'DATETIME', 9),
       ('equipments', 'remark', '备注', 'STRING', 10),

       ('tools', 'id', '工具标识', 'NUMBER', 1),
       ('tools', 'toolCode', '工具代码', 'STRING', 2),
       ('tools', 'toolName', '工具名称', 'STRING', 3),
       ('tools', 'arrivalTime', '到货时间', 'DATETIME', 4),
       ('tools', 'status', '状态', 'ENUM', 5),
       ('tools', 'createBy', '创建人', 'STRING', 6),
       ('tools', 'createTime', '创建时间', 'DATETIME', 7),
       ('tools', 'updateBy', '更新人', 'STRING', 8),
       ('tools', 'updateTime', '更新时间', 'DATETIME', 9),
       ('tools', 'remark', '备注', 'STRING', 10),

       ('customers', 'id', '客户标识', 'NUMBER', 1),
       ('customers', 'customerCode', '客户编码', 'STRING', 2),
       ('customers', 'customerName', '客户名称', 'STRING', 3),
       ('customers', 'customerLevel', '客户等级', 'STRING', 4),
       ('customers', 'contactPhone', '联系方式', 'STRING', 5),
       ('customers', 'address', '地址', 'STRING', 6),
       ('customers', 'status', '状态', 'ENUM', 7),
       ('customers', 'createBy', '创建人', 'STRING', 8),
       ('customers', 'createTime', '创建时间', 'DATETIME', 9),
       ('customers', 'updateBy', '更新人', 'STRING', 10),
       ('customers', 'updateTime', '更新时间', 'DATETIME', 11),
       ('customers', 'remark', '备注', 'STRING', 12);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select page.page_id,
       0,
       definition.column_code,
       definition.column_name,
       definition.data_type,
       case
           when definition.column_code = 'status' then 'CommonStatus'
           when definition.route_name = 'items' and definition.column_code = 'materialCategory'
               then 'MaterialCategory'
           else null
           end,
       definition.order_num,
       '0',
       'system',
       sysdate(),
       concat(page.page_name, '页面列权限')
from tmp_basic_data_column definition
         join sys_page page on page.route_name = definition.route_name
where not exists (select 1
                  from sys_column page_column
                  where page_column.page_id = page.page_id
                    and page_column.column_code = definition.column_code);

update sys_column page_column
    join sys_page page
on page.page_id = page_column.page_id
    join tmp_basic_data_column definition
    on definition.route_name = page.route_name and definition.column_code = page_column.column_code
    set page_column.parent_id = 0, page_column.column_name = definition.column_name, page_column.data_type = definition.data_type, page_column.data_source = case
        when definition.column_code = 'status' then 'CommonStatus'
        when definition.route_name = 'items'
        and definition.column_code = 'materialCategory' then 'MaterialCategory'
        else page_column.data_source
end
,
    page_column.order_num   = definition.order_num,
    page_column.status      = '0',
    page_column.update_by   = 'system',
    page_column.update_time = sysdate(),
    page_column.remark      = concat(page.page_name, '页面列权限');

/*
 * 页面授权早于按钮、列资源创建时，只补齐已经拥有该页面访问权的角色。
 * system_id 与 menu_id 继续保留权限上下文，不把页面资源绑定到单一系统。
 */
insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select role_page.role_id,
       role_page.system_id,
       role_page.menu_id,
       role_page.page_id,
       button.btn_id
from sys_role_page role_page
         join sys_page page on page.page_id = role_page.page_id
         join tmp_basic_data_page definition on definition.route_name = page.route_name
         join sys_btn button on button.page_id = page.page_id and button.status = '0';

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select role_page.role_id,
       role_page.system_id,
       role_page.menu_id,
       role_page.page_id,
       page_column.column_id
from sys_role_page role_page
         join sys_page page on page.page_id = role_page.page_id
         join tmp_basic_data_page definition on definition.route_name = page.route_name
         join sys_column page_column on page_column.page_id = page.page_id and page_column.status = '0';

drop
temporary table if exists tmp_basic_data_column;
drop
temporary table if exists tmp_basic_data_button;
drop
temporary table if exists tmp_basic_data_page;
drop
temporary table if exists tmp_basic_data_legacy_page;

commit;

select '基础数据页面、按钮、列数据生成完成' result_message;
