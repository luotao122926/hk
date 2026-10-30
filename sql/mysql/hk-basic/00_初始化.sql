-- 从项目根目录使用 MySQL 客户端执行；部署变量见 sql/使用说明.md。
-- 先创建全部表，再按功能处理初始化数据与历史数据修正。
-- 已有环境仅执行审核过的变更区段，不将整个初始化入口作为自动升级器。
SOURCE sql/mysql/hk-basic/00_创建数据库.sql;
SOURCE sql/mysql/hk-basic/01_基础主数据/DDL.sql;
SOURCE sql/mysql/hk-basic/02_需求管理/DDL.sql;
SOURCE sql/mysql/hk-basic/05_算法执行/DDL.sql;
SOURCE sql/mysql/hk-basic/01_基础主数据/DML.sql;
SOURCE sql/mysql/hk-basic/02_需求管理/DML.sql;
SOURCE sql/mysql/hk-basic/05_算法执行/DML.sql;
