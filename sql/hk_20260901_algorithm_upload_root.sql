/**
 * 增加算法输入和结果文件上传根目录。
 */
ALTER TABLE algorithm_execution_config
    ADD COLUMN IF NOT EXISTS upload_root VARCHAR(500) NULL
        COMMENT '输入和结果文件上传根目录'
        AFTER algorithm_root;
