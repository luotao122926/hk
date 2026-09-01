/**
 * 将算法文件上传控制字段统一命名为 upload_enabled，并移除本地删除策略字段。
 */
ALTER TABLE algorithm_execution_config
    CHANGE COLUMN result_upload_enabled upload_enabled TINYINT(1) NOT NULL DEFAULT 1
        COMMENT '是否将算法输入和结果文件上传到文件服务器';

ALTER TABLE algorithm_execution_config
    DROP COLUMN IF EXISTS local_file_policy,
    DROP COLUMN IF EXISTS delete_local_result;
