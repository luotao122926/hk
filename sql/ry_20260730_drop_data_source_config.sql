-- 每个服务改为独立配置主从数据源后，system 库不再保存连接信息。
DROP TABLE IF EXISTS `sys_data_source_config`;
