-- 从项目根目录执行；仅包含当前 HK 使用的数据库。
-- 执行前设置部署变量，详见 sql/使用说明.md。
SOURCE
sql/mysql/hk/00_初始化.sql;
SOURCE
sql/mysql/hk-basic/00_初始化.sql;
SOURCE
sql/mysql/nacos/00_初始化.sql;
