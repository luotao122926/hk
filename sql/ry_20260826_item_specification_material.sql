-- 物料规格表新增物料类型和物料来源字段。
ALTER TABLE `item_specification`
    ADD COLUMN `material_type` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '物料类型' AFTER `item_name`,
    ADD COLUMN `material_source` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '物料来源' AFTER `material_type`;
