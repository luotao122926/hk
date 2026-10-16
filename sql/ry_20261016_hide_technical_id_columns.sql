-- 禁用纯技术 ID 的展示与动态查询列，保留列记录、角色授权和数据权限配置。
-- 按页面路由和字段语义定位，不使用包含 id 的模糊匹配。
-- 关联名称下拉（API 类型）保留；仅能输入原始 ID 的关联列停用。
-- 在主库执行；执行后重新登录以重新加载服务端及浏览器中的权限快照。
set names utf8mb4;

drop temporary table if exists tmp_hidden_technical_column;
create temporary table tmp_hidden_technical_column (
    route_name varchar(100) not null,
    column_code varchar(64) not null,
    preserve_api tinyint not null default 0,
    primary key (route_name, column_code)
) default character set utf8mb4 collate utf8mb4_unicode_ci;

insert into tmp_hidden_technical_column(route_name, column_code)
values ('systems', 'systemId'),
       ('menus', 'menuId'),
       ('pages', 'pageId'),
       ('buttons', 'btnId'),
       ('columns', 'columnId'),
       ('users', 'userId'),
       ('role-users', 'userId'),
       ('roles', 'roleId'),
       ('depts', 'deptId'),
       ('posts', 'postId'),
       ('dicts', 'dictId'),
       ('dict-data', 'dictCode'),
       ('configs', 'configId'),
       ('notices', 'noticeId'),
       ('logininfor', 'infoId'),
       ('operlogs', 'operId'),
       ('tenants', 'tenantId'),
       ('data-source-configs', 'id'),
       ('interfaces', 'id'),
       ('messages', 'outboxId'),
       ('messages', 'deliveryId'),
       ('messages', 'messageId'),
       ('file-operation-logs', 'fileLogId'),
       ('jobs', 'id'),
       ('jobs', 'jobId'),
       ('executors', 'id'),
       ('logs', 'id'),
       ('logs', 'jobId'),
       ('production-lines', 'id'),
       ('organizations', 'id'),
       ('warehouses', 'id'),
       ('product-groups', 'id'),
       ('items', 'id'),
       ('item-substitutes', 'id'),
       ('item-specifications', 'id'),
       ('product-group-specifications', 'id'),
       ('equipments', 'id'),
       ('tools', 'id'),
       ('customers', 'id'),
       ('ibp-standard-bom-data', 'id'),
       ('workflow-business-types', 'currentFormVersionId'),
       ('workflow-business-types', 'currentProcessVersionId');

-- 兼容历史系统页面的单数路径和旧路由名，不依赖固定 page_id。
insert into tmp_hidden_technical_column(route_name, column_code)
values ('user', 'userId'),
       ('role', 'roleId'),
       ('menu', 'menuId'),
       ('dept', 'deptId'),
       ('post', 'postId'),
       ('dict', 'dictId'),
       ('config', 'configId'),
       ('notice', 'noticeId'),
       ('operlog', 'operId'),
       ('SystemPages', 'pageId'),
       ('SystemButtons', 'btnId'),
       ('SystemColumns', 'columnId');

insert into tmp_hidden_technical_column(route_name, column_code, preserve_api)
values ('production-lines', 'orgId', 1),
       ('warehouses', 'orgId', 1),
       ('organizations', 'parentId', 1),
       ('items', 'productGroupId', 1),
       ('item-substitutes', 'itemId', 1),
       ('item-substitutes', 'substituteItemId', 1),
       ('item-specifications', 'itemId', 1),
       ('product-group-specifications', 'productGroupId', 1),
       ('users', 'deptId', 1),
       ('user', 'deptId', 1),
       ('depts', 'parentId', 1),
       ('dept', 'parentId', 1),
       ('menus', 'parentId', 1),
       ('menu', 'parentId', 1),
       ('pages', 'systemId', 1),
       ('pages', 'menuId', 1),
       ('pages', 'parentId', 1),
       ('SystemPages', 'systemId', 1),
       ('SystemPages', 'menuId', 1),
       ('SystemPages', 'parentId', 1),
       ('buttons', 'pageId', 1),
       ('SystemButtons', 'pageId', 1),
       ('columns', 'pageId', 1),
       ('columns', 'parentId', 1),
       ('SystemColumns', 'pageId', 1),
       ('SystemColumns', 'parentId', 1);

-- 工作流内部标识也覆盖历史页面，不影响业务编码和版本号。
insert ignore into tmp_hidden_technical_column(route_name, column_code)
select p.route_name, field.column_code
from sys_page p
cross join (
    select 'id' column_code
    union all select 'applicationId'
    union all select 'taskId'
    union all select 'businessId'
    union all select 'eventId'
) field
where p.route_name like 'workflow-%';

start transaction;

update sys_column c
join sys_page p on p.page_id = c.page_id
join tmp_hidden_technical_column target
    on (p.route_name collate utf8mb4_unicode_ci = target.route_name
        or p.path collate utf8mb4_unicode_ci = target.route_name)
   and c.column_code collate utf8mb4_unicode_ci = target.column_code
set c.status = '1',
    c.update_by = 'system',
    c.update_time = sysdate()
where (c.status is null or c.status <> '1')
  and (target.preserve_api = 0 or upper(coalesce(c.data_type, '')) <> 'API');

-- 历史页面被移除后残留的主键列，以及旧接口文档页面的内部配置主键。
-- 只停用已确认的技术字段，不删除孤立资源或其授权关系。
update sys_column c
left join sys_page p on p.page_id = c.page_id
set c.status = '1',
    c.update_by = 'system',
    c.update_time = sysdate()
where (c.status is null or c.status <> '1')
  and (
      (p.page_id is null and c.column_code in ('id', 'systemId'))
      or (coalesce(p.component, '') = '' and p.path like '%/swagger-ui/index.html'
          and c.column_code = 'id')
  );

commit;

-- 核对结果：这些记录应全部为停用状态。
select p.route_name, c.column_id, c.column_code, c.column_name, c.status
from sys_column c
join sys_page p on p.page_id = c.page_id
join tmp_hidden_technical_column target
    on (p.route_name collate utf8mb4_unicode_ci = target.route_name
        or p.path collate utf8mb4_unicode_ci = target.route_name)
   and c.column_code collate utf8mb4_unicode_ci = target.column_code
where target.preserve_api = 0 or upper(coalesce(c.data_type, '')) <> 'API'
order by p.route_name, c.order_num, c.column_id;

drop temporary table tmp_hidden_technical_column;
