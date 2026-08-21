/*
 * IBP 计划业务资源目录。
 *
 * 层级规则：
 * 1. 第一级创建一级菜单；
 * 2. 没有第三级的第二级直接创建页面，并绑定到一级菜单；
 * 3. 存在第三级的第二级创建二级菜单，第三级创建页面；
 * 4. 仅维护 sys_menu、sys_system_menu、sys_page、sys_menu_page，
 *    不创建按钮、列或角色权限数据。
 */
set names utf8mb4;
start transaction;

set @ibp_system_id := (
    select system_id
    from sys_system
    where system_code = 'IBP'
    order by system_id
    limit 1
);

drop temporary table if exists tmp_ibp_level_one_menu;
create temporary table tmp_ibp_level_one_menu
(
    menu_key  varchar(64)  not null primary key,
    menu_name varchar(50)  not null,
    path      varchar(200) not null,
    order_num int          not null,
    icon      varchar(100) not null
);

insert into tmp_ibp_level_one_menu(menu_key, menu_name, path, order_num, icon)
values ('basic-data', '基础数据管理', 'ibp-basic-data', 1, 'database'),
       ('demand-data', '需求数据管理', 'ibp-demand-data', 2, 'clipboard-list'),
       ('supply-data', '供应数据管理', 'ibp-supply-data', 3, 'truck'),
       ('algorithm-operation', '算法运算管理', 'ibp-algorithm-operation', 4, 'calculator'),
       ('planning-data', '计划数据管理', 'ibp-planning-data', 5, 'chart-gantt'),
       ('planning-version', '计划多版本对比', 'ibp-planning-version', 6, 'git-compare'),
       ('planning-warning', '计划数据预警', 'ibp-planning-warning', 7, 'triangle-alert');

insert into sys_menu(menu_name, parent_id, order_num, path, is_frame, is_cache,
                     visible, status, icon, create_by, create_time, remark)
select definition.menu_name,
       0,
       definition.order_num,
       definition.path,
       1,
       0,
       '0',
       '0',
       definition.icon,
       'system',
       sysdate(),
       concat('IBP ', definition.menu_name, '一级菜单')
from tmp_ibp_level_one_menu definition
where @ibp_system_id is not null
  and not exists (select 1
                  from sys_menu menu_info
                  where menu_info.parent_id = 0
                    and (menu_info.path = definition.path
                      or menu_info.menu_name = definition.menu_name));

drop temporary table if exists tmp_ibp_resolved_menu;
create temporary table tmp_ibp_resolved_menu
(
    menu_key varchar(64) not null primary key,
    menu_id  bigint      not null
);

insert into tmp_ibp_resolved_menu(menu_key, menu_id)
select definition.menu_key, min(menu_info.menu_id)
from tmp_ibp_level_one_menu definition
         join sys_menu menu_info
              on menu_info.parent_id = 0
                  and (menu_info.path = definition.path
                    or menu_info.menu_name = definition.menu_name)
group by definition.menu_key;

insert ignore into sys_system_menu(system_id, menu_id)
select @ibp_system_id, resolved.menu_id
from tmp_ibp_resolved_menu resolved
where @ibp_system_id is not null;

drop temporary table if exists tmp_ibp_level_two_menu;
create temporary table tmp_ibp_level_two_menu
(
    parent_key varchar(64)  not null,
    menu_key   varchar(64)  not null primary key,
    menu_name  varchar(50)  not null,
    path       varchar(200) not null,
    order_num  int          not null,
    icon       varchar(100) not null
);

/* 只有包含第三级页面的第二级节点才创建为菜单。 */
insert into tmp_ibp_level_two_menu(parent_key, menu_key, menu_name, path, order_num, icon)
values ('basic-data', 'material-master-data', '物料主数据', 'ibp-material-master-data', 4, 'package'),
       ('basic-data', 'standard-process-data', '标准工艺数据', 'ibp-standard-process-data', 6, 'workflow'),
       ('basic-data', 'equipment-tool-information', '设备和工具信息', 'ibp-equipment-tool-information', 9, 'wrench'),
       ('basic-data', 'resource-relation', '物料/设备/工具关系', 'ibp-resource-relation', 10, 'share-2'),
       ('basic-data', 'financial-information', '财务信息', 'ibp-financial-information', 11,
        'circle-dollar-sign');

insert into sys_menu(menu_name, parent_id, order_num, path, is_frame, is_cache,
                     visible, status, icon, create_by, create_time, remark)
select definition.menu_name,
       parent_menu.menu_id,
       definition.order_num,
       definition.path,
       1,
       0,
       '0',
       '0',
       definition.icon,
       'system',
       sysdate(),
       concat('IBP ', definition.menu_name, '二级菜单')
