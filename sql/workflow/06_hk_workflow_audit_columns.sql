-- 工作流发件箱与操作日志统一纳入 BaseEntity 审计字段。
-- 使用 IF NOT EXISTS，确保已执行旧版建表脚本的环境可以幂等升级。

alter table wf_operation_log
    add column if not exists create_by varchar(64) null comment '创建者',
    add column if not exists create_time datetime null comment '创建时间',
    add column if not exists update_by varchar(64) null comment '更新者',
    add column if not exists update_time datetime null comment '更新时间',
    add column if not exists remark varchar(500) null comment '备注';

alter table wf_event_outbox
    add column if not exists create_by varchar(64) null comment '创建者',
    add column if not exists update_by varchar(64) null comment '更新者',
    add column if not exists remark varchar(500) null comment '备注';
