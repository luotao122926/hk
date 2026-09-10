/*
 * 为操作日志表补充项目统一基础审计字段。
 * 已存在数据库执行一次；新环境请同步更新建表脚本。
 */
ALTER TABLE sys_oper_log
    ADD COLUMN IF NOT EXISTS create_by VARCHAR (64) DEFAULT '' COMMENT '创建人',
    ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    ADD COLUMN IF NOT EXISTS update_by VARCHAR (64) DEFAULT '' COMMENT '更新人',
    ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    ADD COLUMN IF NOT EXISTS remark VARCHAR (500) DEFAULT NULL COMMENT '备注';