from tmp_ibp_level_two_menu definition
         join tmp_ibp_resolved_menu parent_menu
              on parent_menu.menu_key = definition.parent_key
where @ibp_system_id is not null
  and not exists (select 1
                  from sys_menu menu_info
                  where menu_info.parent_id = parent_menu.menu_id
                    and (menu_info.path = definition.path
                      or menu_info.menu_name = definition.menu_name));

drop temporary table if exists tmp_ibp_level_two_resolved;
create temporary table tmp_ibp_level_two_resolved
(
    menu_key varchar(64) not null primary key,
    menu_id  bigint      not null
);

insert into tmp_ibp_level_two_resolved(menu_key, menu_id)
select definition.menu_key, min(menu_info.menu_id)
from tmp_ibp_level_two_menu definition
         join tmp_ibp_resolved_menu parent_menu
              on parent_menu.menu_key = definition.parent_key
         join sys_menu menu_info
              on menu_info.parent_id = parent_menu.menu_id
                  and (menu_info.path = definition.path
                    or menu_info.menu_name = definition.menu_name)
group by definition.menu_key;

insert into tmp_ibp_resolved_menu(menu_key, menu_id)
select menu_key, menu_id
from tmp_ibp_level_two_resolved;

insert ignore into sys_system_menu(system_id, menu_id)
select @ibp_system_id, resolved.menu_id
from tmp_ibp_level_two_menu definition
         join tmp_ibp_level_two_resolved resolved
              on resolved.menu_key = definition.menu_key
where @ibp_system_id is not null;

drop temporary table if exists tmp_ibp_page;
create temporary table tmp_ibp_page
(
    menu_key   varchar(64)  not null,
    page_name  varchar(50)  not null,
    path       varchar(200) not null,
    component  varchar(255) not null,
    route_name varchar(50)  not null primary key,
    order_num  int          not null,
    icon       varchar(100) not null
);

