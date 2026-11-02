-- 从项目根目录通过 MySQL 客户端执行，SOURCE 路径相对当前工作目录。
-- HK 管理员和租户部署参数详见 sql/使用说明.md。
SOURCE
sql/mysql/nacos/00_创建数据库.sql;
SOURCE
sql/mysql/nacos/01_配置中心/表结构.sql;
SOURCE
sql/mysql/nacos/01_配置中心/初始化数据.sql;
