/*
 * 将计算规则页面绑定到系统管理平台的“系统工具”菜单。
 * 脚本可重复执行，并保留计算规则页面已有角色的访问权限。
 */
set names utf8mb4;
start transaction;

set
@system_id := (
    select system_id
    from sys_system
    where system_code = 'system'
       or system_type = '0'
    order by case when system_code = 'system' then 0 else 1 end, system_id
    limit 1
);

set
@system_tool_menu_id := (
    select m.menu_id
    from sys_menu m
    join sys_system_menu sm on sm.menu_id = m.menu_id
    where sm.system_id = @system_id
      and m.menu_name = '系统工具'
      and m.status = '0'
    order by m.order_num, m.menu_id
    limit 1
);

set
@calculation_rule_page_id := (
    select page_id
    from sys_page
    where page_name = '计算规则'
       or route_name = 'calculation-rules'
       or path in ('calculation-rules', 'calculationRule')
    order by case when route_name = 'calculation-rules' then 0 else 1 end, page_id
    limit 1
);

set
@calculation_rule_order_num := coalesce(
    (
        select p.order_num
        from sys_page p
        join sys_menu_page mp on mp.page_id = p.page_id
        where mp.system_id = @system_id
          and mp.menu_id = @system_tool_menu_id
          and p.page_id = @calculation_rule_page_id
        limit 1
    ),
    (
        select coalesce(max(p.order_num), 0) + 1
        from sys_page p
        join sys_menu_page mp on mp.page_id = p.page_id
        where mp.system_id = @system_id
          and mp.menu_id = @system_tool_menu_id
    ),
    1
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon,
                     create_by, create_time, remark)
select 0,
       '计算规则',
       @calculation_rule_order_num,
       'calculation-rules',
       'hk-system/calculation-rules/index',
       '',
       'calculation-rules',
       1,
       0,
       '0',
       '0',
       'calculator',
       'system',
       sysdate(),
       '计算规则配置与在线测试页面' where @calculation_rule_page_id is null
  and @system_id is not null
  and @system_tool_menu_id is not null;

set
@calculation_rule_page_inserted := row_count();
set
@calculation_rule_page_id := case
    when @calculation_rule_page_id is not null then @calculation_rule_page_id
    when @calculation_rule_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set parent_id   = 0,
    page_name   = '计算规则',
    order_num   = @calculation_rule_order_num,
    path        = 'calculation-rules',
    component   = 'hk-system/calculation-rules/index',
    `query`     = '',
    route_name  = 'calculation-rules',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'calculator',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '计算规则配置与在线测试页面'
where page_id = @calculation_rule_page_id;

drop
temporary table if exists tmp_calculation_rule_roles;
create
temporary table tmp_calculation_rule_roles
(
    role_id bigint not null primary key
);

insert
ignore into tmp_calculation_rule_roles(role_id)
select role_id
from sys_role_page
where system_id = @system_id
  and page_id = @calculation_rule_page_id;

insert
ignore into tmp_calculation_rule_roles(role_id)
select role_id
from sys_role_menu
where system_id = @system_id
  and menu_id = @system_tool_menu_id;

insert
ignore into sys_role_menu(role_id, system_id, menu_id)
select role_id, @system_id, @system_tool_menu_id
from tmp_calculation_rule_roles
where @system_id is not null
  and @system_tool_menu_id is not null;

delete
from sys_role_btn
where system_id = @system_id
  and page_id = @calculation_rule_page_id;

delete
from sys_role_column
where system_id = @system_id
  and page_id = @calculation_rule_page_id;

delete
from sys_role_page
where system_id = @system_id
  and page_id = @calculation_rule_page_id;

delete
from sys_menu_page
where system_id = @system_id
  and page_id = @calculation_rule_page_id;

insert
ignore into sys_menu_page(system_id, menu_id, page_id)
select @system_id,
       @system_tool_menu_id,
       @calculation_rule_page_id where @system_id is not null
  and @system_tool_menu_id is not null
  and @calculation_rule_page_id is not null;

insert
ignore into sys_role_page(role_id, system_id, menu_id, page_id)
select role_id, @system_id, @system_tool_menu_id, @calculation_rule_page_id
from tmp_calculation_rule_roles
where @system_id is not null
  and @system_tool_menu_id is not null
  and @calculation_rule_page_id is not null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat('计算规则', expected.btn_name, '按钮')
from (select @calculation_rule_page_id page_id, '查询' btn_name, 1 order_num
      union all
      select @calculation_rule_page_id, '新增', 2
      union all
      select @calculation_rule_page_id, '重置', 3
      union all
      select @calculation_rule_page_id, '编辑', 4
      union all
      select @calculation_rule_page_id, '删除', 5) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_btn b
                  where b.page_id = expected.page_id
                    and b.btn_name = expected.btn_name);

