-- 08_工作流业务最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.wf_application：工作流申请
CREATE TABLE IF NOT EXISTS `wf_application`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `business_type`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `business_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `title` varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `status` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `applicant_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `applicant_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `applicant_dept_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `submitted_at` datetime NOT NULL,
    `finished_at` datetime DEFAULT NULL,
    `return_count` int NOT NULL DEFAULT '0',
    `return_target_node` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `form_version_id` bigint NOT NULL,
    `process_version_id` bigint NOT NULL,
    `process_definition_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `process_instance_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `starter_selections_json` json DEFAULT NULL,
    `request_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `extension_service` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `trace_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `version` int NOT NULL DEFAULT '0',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `definition_id` bigint DEFAULT NULL COMMENT '业务定义标识快照',
    `definition_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务定义编码快照',
    `definition_name` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务定义名称快照',
    `applicant_code` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '申请人账号快照',
    `applicant_dept_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '申请人部门名称快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_application_request_id`
(
    `request_id`
),
    KEY `idx_wf_application_applicant_status`
(
    `applicant_id`,
    `status`,
    `submitted_at`
),
    KEY `idx_wf_application_process_instance`
(
    `process_instance_id`
),
    KEY `idx_wf_application_business`
(
    `business_type`,
    `business_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流申请';

-- hk.wf_application_data：工作流申请字段数据快照
CREATE TABLE IF NOT EXISTS `wf_application_data`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `application_id`
    bigint
    NOT
    NULL,
    `parent_id`
    bigint
    NOT
    NULL
    DEFAULT
    '0',
    `node_type`
    varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `field_key` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `field_path` varchar
(
    700
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `field_label` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `data_type` varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `storage_value_json` json DEFAULT NULL,
    `display_value_json` json DEFAULT NULL,
    `order_num` int NOT NULL DEFAULT '0',
    `field_config_json` json NOT NULL,
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `application_business_id` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请业务编码快照',
    `application_title` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请标题快照',
    `parent_field_key` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '上级字段编码快照',
    `parent_field_label` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '上级字段名称快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_application_data_path`
(
    `application_id`,
    `field_path`
),
    KEY `idx_wf_application_data_parent`
(
    `application_id`,
    `parent_id`,
    `order_num`
),
    CONSTRAINT `fk_wf_application_data_application` FOREIGN KEY
(
    `application_id`
) REFERENCES `wf_application`
(
    `id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流申请字段数据快照';

-- hk.wf_business_definition：工作流业务定义
CREATE TABLE IF NOT EXISTS `wf_business_definition`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `business_type`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `definition_code` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `definition_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `icon` varchar
(
    512
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '发起流程图标：内置编码、字符或图片地址',
    `extension_service` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `title_field` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0',
    `version` int NOT NULL DEFAULT '0',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_business_definition_code`
(
    `definition_code`
),
    UNIQUE KEY `uk_wf_business_definition_business_type`
(
    `business_type`
),
    KEY `idx_wf_business_definition_extension_status`
(
    `extension_service`,
    `status`
),
    KEY `idx_wf_business_definition_type_status`
(
    `business_type`,
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流业务定义';

-- hk.wf_event_outbox：工作流事件发件箱
CREATE TABLE IF NOT EXISTS `wf_event_outbox`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `application_id`
    bigint
    NOT
    NULL,
    `event_id`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `event_type` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `seq` bigint NOT NULL,
    `event_version` int NOT NULL DEFAULT '1',
    `target_service` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `payload_json` json NOT NULL,
    `status` varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `retry_count` int NOT NULL DEFAULT '0',
    `last_error` varchar
(
    2000
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `delivered_at` datetime DEFAULT NULL,
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime NOT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `application_business_id` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请业务编码快照',
    `application_title` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请标题快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_event_outbox_event_id`
(
    `event_id`
),
    UNIQUE KEY `uk_wf_event_outbox_application_seq`
(
    `application_id`,
    `seq`
),
    KEY `idx_wf_event_outbox_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流事件发件箱';

-- hk.wf_form_version：工作流表单版本
CREATE TABLE IF NOT EXISTS `wf_form_version`
(
    `id`
    bigint
    NOT
    NULL,
    `definition_id`
    bigint
    NOT
    NULL,
    `version_no`
    int
    NOT
    NULL,
    `version_status`
    varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `form_schema_json` json NOT NULL,
    `layout_json` json NOT NULL,
    `version` int NOT NULL DEFAULT '0',
    `published_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `published_at` datetime DEFAULT NULL,
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_form_version_definition_version`
(
    `definition_id`,
    `version_no`
),
    KEY `idx_wf_form_version_status`
(
    `definition_id`,
    `version_status`
),
    CONSTRAINT `fk_wf_form_version_definition` FOREIGN KEY
(
    `definition_id`
) REFERENCES `wf_business_definition`
(
    `id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流表单版本';

-- hk.wf_operation_log：工作流操作日志
CREATE TABLE IF NOT EXISTS `wf_operation_log`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `application_id`
    bigint
    NOT
    NULL,
    `action_id`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `task_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `node_code` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `action` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `result_json` json DEFAULT NULL,
    `comment` varchar
(
    1000
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `file_ids_json` json DEFAULT NULL,
    `field_changes_json` json DEFAULT NULL,
    `operator_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `operator_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `occurred_at` datetime NOT NULL,
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `application_business_id` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请业务编码快照',
    `application_title` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '申请标题快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_operation_application_action`
(
    `application_id`,
    `action_id`
),
    KEY `idx_wf_operation_application_time`
(
    `application_id`,
    `occurred_at`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流操作日志';

-- hk.wf_process_version：工作流流程版本
CREATE TABLE IF NOT EXISTS `wf_process_version`
(
    `id`
    bigint
    NOT NULL AUTO_INCREMENT,
    `definition_id`
    bigint
    NOT
    NULL,
    `form_version_id`
    bigint
    NOT
    NULL,
    `version_no`
    int
    NOT
    NULL,
    `version_status`
    varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL,
    `model_json` json NOT NULL,
    `bpmn_xml` longtext COLLATE utf8mb4_unicode_ci,
    `deployment_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `process_definition_id` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `version` int NOT NULL DEFAULT '0',
    `published_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `published_at` datetime DEFAULT NULL,
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `definition_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务定义编码快照',
    `definition_name` varchar
(
    128
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务定义名称快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_wf_process_version_definition_version`
(
    `definition_id`,
    `version_no`
),
    KEY `idx_wf_process_version_status`
(
    `definition_id`,
    `version_status`
),
    KEY `idx_wf_process_version_form`
(
    `form_version_id`
),
    CONSTRAINT `fk_wf_process_version_definition` FOREIGN KEY
(
    `definition_id`
) REFERENCES `wf_business_definition`
(
    `id`
),
    CONSTRAINT `fk_wf_process_version_form` FOREIGN KEY
(
    `form_version_id`
) REFERENCES `wf_form_version`
(
    `id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工作流流程版本';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
