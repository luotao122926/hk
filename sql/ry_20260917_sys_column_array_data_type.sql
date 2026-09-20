/* 页面列增加 ARRAY 静态选项类型，并扩展数据来源字段容量。 */
alter table sys_column
    modify column data_source text null comment '枚举缓存键、静态选项JSON数组或API网关相对路径';

/* ARRAY 数据来源格式示例：[{"label":"启用","value":"0"},{"label":"停用","value":"1"}] */
