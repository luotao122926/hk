-- 上传文件日志下拉数据源修复，需在 hk 数据库执行；可重复执行。
-- 后端需同步部署实现 BaseCodeEnum 的 FileOperationType、FileOperationStatus。
START TRANSACTION;

UPDATE sys_column c
    INNER JOIN sys_page p
ON p.page_id = c.page_id
    SET c.data_type = 'ENUM', c.data_source = CASE c.column_code
        WHEN 'operationType' THEN 'FileOperationType'
        WHEN 'status' THEN 'FileOperationStatus'
END
,
    c.data_source_params = NULL,
    c.update_by = 'system',
    c.update_time = NOW()
WHERE (p.component = 'hk-system/file-operation-logs/index' OR p.path = 'file-operation-logs')
  AND c.column_code IN ('operationType', 'status')
  AND (NOT (c.data_type <=> 'ENUM')
       OR NOT (c.data_source <=> CASE c.column_code
           WHEN 'operationType' THEN 'FileOperationType'
           WHEN 'status' THEN 'FileOperationStatus'
       END)
       OR c.data_source_params IS NOT NULL);

COMMIT;

SELECT c.page_id, c.column_code, c.data_type, c.data_source
FROM sys_column c
         INNER JOIN sys_page p ON p.page_id = c.page_id
WHERE (p.component = 'hk-system/file-operation-logs/index' OR p.path = 'file-operation-logs')
  AND c.column_code IN ('operationType', 'status')
ORDER BY c.page_id, c.column_code;
