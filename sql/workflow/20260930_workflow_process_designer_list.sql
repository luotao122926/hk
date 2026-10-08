-- 流程设计页改为先查询流程定义，再通过新增或编辑入口进入独立画布工作区。
-- 补齐动态查询字段、列权限和按钮资源，不改变业务表结构，也不授予角色权限。
insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select page_info.page_id, definition.btn_name, definition.order_num, '0', 'system', sysdate(), definition.remark
from sys_page page_info
         join (
    select '新增' btn_name, 2 order_num, '选择流程定义并进入新的流程设计' remark
    union all select '编辑', 3, '打开已有流程设计工作区'
) definition
where page_info.route_name = 'workflow-processes'
  and not exists (
    select 1
    from sys_btn button_info
    where button_info.page_id = page_info.page_id
      and button_info.btn_name = definition.btn_name
  );

update sys_btn button_info
         join sys_page page_info on page_info.page_id = button_info.page_id
set button_info.order_num = case button_info.btn_name
                                when '查询' then 1
                                when '新增' then 2
                                when '编辑' then 3
                                when '保存草稿' then 4
                                when '联合发布' then 5
                                else button_info.order_num
    end,
    button_info.update_by = 'system',
    button_info.update_time = sysdate()
where page_info.route_name = 'workflow-processes'
  and button_info.btn_name in ('查询', '新增', '编辑', '保存草稿', '联合发布');

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       data_source_params, order_num, status, create_by, create_time, remark)
select page_info.page_id, 0, definition.column_code, definition.column_name,
       definition.data_type, definition.data_source, null, definition.order_num,
       '0', 'system', sysdate(), '流程设计列表查询与展示列'
from sys_page page_info
         join (
    select 'businessType' column_code, '业务类型' column_name, 'ENUM' data_type,
           'WorkflowBusinessTypeEnum' data_source, 1 order_num
    union all select 'businessName', '业务名称', 'STRING', null, 2
    union all select 'processCode', '流程编码', 'STRING', null, 3
    union all select 'processName', '流程名称', 'STRING', null, 4
    union all select 'currentProcessVersionNo', '当前版本', 'NUMBER', null, 5
    union all select 'status', '状态', 'ARRAY', '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', 6
) definition
where page_info.route_name = 'workflow-processes'
  and not exists (
    select 1
    from sys_column column_info
    where column_info.page_id = page_info.page_id
      and column_info.column_code = definition.column_code
  );

update sys_column column_info
         join sys_page page_info on page_info.page_id = column_info.page_id
         join (
    select 'businessType' column_code, '业务类型' column_name, 'ENUM' data_type,
           'WorkflowBusinessTypeEnum' data_source, 1 order_num
    union all select 'businessName', '业务名称', 'STRING', null, 2
    union all select 'processCode', '流程编码', 'STRING', null, 3
    union all select 'processName', '流程名称', 'STRING', null, 4
    union all select 'currentProcessVersionNo', '当前版本', 'NUMBER', null, 5
    union all select 'status', '状态', 'ARRAY', '[{"label":"启用","value":"0"},{"label":"停用","value":"1"}]', 6
) definition on definition.column_code = column_info.column_code
set column_info.parent_id = 0,
    column_info.column_name = definition.column_name,
    column_info.data_type = definition.data_type,
    column_info.data_source = definition.data_source,
    column_info.data_source_params = null,
    column_info.order_num = definition.order_num,
    column_info.status = '0',
    column_info.update_by = 'system',
    column_info.update_time = sysdate(),
    column_info.remark = '流程设计列表查询与展示列'
where page_info.route_name = 'workflow-processes';

commit;
