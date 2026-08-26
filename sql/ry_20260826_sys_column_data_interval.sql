-- 扩展页面列数据类型说明，增加时间区间类型。
ALTER TABLE `sys_column`
    MODIFY COLUMN `data_type` VARCHAR(20) NOT NULL DEFAULT 'STRING'
        COMMENT '数据类型：STRING字符串、NUMBER数字、ENUM枚举、API接口、BOOLEAN布尔、DATE日期、DATA_INTERVAL时间区间、DATETIME日期时间';
