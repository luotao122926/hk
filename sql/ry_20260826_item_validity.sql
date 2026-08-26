-- 物料主数据新增优先级及有效期字段。
ALTER TABLE `item`
    ADD COLUMN `priority` INT NOT NULL DEFAULT 0 COMMENT '物料优先级，数值越小优先级越高' AFTER `custom_spec_enabled`,
    ADD COLUMN `valid_start_time` DATETIME NULL COMMENT '有效期开始时间' AFTER `priority`,
    ADD COLUMN `valid_end_time` DATETIME NULL COMMENT '有效期结束时间' AFTER `valid_start_time`;

