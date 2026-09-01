/*
 * 算法结果文件本地保留策略。
 */
ALTER TABLE algorithm_execution_config
    ADD COLUMN IF NOT EXISTS delete_local_result TINYINT(1) NOT NULL DEFAULT 1
        COMMENT '结果上传后是否删除本地执行目录';