/* 没有第三级的第二级节点直接作为页面，menu_key 指向其一级菜单。 */
insert into tmp_ibp_page(menu_key, page_name, path, component, route_name, order_num, icon)
values ('basic-data', '生产组织', 'ibp/production-organization', 'hk-demand/ibp/production-organization/index',
        'ibp-production-organization', 1, 'network'),
       ('basic-data', '仓库信息', 'ibp/warehouse-information', 'hk-demand/ibp/warehouse-information/index',
        'ibp-warehouse-information', 2, 'warehouse'),
       ('basic-data', '物料仓库关系', 'ibp/material-warehouse-relation',
        'hk-demand/ibp/material-warehouse-relation/index', 'ibp-material-warehouse-relation', 3, 'link'),
       ('basic-data', '标准BOM数据', 'ibp/standard-bom-data', 'hk-demand/ibp/standard-bom-data/index',
        'ibp-standard-bom-data', 5, 'list-tree'),
       ('basic-data', '物料和工艺关系', 'ibp/material-process-relation',
        'hk-demand/ibp/material-process-relation/index', 'ibp-material-process-relation', 7, 'git-merge'),
       ('basic-data', '客户信息', 'ibp/customer-information', 'hk-demand/ibp/customer-information/index',
        'ibp-customer-information', 8, 'users'),

       ('demand-data', '预测需求', 'ibp/forecast-demand', 'hk-demand/ibp/forecast-demand/index',
        'ibp-forecast-demand', 1, 'chart-no-axes-combined'),
       ('demand-data', '订单信息', 'ibp/order-information', 'hk-demand/ibp/order-information/index',
        'ibp-order-information', 2, 'file-text'),
       ('demand-data', '净需求数据', 'ibp/net-demand-data', 'hk-demand/ibp/net-demand-data/index',
        'ibp-net-demand-data', 3, 'list-filter'),
       ('demand-data', '需求优先级管理', 'ibp/demand-priority', 'hk-demand/ibp/demand-priority/index',
        'ibp-demand-priority', 4, 'list-ordered'),
       ('demand-data', '需求数据版本管理', 'ibp/demand-version', 'hk-demand/ibp/demand-version/index',
        'ibp-demand-version', 5, 'history'),

       ('supply-data', '物料库存信息', 'ibp/material-inventory', 'hk-demand/ibp/material-inventory/index',
        'ibp-material-inventory', 1, 'boxes'),
       ('supply-data', '产能信息', 'ibp/capacity-information', 'hk-demand/ibp/capacity-information/index',
        'ibp-capacity-information', 2, 'gauge'),
       ('supply-data', '设备日历', 'ibp/equipment-calendar', 'hk-demand/ibp/equipment-calendar/index',
        'ibp-equipment-calendar', 3, 'calendar-days'),
       ('supply-data', '班组排班', 'ibp/team-scheduling', 'hk-demand/ibp/team-scheduling/index',
        'ibp-team-scheduling', 4, 'calendar-clock'),
       ('supply-data', '供应数据版本管理', 'ibp/supply-version', 'hk-demand/ibp/supply-version/index',
        'ibp-supply-version', 5, 'history'),

       ('algorithm-operation', '计划周期管理', 'ibp/planning-cycle', 'hk-demand/ibp/planning-cycle/index',
        'ibp-planning-cycle', 1, 'calendar-range'),
       ('algorithm-operation', '约束与目标配置', 'ibp/constraint-target', 'hk-demand/ibp/constraint-target/index',
        'ibp-constraint-target', 2, 'settings-2'),
       ('algorithm-operation', '算法运算监控', 'ibp/algorithm-monitoring',
        'hk-demand/ibp/algorithm-monitoring/index', 'ibp-algorithm-monitoring', 3, 'activity'),

       ('planning-data', '甘特图', 'ibp/gantt-chart', 'hk-demand/ibp/gantt-chart/index',
        'ibp-gantt-chart', 1, 'chart-gantt'),
       ('planning-data', '主生产计划报表', 'ibp/mps-report', 'hk-demand/ibp/mps-report/index',
        'ibp-mps-report', 2, 'table-2'),
       ('planning-data', '订单交期报表', 'ibp/order-delivery-report',
        'hk-demand/ibp/order-delivery-report/index', 'ibp-order-delivery-report', 3, 'table-2'),
       ('planning-data', '转/发运计划报表', 'ibp/transfer-shipping-report',
        'hk-demand/ibp/transfer-shipping-report/index', 'ibp-transfer-shipping-report', 4, 'table-2'),
       ('planning-data', '产能计划报表', 'ibp/capacity-plan-report',
        'hk-demand/ibp/capacity-plan-report/index', 'ibp-capacity-plan-report', 5, 'table-2'),
       ('planning-data', '物料需求计划报表', 'ibp/material-demand-report',
        'hk-demand/ibp/material-demand-report/index', 'ibp-material-demand-report', 6, 'table-2'),
       ('planning-data', '设备需求计划报表', 'ibp/equipment-demand-report',
        'hk-demand/ibp/equipment-demand-report/index', 'ibp-equipment-demand-report', 7, 'table-2'),
       ('planning-data', '工/装/模具需求计划报表', 'ibp/tool-demand-report',
        'hk-demand/ibp/tool-demand-report/index', 'ibp-tool-demand-report', 8, 'table-2'),
       ('planning-data', '库存计划报表', 'ibp/inventory-plan-report',
        'hk-demand/ibp/inventory-plan-report/index', 'ibp-inventory-plan-report', 9, 'table-2'),
       ('planning-data', '成本信息报表', 'ibp/cost-information-report',
        'hk-demand/ibp/cost-information-report/index', 'ibp-cost-information-report', 10, 'table-2'),

       ('planning-version', '计划数据版本管理', 'ibp/planning-data-version',
        'hk-demand/ibp/planning-data-version/index', 'ibp-planning-data-version', 1, 'history'),
       ('planning-version', '版本差异对比', 'ibp/version-difference',
        'hk-demand/ibp/version-difference/index', 'ibp-version-difference', 2, 'git-compare'),

       ('planning-warning', '预警数据管理', 'ibp/warning-data', 'hk-demand/ibp/warning-data/index',
        'ibp-warning-data', 1, 'triangle-alert'),
       ('planning-warning', '物料短缺预警', 'ibp/material-shortage-warning',
        'hk-demand/ibp/material-shortage-warning/index', 'ibp-material-shortage-warning', 2, 'package-x'),
       ('planning-warning', '设备短缺预警', 'ibp/equipment-shortage-warning',
        'hk-demand/ibp/equipment-shortage-warning/index', 'ibp-equipment-shortage-warning', 3, 'monitor-x'),
       ('planning-warning', '工/装/模具短缺预警', 'ibp/tool-shortage-warning',
        'hk-demand/ibp/tool-shortage-warning/index', 'ibp-tool-shortage-warning', 4, 'wrench'),
       ('planning-warning', '交付延期预警', 'ibp/delivery-delay-warning',
        'hk-demand/ibp/delivery-delay-warning/index', 'ibp-delivery-delay-warning', 5, 'clock-alert'),
       ('planning-warning', '库存呆滞预警', 'ibp/inventory-stagnation-warning',
        'hk-demand/ibp/inventory-stagnation-warning/index', 'ibp-inventory-stagnation-warning', 6, 'archive-x'),

       /* 以下为有第三级的页面，menu_key 指向升级后的二级菜单。 */
       ('material-master-data', '物料数据', 'ibp/material-data', 'hk-demand/ibp/material-data/index',
        'ibp-material-data', 1, 'package'),
       ('material-master-data', '替代料数据', 'ibp/substitute-material-data',
        'hk-demand/ibp/substitute-material-data/index', 'ibp-substitute-material-data', 2, 'replace'),
       ('material-master-data', '产品组', 'ibp/product-group', 'hk-demand/ibp/product-group/index',
        'ibp-product-group', 3, 'boxes'),
       ('standard-process-data', '产线管理', 'ibp/production-line', 'hk-demand/ibp/production-line/index',
        'ibp-production-line', 1, 'git-branch'),
       ('standard-process-data', '工艺路径', 'ibp/process-route', 'hk-demand/ibp/process-route/index',
        'ibp-process-route', 2, 'route'),
       ('standard-process-data', '工序信息', 'ibp/process-information', 'hk-demand/ibp/process-information/index',
        'ibp-process-information', 3, 'workflow'),
       ('equipment-tool-information', '设备信息', 'ibp/equipment-information',
        'hk-demand/ibp/equipment-information/index', 'ibp-equipment-information', 1, 'monitor-cog'),
       ('equipment-tool-information', '工/装/模具信息', 'ibp/tooling-information',
        'hk-demand/ibp/tooling-information/index', 'ibp-tooling-information', 2, 'wrench'),
       ('resource-relation', '物料-设备关系', 'ibp/material-equipment-relation',
        'hk-demand/ibp/material-equipment-relation/index', 'ibp-material-equipment-relation', 1, 'link'),
       ('resource-relation', '物料-工具关系', 'ibp/material-tool-relation',
        'hk-demand/ibp/material-tool-relation/index', 'ibp-material-tool-relation', 2, 'link'),
       ('resource-relation', '设备-工具关系', 'ibp/equipment-tool-relation',
        'hk-demand/ibp/equipment-tool-relation/index', 'ibp-equipment-tool-relation', 3, 'link'),
       ('financial-information', '销售单价', 'ibp/sales-unit-price', 'hk-demand/ibp/sales-unit-price/index',
        'ibp-sales-unit-price', 1, 'badge-dollar-sign'),
       ('financial-information', '币种转换', 'ibp/currency-conversion',
        'hk-demand/ibp/currency-conversion/index', 'ibp-currency-conversion', 2, 'arrow-left-right'),
       ('financial-information', '成本信息', 'ibp/cost-information', 'hk-demand/ibp/cost-information/index',
        'ibp-cost-information', 3, 'circle-dollar-sign');

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon, create_by, create_time, remark)
select 0,
       definition.page_name,
       definition.order_num,
       definition.path,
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
       concat('IBP ', definition.page_name, '页面')
