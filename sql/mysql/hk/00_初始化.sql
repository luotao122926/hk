-- 从项目根目录使用 MySQL 客户端执行；部署变量见 sql/使用说明.md。
-- 先创建全部表，再按功能处理初始化数据与历史数据修正。
-- 已有环境仅执行审核过的变更区段，不将整个初始化入口作为自动升级器。
SOURCE sql/mysql/hk/00_创建数据库.sql;
SOURCE sql/mysql/hk/01_身份与组织/DDL.sql;
SOURCE sql/mysql/hk/02_页面与资源/DDL.sql;
SOURCE sql/mysql/hk/03_租户与数据源/DDL.sql;
SOURCE sql/mysql/hk/03_角色与数据权限/DDL.sql;
SOURCE sql/mysql/hk/04_公共日志/DDL.sql;
SOURCE sql/mysql/hk/04_公共消息/DDL.sql;
SOURCE sql/mysql/hk/04_系统工具/DDL.sql;
SOURCE sql/mysql/hk/05_算法执行/DDL.sql;
SOURCE sql/mysql/hk/06_接口集成/DDL.sql;
SOURCE sql/mysql/hk/07_任务调度/表结构.sql;
SOURCE sql/mysql/hk/08_工作流业务/表结构.sql;
SOURCE sql/mysql/hk/09_工作流引擎/表结构.sql;
SOURCE sql/mysql/hk/10_基础数据兼容/DDL.sql;
SOURCE sql/mysql/hk/11_需求管理/DDL.sql;
SOURCE sql/mysql/hk/99_历史调度兼容/表结构.sql;
SOURCE sql/mysql/hk/01_身份与组织/DML.sql;
SOURCE sql/mysql/hk/02_页面与资源/DML.sql;
SOURCE sql/mysql/hk/03_租户与数据源/DML.sql;
SOURCE sql/mysql/hk/03_角色与数据权限/DML.sql;
SOURCE sql/mysql/hk/04_公共日志/DML.sql;
SOURCE sql/mysql/hk/04_公共消息/DML.sql;
SOURCE sql/mysql/hk/04_系统工具/DML.sql;
SOURCE sql/mysql/hk/05_算法执行/DML.sql;
SOURCE sql/mysql/hk/06_接口集成/DML.sql;
SOURCE sql/mysql/hk/07_任务调度/初始化数据.sql;

SOURCE sql/mysql/hk/09_工作流引擎/初始化数据.sql;
SOURCE sql/mysql/hk/10_基础数据兼容/DML.sql;
SOURCE sql/mysql/hk/11_需求管理/DML.sql;

