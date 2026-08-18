-- 页面列增加枚举数据来源，用于记录 ENUM 类型对应的枚举对象完整标识。
alter table sys_column
    add column data_source varchar(255) null comment '枚举数据来源，对应枚举对象完整标识'
        after data_type;
