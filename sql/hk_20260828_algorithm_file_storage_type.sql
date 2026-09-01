ALTER TABLE algorithm_execution_config
    ADD COLUMN file_storage_type VARCHAR(32) NULL COMMENT '算法文件存储类型' AFTER algorithm_code;

UPDATE algorithm_execution_config
SET file_storage_type = 'MINIO'
WHERE file_storage_type IS NULL
   OR file_storage_type = '';

ALTER TABLE algorithm_execution_config
    MODIFY COLUMN file_storage_type VARCHAR (32) NOT NULL COMMENT '算法文件存储类型';
