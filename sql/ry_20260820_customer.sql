/*
 * 创建客户信息表并注册客户管理页面、按钮和列数据。
 * 脚本可重复执行，不创建菜单，不绑定系统、菜单和页面，也不自动向角色授权。
 */
set names utf8mb4;
start transaction;

create table if not exists `customer`
(
    `id`
    bigint
    not
    null
    auto_increment
    comment
    '客户标识',
    `customer_code`
    varchar
(
    64
) not null comment '客户编码',
    `customer_name` varchar
(
    100
) not null comment '客户名称',
    `customer_level` varchar
(
    20
) not null comment '客户等级',
    `contact_phone` varchar
(
    32
) not null comment '联系方式，支持区号和手机号',
    `address` varchar
(
    500
) default null comment '客户地址',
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
    unique key `uk_customer_code`
(
    `customer_code`
),
    key `idx_customer_name`
(
    `customer_name`
),
    key `idx_customer_level`
(
    `customer_level`
),
    key `idx_customer_status`
(
    `status`
)
    ) engine = InnoDB
    default charset = utf8mb4
    collate = utf8mb4_unicode_ci comment ='客户信息表';

set
@customer_page_id := (
    select page_id
    from sys_page
    where route_name = 'customers'
       or path = 'customers'
    order by case when route_name = 'customers' then 0 else 1 end, page_id
    limit 1
);

set
@customer_page_order_num := coalesce(
    (
        select p.order_num
        from sys_page p
        where p.page_id = @customer_page_id
        limit 1
    ),
    11
);

insert into sys_page(parent_id, page_name, order_num, path, component, `query`, route_name,
                     is_frame, is_cache, visible, status, icon,
                     create_by, create_time, remark)
select 0,
       '客户管理',
       @customer_page_order_num,
       'customers',
       'hk-basic-data/customers/index',
       '',
       'customers',
       1,
       0,
       '0',
       '0',
       'users',
       'system',
       sysdate(),
       '客户基础资料管理页面' where @customer_page_id is null;

set
@customer_page_inserted := row_count();
set
@customer_page_id := case
    when @customer_page_id is not null then @customer_page_id
    when @customer_page_inserted = 1 then last_insert_id()
    else null
end;

update sys_page
set parent_id   = 0,
    page_name   = '客户管理',
    order_num   = @customer_page_order_num,
    path        = 'customers',
    component   = 'hk-basic-data/customers/index',
    `query`     = '',
    route_name  = 'customers',
    is_frame    = 1,
    is_cache    = 0,
    visible     = '0',
    status      = '0',
    icon        = 'users',
    update_by   = 'system',
    update_time = sysdate(),
    remark      = '客户基础资料管理页面'
where page_id = @customer_page_id;

update sys_btn customer_add_button
    left join sys_btn existing_customer_add_button
on existing_customer_add_button.page_id = customer_add_button.page_id
    and existing_customer_add_button.btn_name = '新增客户'
    set customer_add_button.btn_name = '新增客户', customer_add_button.order_num = 1, customer_add_button.update_by = 'system', customer_add_button.update_time = sysdate()
where customer_add_button.page_id = @customer_page_id
  and customer_add_button.btn_name = '新增'
  and existing_customer_add_button.btn_id is null;

insert into sys_btn(page_id, btn_name, order_num, status, create_by, create_time, remark)
select expected.page_id,
       expected.btn_name,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       concat('客户管理', expected.btn_name, '按钮')
from (select @customer_page_id page_id, '新增客户' btn_name, 1 order_num
      union all
      select @customer_page_id, '查询', 2
      union all
      select @customer_page_id, '重置', 3
      union all
      select @customer_page_id, '编辑', 4
      union all
      select @customer_page_id, '删除', 5) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_btn b
                  where b.page_id = expected.page_id
                    and b.btn_name = expected.btn_name);

update sys_btn b
    join (
    select @customer_page_id page_id, '新增客户' btn_name, 1 order_num
    union all select @customer_page_id, '查询', 2
    union all select @customer_page_id, '重置', 3
    union all select @customer_page_id, '编辑', 4
    union all select @customer_page_id, '删除', 5
    ) expected
on expected.page_id = b.page_id and expected.btn_name = b.btn_name
    set b.order_num = expected.order_num, b.status = '0', b.update_by = 'system', b.update_time = sysdate();

insert into sys_column(page_id, parent_id, column_code, column_name, data_type, data_source,
                       order_num, status, create_by, create_time, remark)
select expected.page_id,
       0,
       expected.column_code,
       expected.column_name,
       expected.data_type,
       case when expected.column_code = 'status' then 'CommonStatus' else null end,
       expected.order_num,
       '0',
       'system',
       sysdate(),
       '客户管理页面列权限'
from (select @customer_page_id page_id, 'id' column_code, '客户标识' column_name, 'NUMBER' data_type, 1 order_num
      union all
      select @customer_page_id, 'customerCode', '客户编码', 'STRING', 2
      union all
      select @customer_page_id, 'customerName', '客户名称', 'STRING', 3
      union all
      select @customer_page_id, 'customerLevel', '客户等级', 'STRING', 4
      union all
      select @customer_page_id, 'contactPhone', '联系方式', 'STRING', 5
      union all
      select @customer_page_id, 'address', '地址', 'STRING', 6
      union all
      select @customer_page_id, 'status', '状态', 'ENUM', 7
      union all
      select @customer_page_id, 'createBy', '创建人', 'STRING', 8
      union all
      select @customer_page_id, 'createTime', '创建时间', 'DATETIME', 9
      union all
      select @customer_page_id, 'updateBy', '更新人', 'STRING', 10
      union all
      select @customer_page_id, 'updateTime', '更新时间', 'DATETIME', 11
      union all
      select @customer_page_id, 'remark', '备注', 'STRING', 12) expected
where expected.page_id is not null
  and not exists (select 1
                  from sys_column c
                  where c.page_id = expected.page_id
                    and c.column_code = expected.column_code);

update sys_column c
    join (
    select @customer_page_id page_id, 'id' column_code, '客户标识' column_name, 'NUMBER' data_type, 1 order_num
    union all select @customer_page_id, 'customerCode', '客户编码', 'STRING', 2
    union all select @customer_page_id, 'customerName', '客户名称', 'STRING', 3
    union all select @customer_page_id, 'customerLevel', '客户等级', 'STRING', 4
    union all select @customer_page_id, 'contactPhone', '联系方式', 'STRING', 5
    union all select @customer_page_id, 'address', '地址', 'STRING', 6
    union all select @customer_page_id, 'status', '状态', 'ENUM', 7
    union all select @customer_page_id, 'createBy', '创建人', 'STRING', 8
    union all select @customer_page_id, 'createTime', '创建时间', 'DATETIME', 9
    union all select @customer_page_id, 'updateBy', '更新人', 'STRING', 10
    union all select @customer_page_id, 'updateTime', '更新时间', 'DATETIME', 11
    union all select @customer_page_id, 'remark', '备注', 'STRING', 12
    ) expected
on expected.page_id = c.page_id and expected.column_code = c.column_code
    set c.parent_id = 0, c.column_name = expected.column_name, c.data_type = expected.data_type, c.data_source = case
        when expected.column_code = 'status' then 'CommonStatus'
        else c.data_source
end
,
    c.order_num   = expected.order_num,
    c.status      = '0',
    c.update_by   = 'system',
    c.update_time = sysdate();

commit;

select @customer_page_id        page_id,
       @customer_page_order_num order_num;
