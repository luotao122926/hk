-- 页面列增加数据类型，存量数据按字符串类型处理。
alter table sys_column
    add column data_type varchar(20) not null default 'STRING'
        comment '数据类型：STRING字符串、NUMBER数字、ENUM枚举、BOOLEAN布尔、DATE日期、DATETIME日期时间'
        after column_name;
