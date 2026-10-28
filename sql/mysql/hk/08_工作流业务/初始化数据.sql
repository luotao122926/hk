SET NAMES utf8mb4;
USE
`hk`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_application` a JOIN `wf_process_version` b
ON a.`process_version_id`=b.`id` SET a.`definition_id`=b.`definition_id`, a.`definition_code`=b.`definition_code`, a.`definition_name`=b.`definition_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_application_data` a JOIN `wf_application_data` b
ON a.`parent_id`=b.`id` SET a.`parent_field_key`=b.`field_key`, a.`parent_field_label`=b.`field_label`;
UPDATE `wf_application_data` a JOIN `wf_application` b
ON a.`application_id`=b.`id` SET a.`application_business_id`=b.`business_id`, a.`application_title`=b.`title`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_event_outbox` a JOIN `wf_application` b
ON a.`application_id`=b.`id` SET a.`application_business_id`=b.`business_id`, a.`application_title`=b.`title`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_operation_log` a JOIN `wf_application` b
ON a.`application_id`=b.`id` SET a.`application_business_id`=b.`business_id`, a.`application_title`=b.`title`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_process_version` a JOIN `wf_business_definition` b
ON a.`definition_id`=b.`id` SET a.`definition_code`=b.`definition_code`, a.`definition_name`=b.`definition_name`;

-- 2026-10-27：补齐业务关联标识、编码、名称快照。
UPDATE `wf_application` a JOIN `sys_dept` b
ON CONVERT (a.`applicant_dept_id` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`dept_id` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`applicant_dept_name`=b.`dept_name`;
UPDATE `wf_application` a JOIN `sys_user` b
ON CONVERT (a.`applicant_id` USING utf8mb4) COLLATE utf8mb4_unicode_ci= CONVERT (b.`user_id` USING utf8mb4) COLLATE utf8mb4_unicode_ci SET a.`applicant_code`=b.`user_name`;
