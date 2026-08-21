/*
 * 为计算规则输入参数增加数字输入值小数位数。
 * 脚本可重复执行，NUMBER 参数默认保留2位小数，其他类型不配置小数位数。
 */
set names utf8mb4;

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
    delimiter;

update sys_calculation_rule_input
set decimal_scale = case
                        when upper(input_type) = 'NUMBER' then coalesce(decimal_scale, 2)
                        else null
    end;
