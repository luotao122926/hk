-- 新版本通过 RemoteMessageService 写入 System 模块的 sys_message_outbox。
-- 是否发送消息及提示类型从 hk.algorithm.business-types 业务策略读取，不再写入执行日志。
drop table if exists algorithm_execution_notify;
drop table if exists algorithm_notify_config;
