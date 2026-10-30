-- 2026-10-30：补齐定时任务基础列权限，并将文件日志操作人统一为创建人。
-- 在 hk 数据库执行，可重复执行；保留既有角色授权，不新增默认授权。
START TRANSACTION;

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type,
                        order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, fields.column_code, fields.column_name, fields.data_type,
       fields.order_num, '0', 'system', NOW()
FROM sys_page p
CROSS JOIN (
    SELECT 'createTime' AS column_code, '创建时间' AS column_name, 'DATETIME' AS data_type, 15 AS order_num
    UNION ALL
    SELECT 'remark', '备注', 'STRING', 16
) fields
WHERE p.component = 'hk-job/jobs/index'
  AND NOT EXISTS (
    SELECT 1 FROM sys_column c
    WHERE c.page_id = p.id AND c.column_code = fields.column_code
);

-- 尚无创建人列时沿用原列记录，保留其已有角色授权。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
LEFT JOIN sys_column current_column
    ON current_column.page_id = c.page_id AND current_column.column_code = 'createBy'
SET c.column_code = 'createBy', c.column_name = '创建人',
    c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'hk-system/file-operation-logs/index'
  AND c.column_code = 'operName'
  AND current_column.id IS NULL;

INSERT INTO sys_column (page_id, page_name, parent_id, column_code, column_name, data_type,
                        order_num, status, create_by, create_time)
SELECT p.id, p.page_name, 0, 'createBy', '创建人', 'STRING', 12, '0', 'system', NOW()
FROM sys_page p
WHERE p.component = 'hk-system/file-operation-logs/index'
  AND NOT EXISTS (
    SELECT 1 FROM sys_column c
    WHERE c.page_id = p.id AND c.column_code = 'createBy'
);

-- 同步已改名列的数据权限字段快照。
UPDATE sys_data_scope_column d
JOIN sys_column c ON c.id = d.column_id
JOIN sys_page p ON p.id = c.page_id
SET d.field_code = 'createBy', d.column_label = '创建人',
    d.update_by = 'system', d.update_time = NOW()
WHERE p.component = 'hk-system/file-operation-logs/index'
  AND c.column_code = 'createBy' AND d.field_code = 'operName';

-- 已同时存在新旧列时停用旧列，避免动态查询继续使用已删除的属性。
UPDATE sys_column c
JOIN sys_page p ON p.id = c.page_id
SET c.status = '1', c.update_by = 'system', c.update_time = NOW()
WHERE p.component = 'hk-system/file-operation-logs/index'
  AND c.column_code = 'operName' AND c.status <> '1';

COMMIT;
