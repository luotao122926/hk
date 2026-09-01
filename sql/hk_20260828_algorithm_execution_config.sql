CREATE TABLE IF NOT EXISTS algorithm_execution_config
(
    config_id
    BIGINT
    NOT
    NULL
    COMMENT
    '配置主键',
    business_type
    VARCHAR
(
    64
) NOT NULL COMMENT '算法业务类型',
    input_type VARCHAR
(
    16
) NOT NULL COMMENT '算法输入类型：JSON、FILE',
    algorithm_code VARCHAR
(
    64
) NOT NULL COMMENT '算法编码',
    algorithm_root VARCHAR
(
    500
) NOT NULL COMMENT '算法执行根目录',
    file_storage_type VARCHAR
(
    32
) NOT NULL COMMENT '算法文件存储类型',
    timeout_seconds BIGINT NOT NULL DEFAULT 3600 COMMENT '单次运行最大持续秒数',
    message_channel VARCHAR
(
    32
) NOT NULL COMMENT '算法内部事件消息通道',
    message_send_type VARCHAR
(
    64
) NULL COMMENT '次级消息发送类型',
    notify_enabled TINYINT
(
    1
) NOT NULL DEFAULT 0 COMMENT '是否写入系统提示消息',
    local_file_policy VARCHAR
(
    32
) NOT NULL DEFAULT 'DELETE' COMMENT '本地文件策略：DELETE、KEEP、KEEP_ON_FAILURE',
    result_upload_enabled TINYINT
(
    1
) NOT NULL DEFAULT 1 COMMENT '是否将最终算法结果上传到文件服务器',
    message_prompt_type VARCHAR
(
    32
) NOT NULL DEFAULT 'AUTO' COMMENT '系统消息提示类型',
    status CHAR
(
    1
) NOT NULL DEFAULT '0' COMMENT '配置状态：0启用、1停用',
    create_by VARCHAR
(
    64
) NULL COMMENT '创建者',
    create_time DATETIME NULL COMMENT '创建时间',
    update_by VARCHAR
(
    64
) NULL COMMENT '更新者',
    update_time DATETIME NULL COMMENT '更新时间',
    remark VARCHAR
(
    500
) NULL COMMENT '备注',
    PRIMARY KEY
(
    config_id
),
    UNIQUE KEY uk_algorithm_execution_business_input
(
    business_type,
    input_type
)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COMMENT = '算法执行配置';

ALTER TABLE algorithm_execution_config
    ADD COLUMN IF NOT EXISTS algorithm_root VARCHAR (500) NULL
    COMMENT '算法执行根目录'
    AFTER algorithm_code;

ALTER TABLE algorithm_execution_config
DROP
COLUMN IF EXISTS terminal_status_codes,
    DROP COLUMN IF EXISTS success_status_codes,
    DROP COLUMN IF EXISTS windows_command,
    DROP COLUMN IF EXISTS linux_command;

INSERT INTO algorithm_execution_config
(config_id, business_type, input_type, algorithm_code, algorithm_root, file_storage_type,
 timeout_seconds, message_channel,
 message_send_type, notify_enabled, local_file_policy, result_upload_enabled, message_prompt_type, status,
 create_by, create_time, update_by, update_time, remark)
VALUES (1, 'AP', 'JSON', 'APS_V3', 'C:/algorithm-scripts', 'MINIO',
        3600,
        'MQ', 'rocketMq', 0, 'DELETE', 1, 'AUTO', '0', 'system', NOW(), 'system', NOW(), 'AP JSON输入配置'),
       (2, 'AP', 'FILE', 'APS_V3', 'C:/algorithm-scripts', 'MINIO',
        3600,
        'MQ', 'rocketMq', 0, 'DELETE', 1, 'AUTO', '0', 'system', NOW(), 'system', NOW(), 'AP文件输入配置') ON DUPLICATE KEY
UPDATE
    algorithm_code =
VALUES (algorithm_code), algorithm_root =
VALUES (algorithm_root), file_storage_type =
VALUES (file_storage_type), timeout_seconds =
VALUES (timeout_seconds), message_channel =
VALUES (message_channel), message_send_type =
VALUES (message_send_type), notify_enabled =
VALUES (notify_enabled), local_file_policy =
VALUES (local_file_policy), result_upload_enabled =
VALUES (result_upload_enabled), message_prompt_type =
VALUES (message_prompt_type), status =
VALUES (status), update_by = 'system', update_time = NOW();

ALTER TABLE algorithm_execution_log
    ADD COLUMN config_id BIGINT NULL COMMENT '本次执行选中的算法配置主键' AFTER execution_id;

UPDATE algorithm_execution_log execution_log
    JOIN algorithm_execution_config execution_config
ON execution_config.business_type = execution_log.business_type
    AND execution_config.input_type = execution_log.input_type
    AND execution_config.algorithm_code = execution_log.algorithm_code
    SET execution_log.config_id = execution_config.config_id
WHERE execution_log.config_id IS NULL;
