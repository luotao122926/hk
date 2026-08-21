/*
 * 将计算规则输入参数 JSON 迁移为独立明细表。
 * 本脚本要求 MySQL 8.0，并应在后端代码发布前执行。
 */
set names utf8mb4;

create table if not exists `sys_calculation_rule_input`
(
    `input_id`
    bigint
    not
    null
    auto_increment
    comment
    '输入参数标识',
    `rule_id`
    bigint
    not
    null
    comment
    '计算规则标识',
    `input_name`
    varchar
(
    100
) not null comment '表达式变量名',
    `input_label` varchar
(
    100
) not null comment '参数显示名称',
    `input_type` varchar
(
    20
) not null comment '参数数据类型',
    `decimal_scale` tinyint unsigned default null comment '数字输入值保留的小数位数',
    `required_flag` tinyint
(
    1
) not null default 0 comment '是否必填',
    `default_value` varchar
(
    500
) default null comment '参数默认值',
    `order_num` int not null default 0 comment '显示顺序',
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
    `input_id`
),
    unique key `uk_calculation_rule_input_name`
(
    `rule_id`,
    `input_name`
),
    key `idx_calculation_rule_input_order`
(
    `rule_id`,
    `order_num`
)
    ) engine=InnoDB default charset=utf8mb4 collate =utf8mb4_unicode_ci comment='计算规则输入参数表';

delimiter
$$
drop procedure if exists add_calculation_rule_input_decimal_scale$$
create procedure add_calculation_rule_input_decimal_scale()
begin
if
not exists (
    select 1
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_calculation_rule_input'
      and column_name = 'decimal_scale'
) then
alter table sys_calculation_rule_input
    add column decimal_scale tinyint unsigned default null
            comment '数字输入值保留的小数位数' after input_type;
end if;
end$$
call add_calculation_rule_input_decimal_scale()$$
drop procedure if exists add_calculation_rule_input_decimal_scale$$

drop procedure if exists migrate_calculation_rule_inputs$$
create procedure migrate_calculation_rule_inputs()
begin
if
exists (
    select 1
    from information_schema.columns
    where table_schema = database()
      and table_name = 'sys_calculation_rule'
      and column_name = 'input_definition'
) then
insert into sys_calculation_rule_input
    (rule_id, input_name, input_label, input_type, decimal_scale, required_flag, default_value,
     order_num, status, create_by, create_time, update_by, update_time, remark)
select r.rule_id,
       input_data.input_name,
       input_data.input_label,
       upper(input_data.input_type),
       case when upper(input_data.input_type) = 'NUMBER' then input_data.decimal_scale else null end,
       input_data.required_flag,
       input_data.default_value,
       input_data.order_num,
       '0',
       coalesce(nullif(r.create_by, ''), 'system'),
       coalesce(r.create_time, sysdate()),
       coalesce(nullif(r.update_by, ''), 'system'),
       coalesce(r.update_time, sysdate()),
       '由计算规则输入参数定义迁移'
from sys_calculation_rule r
         cross join json_table(
        case when json_valid(r.input_definition) then r.input_definition else json_array() end,
        '$[*]' columns (
        order_num for ordinality,
        input_name varchar(100) character set utf8mb4 collate utf8mb4_unicode_ci path '$.name',
        input_label varchar(100) character set utf8mb4 collate utf8mb4_unicode_ci path '$.label',
        input_type varchar(20) character set utf8mb4 collate utf8mb4_unicode_ci path '$.type',
        decimal_scale tinyint path '$.decimalScale' default '2' on empty,
        required_flag tinyint path '$.required' default '0' on empty,
        default_value varchar(500) character set utf8mb4 collate utf8mb4_unicode_ci
            path '$.defaultValue' null on empty
    )
                    ) input_data
where input_data.input_name is not null
  and input_data.input_label is not null
  and input_data.input_type is not null
  and not exists (select 1
                  from sys_calculation_rule_input existing
                  where existing.rule_id = r.rule_id
                    and existing.input_name = input_data.input_name collate utf8mb4_unicode_ci);

alter table sys_calculation_rule drop column input_definition;
end if;
end$$
call migrate_calculation_rule_inputs()$$
drop procedure if exists migrate_calculation_rule_inputs$$
    delimiter;

update sys_calculation_rule_input
set decimal_scale = case when upper(input_type) = 'NUMBER' then coalesce(decimal_scale, 2) else null end;