update sys_btn b
    join (
    select @calculation_rule_page_id page_id, '查询' btn_name, 1 order_num union all
    select @calculation_rule_page_id, '新增', 2 union all
    select @calculation_rule_page_id, '重置', 3 union all
    select @calculation_rule_page_id, '编辑', 4 union all
    select @calculation_rule_page_id, '删除', 5
    ) expected
on expected.page_id = b.page_id and expected.btn_name = b.btn_name
    set b.order_num = expected.order_num, b.status = '0', b.update_by = 'system', b.update_time = sysdate();

insert
ignore into sys_role_btn(role_id, system_id, menu_id, page_id, btn_id)
select roles.role_id, @system_id, @system_tool_menu_id, @calculation_rule_page_id, b.btn_id
from tmp_calculation_rule_roles roles
         join sys_btn b on b.page_id = @calculation_rule_page_id and b.status = '0';

set
@input_definitions_column_id := (
    select column_id
    from sys_column
    where page_id = @calculation_rule_page_id
      and column_code = 'inputDefinitions'
    order by column_id
    limit 1
);

update sys_column c
set c.column_code = 'inputDefinitions',
    c.column_name = '参数数量',
    c.data_type   = 'NUMBER',
    c.update_by   = 'system',
    c.update_time = sysdate()
where c.page_id = @calculation_rule_page_id
  and c.column_code = 'inputDefinition'
  and @input_definitions_column_id is null;

delete
from sys_column
where page_id = @calculation_rule_page_id
  and column_code = 'inputDefinition';

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select expected.page_id,
       0,
       expected.column_code,
       expected.column_name,
       expected.data_type,
       null,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       '计算规则页面列权限'
from (select @calculation_rule_page_id page_id,
             'ruleCode'                column_code,
             '规则编码'                column_name,
             'STRING'                  data_type,
             1                         order_num
      union all
      select @calculation_rule_page_id, 'ruleName', '规则名称', 'STRING', 2
      union all
      select @calculation_rule_page_id, 'expression', '公式', 'STRING', 3
      union all
      select @calculation_rule_page_id, 'resultType', '返回类型', 'ENUM', 4
      union all
      select @calculation_rule_page_id, 'decimalScale', '小数位数', 'NUMBER', 5
      union all
      select @calculation_rule_page_id, 'inputDefinitions', '参数数量', 'NUMBER', 6
      union all
      select @calculation_rule_page_id, 'status', '状态', 'ENUM', 7
      union all
      select @calculation_rule_page_id, 'createBy', '创建人', 'STRING', 8
      union all
      select @calculation_rule_page_id, 'createTime', '创建时间', 'DATETIME', 9
      union all
      select @calculation_rule_page_id, 'updateBy', '更新人', 'STRING', 10
      union all
      select @calculation_rule_page_id, 'updateTime', '更新时间', 'DATETIME', 11
      union all
      select @calculation_rule_page_id, 'remark', '备注', 'STRING', 12) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_column c
                  where c.page_id = expected.page_id
                    and c.column_code = expected.column_code);

update sys_column c
    join (
    select @calculation_rule_page_id page_id, 'ruleCode' column_code, '规则编码' column_name,
    'STRING' data_type, 1 order_num union all
    select @calculation_rule_page_id, 'ruleName', '规则名称', 'STRING', 2 union all
    select @calculation_rule_page_id, 'expression', '公式', 'STRING', 3 union all
    select @calculation_rule_page_id, 'resultType', '返回类型', 'ENUM', 4 union all
    select @calculation_rule_page_id, 'decimalScale', '小数位数', 'NUMBER', 5 union all
    select @calculation_rule_page_id, 'inputDefinitions', '参数数量', 'NUMBER', 6 union all
    select @calculation_rule_page_id, 'status', '状态', 'ENUM', 7 union all
    select @calculation_rule_page_id, 'createBy', '创建人', 'STRING', 8 union all
    select @calculation_rule_page_id, 'createTime', '创建时间', 'DATETIME', 9 union all
    select @calculation_rule_page_id, 'updateBy', '更新人', 'STRING', 10 union all
    select @calculation_rule_page_id, 'updateTime', '更新时间', 'DATETIME', 11 union all
    select @calculation_rule_page_id, 'remark', '备注', 'STRING', 12
    ) expected
on expected.page_id = c.page_id and expected.column_code = c.column_code
    set c.parent_id = 0, c.column_name = expected.column_name, c.data_type = expected.data_type, c.order_num = expected.order_num, c.status = '0', c.update_by = 'system', c.update_time = sysdate();

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select roles.role_id, @system_id, @system_tool_menu_id, @calculation_rule_page_id, c.column_id
from tmp_calculation_rule_roles roles
         join sys_column c on c.page_id = @calculation_rule_page_id and c.status = '0';

drop
temporary table if exists tmp_calculation_rule_roles;
commit;

select @system_id                  system_id,
       @system_tool_menu_id        menu_id,
       @calculation_rule_page_id   page_id,
       @calculation_rule_order_num order_num;