from tmp_ibp_page definition
where @ibp_system_id is not null
  and not exists (select 1
                  from sys_page page_info
                  where page_info.route_name = definition.route_name
                     or page_info.path = definition.path);

drop temporary table if exists tmp_ibp_resolved_page;
create temporary table tmp_ibp_resolved_page
(
    route_name varchar(50) not null primary key,
    page_id    bigint      not null
);

insert into tmp_ibp_resolved_page(route_name, page_id)
select definition.route_name, min(page_info.page_id)
from tmp_ibp_page definition
         join sys_page page_info
              on page_info.route_name = definition.route_name
                  or page_info.path = definition.path
group by definition.route_name;

insert ignore into sys_menu_page(system_id, menu_id, page_id)
select @ibp_system_id, resolved_menu.menu_id, resolved_page.page_id
from tmp_ibp_page definition
         join tmp_ibp_resolved_menu resolved_menu
              on resolved_menu.menu_key = definition.menu_key
         join tmp_ibp_resolved_page resolved_page
              on resolved_page.route_name = definition.route_name
where @ibp_system_id is not null;

drop temporary table if exists tmp_ibp_resolved_page;
drop temporary table if exists tmp_ibp_page;
drop temporary table if exists tmp_ibp_level_two_resolved;
drop temporary table if exists tmp_ibp_level_two_menu;
drop temporary table if exists tmp_ibp_resolved_menu;
drop temporary table if exists tmp_ibp_level_one_menu;

commit;

select @ibp_system_id                                                     system_id,
       (select count(*) from sys_system_menu where system_id = @ibp_system_id) bound_menu_count,
       (select count(*) from sys_menu_page where system_id = @ibp_system_id)   bound_page_count;
