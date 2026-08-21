/*
 * 为计算规则增加数字结果小数位数配置，并补充页面列权限。
 */
drop procedure if exists migrate_calculation_rule_decimal_scale;

delimiter
$$

create procedure migrate_calculation_rule_decimal_scale()
begin
    declare
column_count int default 0;

select count(*)
into column_count
from information_schema.columns
where table_schema = database()
  and table_name = 'sys_calculation_rule'
  and column_name = 'decimal_scale';

if
column_count = 0 then
alter table sys_calculation_rule
    add column decimal_scale tinyint unsigned null comment '数字结果保留的小数位数' after result_type;
end if;
end$$

delimiter ;

call migrate_calculation_rule_decimal_scale();
drop procedure if exists migrate_calculation_rule_decimal_scale;

update sys_calculation_rule
set decimal_scale = 2
where result_type = 'NUMBER'
  and decimal_scale is null;

set
@calculation_rule_page_id := (
    select page_id
    from sys_page
    where route_name = 'calculation-rules'
       or path in ('calculation-rules', 'calculationRule')
    order by case when route_name = 'calculation-rules' then 0 else 1 end, page_id
    limit 1
);

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select @calculation_rule_page_id,
       0,
       'decimalScale',
       '小数位数',
       'NUMBER',
       null,
       5,
       '0',
       'system',
       sysdate(),
       '数字结果保留的小数位数' where @calculation_rule_page_id is not null
  and not exists (
      select 1
      from sys_column
      where page_id = @calculation_rule_page_id
        and column_code = 'decimalScale'
  );

set
@decimal_scale_column_id := (
    select column_id
    from sys_column
    where page_id = @calculation_rule_page_id
      and column_code = 'decimalScale'
    order by column_id
    limit 1
);

update sys_column
set parent_id   = 0,
    column_name = '小数位数',
    data_type   = 'NUMBER',
    data_source = null,
    order_num   = 5,
    status      = '0',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '数字结果保留的小数位数'
where column_id = @decimal_scale_column_id;

insert
ignore into sys_role_column(role_id, system_id, menu_id, page_id, column_id)
select role_id, system_id, menu_id, page_id, @decimal_scale_column_id
from sys_role_page
where page_id = @calculation_rule_page_id
  and @decimal_scale_column_id is not null;
