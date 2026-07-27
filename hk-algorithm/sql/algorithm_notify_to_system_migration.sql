-- 执行前请先备份旧算法提醒配置和提醒快照数据。
alter table algorithm_execution_log
    add column notify_enabled tinyint(1) not null default 0 comment '是否写入系统提示消息'
        after callback_code,
    add column message_prompt_type varchar(32) not null default 'AUTO' comment '系统消息提示类型'
        after notify_enabled;

-- 新版本通过 RemoteMessageService 写入 System 模块的 sys_message_outbox。
drop table if exists algorithm_execution_notify;
drop table if exists algorithm_notify_config;
