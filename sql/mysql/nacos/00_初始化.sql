-- 从项目根目录使用 MySQL 客户端执行；部署变量见 sql/使用说明.md。
-- 先创建全部表，再按功能处理初始化数据与历史数据修正。
-- 已有环境仅执行审核过的变更区段，不将整个初始化入口作为自动升级器。
SOURCE sql/mysql/nacos/00_创建数据库.sql;
SOURCE sql/mysql/nacos/01_配置中心/DDL.sql;
SOURCE sql/mysql/nacos/01_配置中心/DML.sql;
