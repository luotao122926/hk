-- 角色数据权限主表与页面列条件表。
-- 该脚本可重复执行，字段快照由服务端根据页面列元数据生成。

create table if not exists sys_data_scope
(
    id              bigint       not null auto_increment comment '数据权限标识',
    role_id         bigint       not null comment '角色标识',
    scope_name      varchar(100) not null comment '权限名称',
    data_scope      char(1)      not null default '1' comment '数据范围（1全部 2自定义部门 3本部门 4本部门及下级 5仅本人）',
    dept_ids        text         null comment '自定义部门标识 JSON 数组',
    include_children tinyint(1)  not null default 0 comment '自定义部门是否包含下级',
    status          char(1)      not null default '0' comment '状态（0正常 1停用）',
    remark          varchar(500) null comment '备注',
    create_by       varchar(64)  null comment '创建者',
    create_time     datetime     null comment '创建时间',
    update_by       varchar(64)  null comment '更新者',
    update_time     datetime     null comment '更新时间',
    primary key (id),
    key idx_data_scope_role_status (role_id, status)
) engine = InnoDB default charset = utf8mb4 comment = '角色数据权限主表';

create table if not exists sys_data_scope_column
(
    id              bigint       not null auto_increment comment '条件标识',
    data_scope_id   bigint       not null comment '数据权限主表标识',
    page_id         bigint       not null comment '页面标识',
    page_name       varchar(200) not null comment '页面名称快照',
    column_id       bigint       not null comment '列标识',
    column_label    varchar(200) not null comment '列名称快照',
    field_code      varchar(128) not null comment '后端字段编码',
    data_type       varchar(32)  null comment '字段数据类型快照',
    data_source     text         null comment '字段数据来源快照',
    operator        varchar(32)  not null comment '过滤运算符',
    value_type      varchar(32)  null comment '条件值类型',
    value_content   text         null comment '条件值 JSON 内容',
    value_labels    text         null comment '条件标签 JSON 内容',
    order_num       int          not null default 0 comment '条件排序号',
    status          char(1)      not null default '0' comment '状态（0正常 1停用）',
    remark          varchar(500) null comment '备注',
    create_by       varchar(64)  null comment '创建者',
    create_time     datetime     null comment '创建时间',
    update_by       varchar(64)  null comment '更新者',
    update_time     datetime     null comment '更新时间',
    primary key (id),
    key idx_data_scope_column_scope (data_scope_id),
    key idx_data_scope_column_page (page_id),
    key idx_data_scope_column_column (column_id),
    constraint fk_data_scope_column_scope foreign key (data_scope_id) references sys_data_scope (id)
) engine = InnoDB default charset = utf8mb4 comment = '数据权限页面列条件表';

-- 将历史角色范围迁移为一条默认主记录；旧 sys_role.data_scope 和 sys_role_dept 暂不删除，便于回滚。
insert into sys_data_scope (role_id, scope_name, data_scope, dept_ids, include_children, status, remark,
                            create_by, create_time)
select r.role_id,
       concat('历史数据范围-', r.role_name),
       case when r.data_scope in ('1','2','3','4','5') then r.data_scope else '5' end,
       case when r.data_scope = '2' then
           coalesce((select cast(json_arrayagg(rd.dept_id) as char)
                     from sys_role_dept rd where rd.role_id = r.role_id), '[]')
            else '[]' end,
       0,
       case when r.data_scope in ('1','2','3','4','5') then r.status else '1' end,
       '由历史角色数据范围迁移',
       cast(r.create_by as char),
       r.create_time
from sys_role r
where not exists (select 1 from sys_data_scope s where s.role_id = r.role_id);
