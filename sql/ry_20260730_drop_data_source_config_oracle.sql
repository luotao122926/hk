-- 每个服务改为独立配置主从数据源后，system 库不再保存连接信息。
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE sys_data_source_config';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -942 THEN
            RAISE;
        END IF;
END;
/
