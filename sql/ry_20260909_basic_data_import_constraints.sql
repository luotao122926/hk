/* 
  **
  * 基础数据导入唯一性约束及产线组织编码字段调整。
  **
*/

/* 产线增加组织编码，并按产线编码与组织编码联合唯一。 */
ALTER TABLE production_line
    ADD COLUMN IF NOT EXISTS org_code VARCHAR (64) NOT NULL DEFAULT '' COMMENT '组织编码' AFTER org_id;

UPDATE production_line p
    LEFT JOIN organization o
ON o.id = p.org_id
    SET p.org_code = COALESCE (o.org_code, '')
WHERE p.org_code = '';

ALTER TABLE production_line
DROP INDEX uk_production_line_code;

ALTER TABLE production_line
    ADD UNIQUE KEY uk_production_line_code_org (line_code, org_code);

/* 仓库按仓库编码与组织编码联合唯一，避免不同组织之间编码冲突。 */
ALTER TABLE warehouse
DROP INDEX uk_warehouse_code;

ALTER TABLE warehouse
    ADD UNIQUE KEY uk_warehouse_code_org (warehouse_code, org_code);
