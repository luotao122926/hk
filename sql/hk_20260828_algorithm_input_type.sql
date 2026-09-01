ALTER TABLE algorithm_execution_log
    ADD COLUMN input_type VARCHAR(16) NULL COMMENT '算法输入类型：JSON、FILE' AFTER business_type;

UPDATE algorithm_execution_log
SET input_type = 'JSON'
WHERE input_type IS NULL
   OR input_type = '';

ALTER TABLE algorithm_execution_log
    MODIFY COLUMN input_type VARCHAR (16) NOT NULL COMMENT '算法输入类型：JSON、FILE';
