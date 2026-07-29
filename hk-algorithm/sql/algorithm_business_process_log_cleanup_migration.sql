-- 新版本在完成消息消费时直接解析输出文件并调用业务处理器，不再保存业务解析过程日志。
drop table if exists algorithm_business_process_log;
