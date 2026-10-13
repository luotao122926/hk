-- 已有工作流页面的增量资源迁移：表单独立发布、流程版本列表。
-- 不变更业务表，不执行初始化或重置，不自动授予角色权限。
set names utf8mb4;
start transaction;

update sys_column c
inner join sys_page p on p.page_id = c.page_id
set c.data_type = 'ARRAY',
    c.data_source = '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"}]',
    c.update_by = 'system', c.update_time = sysdate()
where p.route_name = 'workflow-forms' and c.column_code = 'versionStatus';

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select page_id, '发布', 5, '0', 'system', sysdate(), '表单草稿独立发布'
from sys_page p
where p.route_name = 'workflow-forms'
  and not exists (select 1 from sys_btn b where b.page_id = p.page_id and b.btn_name = '发布');

-- 将旧的定义状态列迁移为设计版本状态，保留已有列标识及角色授权。
update sys_column c
inner join sys_page p on p.page_id = c.page_id
left join sys_column existing on existing.page_id = c.page_id and existing.column_code = 'versionStatus'
set c.column_code = 'versionStatus', c.column_name = '版本状态', c.data_type = 'ARRAY',
    c.data_source = '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"},{"label":"已替代","value":"SUPERSEDED"}]',
    c.order_num = 5, c.update_by = 'system', c.update_time = sysdate()
where p.route_name = 'workflow-processes' and c.column_code = 'status' and existing.column_id is null;

update sys_column c
inner join sys_page p on p.page_id = c.page_id
set c.status = '1', c.update_by = 'system', c.update_time = sysdate()
where p.route_name = 'workflow-processes' and c.column_code = 'status';

drop temporary table if exists tmp_workflow_design_columns;
create temporary table tmp_workflow_design_columns (
    column_code varchar(64) character set utf8mb4 collate utf8mb4_unicode_ci primary key,
    column_name varchar(100) not null,
    data_type varchar(20) not null,
    data_source varchar(500),
    order_num int not null
);
insert into tmp_workflow_design_columns(column_code, column_name, data_type, data_source, order_num)
values ('businessType', '业务类型', 'ENUM', 'WorkflowBusinessTypeEnum', 1),
       ('definitionCode', '定义编码', 'STRING', null, 2),
       ('definitionName', '定义名称', 'STRING', null, 3),
       ('versionNo', '流程版本', 'NUMBER', null, 4),
       ('versionStatus', '版本状态', 'ARRAY', '[{"label":"草稿","value":"DRAFT"},{"label":"已发布","value":"PUBLISHED"},{"label":"已替代","value":"SUPERSEDED"}]', 5),
       ('formVersionNo', '表单版本', 'NUMBER', null, 6),
       ('createTime', '创建时间', 'DATETIME', null, 7);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select p.page_id, 0, expected.column_code, expected.column_name, expected.data_type,
       expected.data_source, expected.order_num, '0', 'system', sysdate(), '流程设计版本列表资源'
from sys_page p
cross join tmp_workflow_design_columns expected
where p.route_name = 'workflow-processes'
  and not exists (
    select 1 from sys_column c where c.page_id = p.page_id
      and c.column_code collate utf8mb4_unicode_ci = expected.column_code
  );

update sys_column c
inner join sys_page p on p.page_id = c.page_id
inner join tmp_workflow_design_columns expected
        on c.column_code collate utf8mb4_unicode_ci = expected.column_code
set c.column_name = expected.column_name, c.data_type = expected.data_type,
    c.data_source = expected.data_source, c.order_num = expected.order_num,
    c.update_by = 'system', c.update_time = sysdate()
where p.route_name = 'workflow-processes';

drop temporary table if exists tmp_workflow_design_columns;
commit;
