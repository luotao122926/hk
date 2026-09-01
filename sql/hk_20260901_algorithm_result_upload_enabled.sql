/**
 * 增加算法最终结果上传控制字段。
 */
ALTER TABLE algorithm_execution_config
    ADD COLUMN IF NOT EXISTS result_upload_enabled TINYINT(1) NOT NULL DEFAULT 1
        COMMENT '是否将最终算法结果上传到文件服务器'
        AFTER local_file_policy;
