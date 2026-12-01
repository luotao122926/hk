-- hk-basic / 01_基础主数据：最终表结构。
-- 后续结构变更直接维护本文件；CREATE IF NOT EXISTS 不会升级已有表。
SET NAMES utf8mb4;
USE
`hk-basic`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk-basic.bom：标准BOM数据表
CREATE TABLE IF NOT EXISTS `bom`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'BOM标识',
    `material_code`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料编码',
    `material_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
    `parent_material_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '父件编码',
    `parent_material_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '父件名称',
    `quantity` decimal
(
    18,
    6
) NOT NULL COMMENT '数量',
    `version` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '版本号',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    `material_id` bigint DEFAULT NULL COMMENT '物料标识快照',
    `parent_material_id` bigint DEFAULT NULL COMMENT '父件物料标识快照',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_bom_parent_material_version`
(
    `parent_material_code`,
    `material_code`,
    `version`
)
                                                     USING BTREE,
    KEY `idx_bom_material_name`
(
    `material_name`
)
                                                     USING BTREE,
    KEY `idx_bom_parent_material_name`
(
    `parent_material_name`
)
                                                     USING BTREE,
    KEY `idx_bom_status`
(
    `status`
)
                                                     USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='标准BOM数据表';

-- hk-basic.customer：客户信息表
-- customer 已归入 02_需求管理/DDL.sql。

-- hk-basic.item：物料主数据表
CREATE TABLE IF NOT EXISTS `item`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料代码',
    `item_name` varchar
(
    50
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
  `drawing_no` varchar(100) DEFAULT NULL COMMENT '图号',
  `product_type` varchar(20) DEFAULT NULL COMMENT '产品类型',
  `process_type` varchar(20) DEFAULT NULL COMMENT '工艺类型',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格',
  `model` varchar(100) DEFAULT NULL COMMENT '型号',
  `unit_weight` decimal(20,6) DEFAULT NULL COMMENT '单件重量',
  `material` varchar(100) DEFAULT NULL COMMENT '材料',
  `group_count` int DEFAULT NULL COMMENT '组数',
  `yield_rate` decimal(7,6) DEFAULT NULL COMMENT '合格率',
  `order_merge_flag` varchar(3) DEFAULT NULL COMMENT '订单可串',

    `item_family_id` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组标识',
    `item_category` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料类别（成品/半成品/原材料）',
    `uom` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '计量单位字典编码',
    `make_or_buy` varchar
(
    2
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '自制' COMMENT '获取方式（采购/自制）',
    `mfg_lead_time_days` decimal
(
    9,
    0
) NOT NULL DEFAULT '0' COMMENT '制造周期（整数天）',
    `pur_lead_time_days` decimal
(
    9,
    0
) NOT NULL DEFAULT '0' COMMENT '采购周期（整数天）',
    `maintain_valid_from` date DEFAULT NULL COMMENT '维护有效期起',
    `maintain_valid_to` date DEFAULT NULL COMMENT '维护有效期止',
    `substitute_flag` varchar
(
    2
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '否' COMMENT '替代标识（是/否）',
    `shelf_life` varchar
(
    2
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '保质期（最多两字符）',
    `phantom_flag` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '虚拟件',
    `packaging_flag` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '包装类型标识',
    `critical_item_flag` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '关键物料',
    `expiry_cost_rate` decimal
(
    5,
    4
) DEFAULT NULL COMMENT '过期成本率（元/件·天）',
    `unit_cost` decimal
(
    20,
    4
) DEFAULT NULL COMMENT '单位生产成本（元/件）',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    `item_family_code` varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '物料组编码快照',
    `item_family_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '物料组名称快照',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_item_code`
(
    `item_code`
)
                                                     USING BTREE,
    KEY `idx_item_family_id`
(
    `item_family_id`
)
                                                     USING BTREE,
    KEY `idx_item_category`
(
    `item_category`
)
                                                     USING BTREE,
    KEY `idx_item_status`
(
    `status`
)
                                                     USING BTREE,
    CONSTRAINT `chk_item_category` CHECK
(
    (
    `item_category`
    in
(
    _utf8mb4
    '成品',
    _utf8mb4
    '半成品',
    _utf8mb4
    '原材料'
))),
    CONSTRAINT `chk_item_code` CHECK
(
    (
    char_length (
    trim
(
    `item_code`
)) > 0)),
    CONSTRAINT `chk_item_critical` CHECK
(
    (
    `critical_item_flag`
    in
(
    0,
    1
))),
    CONSTRAINT `chk_item_expiry_cost` CHECK
(
    (
(
    `expiry_cost_rate`
    is
    null
) or
(
    `expiry_cost_rate`
    >=
    0
))),
    CONSTRAINT `chk_item_family` CHECK
(
    (
    char_length (
    trim
(
    `item_family_id`
)) > 0)),
    CONSTRAINT `chk_item_make_buy` CHECK
(
    (
    `make_or_buy`
    in
(
    _utf8mb4
    '采购',
    _utf8mb4
    '自制'
))),
    CONSTRAINT `chk_item_mfg_days` CHECK
(
(
    `mfg_lead_time_days`
    >=
    0
)),
    CONSTRAINT `chk_item_name` CHECK
(
    (
    char_length (
    trim
(
    `item_name`
)) > 0)),
    CONSTRAINT `chk_item_packaging` CHECK
(
    (
    `packaging_flag`
    in
(
    0,
    1
))),
    CONSTRAINT `chk_item_period` CHECK
(
    (
(
    `maintain_valid_to`
    is
    null
) or
(
    `maintain_valid_from`
    is
    null
) or
(
    `maintain_valid_to`
    >=
    `maintain_valid_from`
))),
    CONSTRAINT `chk_item_phantom` CHECK
(
    (
    `phantom_flag`
    in
(
    0,
    1
))),
    CONSTRAINT `chk_item_pur_days` CHECK
(
(
    `pur_lead_time_days`
    >=
    0
)),
    CONSTRAINT `chk_item_substitute` CHECK
(
    (
    `substitute_flag`
    in
(
    _utf8mb4
    '是',
    _utf8mb4
    '否'
))),
    CONSTRAINT `chk_item_unit_cost` CHECK
(
    (
(
    `unit_cost`
    is
    null
) or
(
    `unit_cost`
    >=
    0
))),
    CONSTRAINT `chk_item_uom` CHECK
(
    (
    char_length (
    trim
(
    `uom`
)) > 0))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='物料主数据表';

-- hk-basic.item_specification：物料规格表
CREATE TABLE IF NOT EXISTS `item_specification`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料规格标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料代码',
    `item_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
    `material_type` varchar
(
    32
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '物料类型',
    `material_source` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '物料来源',
    `specification` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规格名称',
    `specification_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '规格数据',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_item_specification`
(
    `item_id`,
    `specification`
)
                                                     USING BTREE,
    KEY `idx_item_specification_item_id`
(
    `item_id`
)
                                                     USING BTREE,
    KEY `idx_item_specification_status`
(
    `status`
)
                                                     USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='物料规格表';

-- hk-basic.item_substitute：替代料数据
CREATE TABLE IF NOT EXISTS `item_substitute`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '替代关系标识',
    `primary_item_code`
    varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主物料代码',
    `substitute_item_code` varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '替代物料代码',
    `effective_from` date DEFAULT NULL COMMENT '生效日期',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    `alt_priority` decimal
(
    2,
    0
) NOT NULL DEFAULT '1' COMMENT '优先序，数值越小越优先',
    `draw_qty` decimal
(
    9,
    4
) NOT NULL DEFAULT '1.0000' COMMENT '用量比例，大于0',
    `dmd_usage_rule` varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '需求用法编码',
    `effective_to` date DEFAULT NULL COMMENT '失效日期',
    `sub_extra_cost` decimal
(
    20,
    4
) DEFAULT NULL COMMENT '替代附加成本（元/件）',
    `primary_item_id` bigint DEFAULT NULL COMMENT '主物料标识快照',
    `primary_item_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '主物料名称快照',
    `substitute_item_id` bigint DEFAULT NULL COMMENT '替代物料标识快照',
    `substitute_item_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '替代物料名称快照',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_item_substitute_relation`
(
    `primary_item_code`,
    `substitute_item_code`
),
    KEY `idx_item_substitute_status`
(
    `status`
)
                                                     USING BTREE,
    KEY `idx_item_substitute_target`
(
    `substitute_item_code`
),
    KEY `idx_item_substitute_effective`
(
    `effective_from`,
    `effective_to`
),
    CONSTRAINT `chk_substitute_dates` CHECK
(
    (
(
    `effective_to`
    is
    null
) or
(
    `effective_from`
    is
    null
) or
(
    `effective_to`
    >=
    `effective_from`
))),
    CONSTRAINT `chk_substitute_different` CHECK
(
(
    `primary_item_code`
    <>
    `substitute_item_code`
)),
    CONSTRAINT `chk_substitute_draw_qty` CHECK
(
(
    `draw_qty` >
    0
)),
    CONSTRAINT `chk_substitute_priority` CHECK
(
(
    `alt_priority`
    between
    0
    and
    99
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='物料替代料关系表';

-- hk-basic.production_org：生产组织
CREATE TABLE IF NOT EXISTS `production_org`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '组织标识',
    `org_code`
    varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织代码',
    `org_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织名称',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    `parent_org_code` varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '上级组织编码',
    `org_level` decimal
(
    2,
    0
) NOT NULL DEFAULT '1' COMMENT '组织层级',
    `parent_org_id` bigint DEFAULT NULL COMMENT '上级组织标识快照',
    `parent_org_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '上级组织名称快照',
    `org_type` varchar(32) DEFAULT NULL COMMENT '组织类型：GROUP集团、SUBSIDIARY子公司、PRODUCTION_DEPARTMENT生产部门',
    KEY `idx_production_org_type` (`org_type`),
    CONSTRAINT `chk_production_org_type` CHECK (`org_type` IN ('GROUP','SUBSIDIARY','PRODUCTION_DEPARTMENT')),
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_organization_org_code`
(
    `org_code`
)
                                                     USING BTREE,
    KEY `idx_organization_status`
(
    `status`
)
                                                     USING BTREE,
    KEY `idx_production_org_parent_code`
(
    `parent_org_code`
),
    CONSTRAINT `chk_production_org_level` CHECK
(
(
    `org_level`
    between
    1
    and
    99
)),
    CONSTRAINT `chk_production_org_parent` CHECK
(
    (
(
    `parent_org_code`
    is
    null
) or
(
    `parent_org_code`
    <>
    `org_code`
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='生产组织';

-- hk-basic.item_family：物料组（大类）
CREATE TABLE IF NOT EXISTS `item_family`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料组标识',
    `item_family_code`
    varchar
(
    20
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组编码',
    `item_family_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组名称',
    `agg_level` decimal
(
    2,
    0
) NOT NULL DEFAULT '1' COMMENT '聚合层级，1至99',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_item_family_code`
(
    `item_family_code`
)
                                                     USING BTREE,
    KEY `idx_item_family_status`
(
    `status`
)
                                                     USING BTREE,
    CONSTRAINT `chk_item_family_code` CHECK
(
    (
    char_length (
    trim
(
    `item_family_code`
)) > 0)),
    CONSTRAINT `chk_item_family_level` CHECK
(
(
    `agg_level`
    between
    1
    and
    99
)),
    CONSTRAINT `chk_item_family_name` CHECK
(
    (
    char_length (
    trim
(
    `item_family_name`
)) > 0))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='物料组（大类）';

-- hk-basic.item_group_specification：物料组规格表
CREATE TABLE IF NOT EXISTS `item_group_specification`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料组规格标识',
    `item_group_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料组标识',
    `item_group_code`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组代码',
    `item_group_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组名称',
    `specification` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规格名称',
    `specification_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '规格数据',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_item_group_specification`
(
    `item_group_id`,
    `specification`
)
                                                     USING BTREE,
    KEY `idx_item_group_specification_group_id`
(
    `item_group_id`
)
                                                     USING BTREE,
    KEY `idx_item_group_specification_status`
(
    `status`
)
                                                     USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='物料组规格表';

-- hk-basic.warehouse：仓库信息表
CREATE TABLE IF NOT EXISTS `warehouse`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '仓库标识',
    `warehouse_code`
    varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库代码',
    `warehouse_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库名称',
    `org_id` bigint NOT NULL COMMENT '组织标识',
    `org_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织代码',
    `org_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织名称',
    `warehouse_address` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库地址',
    `status` char
(
    1
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_warehouse_code_org`
(
    `warehouse_code`,
    `org_code`
),
    KEY `idx_warehouse_org_id`
(
    `org_id`
)
                                                     USING BTREE,
    KEY `idx_warehouse_status`
(
    `status`
)
                                                     USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='仓库信息表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;

-- 2026-10-28 新增物料仓库关系。
CREATE TABLE IF NOT EXISTS `item_warehouse`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '关系记录标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    50
) DEFAULT NULL COMMENT '物料名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库编码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '生产组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '生产组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '生产组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_item_warehouse`
(
    `item_id`,
    `warehouse_id`
),
    KEY `idx_item_warehouse_code`
(
    `item_code`
),
    KEY `idx_item_warehouse_warehouse`
(
    `warehouse_id`
),
    KEY `idx_item_warehouse_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='物料仓库关系';

-- 2026-10-28：计划地点。
USE
`hk-basic`;
CREATE TABLE IF NOT EXISTS `plan_location`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划地点标识',
    `plan_location_code`
    varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `location_name` varchar
(
    50
) NOT NULL COMMENT '地点名称',
    `location_type` varchar
(
    20
) DEFAULT NULL COMMENT '地点类型，工厂、仓或DC',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码，空值表示多组织挂点',
    `org_name` varchar
(
    50
) DEFAULT NULL COMMENT '所属组织名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '数据状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_plan_location_code`
(
    `plan_location_code`
),
    KEY `idx_plan_location_org`
(
    `org_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划地点';

CREATE TABLE IF NOT EXISTS `plan_unit`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `growth_rule` varchar
(
    20
) NOT NULL COMMENT '建行规则',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_plan_unit_item_location`
(
    `item_code`,
    `plan_location_code`
),
    KEY `idx_plan_unit_item`
(
    `item_id`
),
    KEY `idx_plan_unit_location`
(
    `plan_location_id`
),
    CONSTRAINT `chk_plan_unit_growth` CHECK
(
    `growth_rule`
    IN
(
    'DEMAND',
    'SUPPLY',
    'INVENTORY'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划单元';

CREATE TABLE IF NOT EXISTS `plan_parameter`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计划参数标识',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `lot_size_rule`
    varchar
(
    10
) NOT NULL COMMENT '批量规则',
    `lot_size_base` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '批量基数',
    `lot_size_max` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大批量',
    `safety_stock_level` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '安全库存水位',
    `safety_coverage_days` int DEFAULT NULL COMMENT '安全覆盖天数',
    `frozen_days` int DEFAULT NULL COMMENT '冻结天数',
    `slushy_days` int DEFAULT NULL COMMENT '协商期天数',
    `plan_bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '计划时间粒度',
    `inventory_target` decimal
(
    14,
    4
) DEFAULT NULL COMMENT '目标库存',
    `holding_cost_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '持有成本费率',
    `max_inventory` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '最大库存',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_plan_parameter_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_plan_parameter_lot_rule` CHECK
(
    `lot_size_rule`
    IN
(
    'LFL',
    'FOQ',
    'POQ'
)),
    CONSTRAINT `chk_plan_parameter_bucket` CHECK
(
    `plan_bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_plan_parameter_foq` CHECK
(
    `lot_size_rule`
    <>
    'FOQ'
    OR
    `lot_size_base`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_pp_lot_size_base` CHECK
(
    `lot_size_base` >
    0
),
    CONSTRAINT `chk_pp_lot_size_max` CHECK
(
    `lot_size_max` >
    0
),
    CONSTRAINT `chk_pp_safety_stock_level` CHECK
(
    `safety_stock_level`
    >=
    0
),
    CONSTRAINT `chk_pp_safety_coverage_days` CHECK
(
    `safety_coverage_days`
    >=
    0
    AND
    `safety_coverage_days`
    <=
    99999
),
    CONSTRAINT `chk_pp_frozen_days` CHECK
(
    `frozen_days`
    >=
    0
    AND
    `frozen_days`
    <=
    999
),
    CONSTRAINT `chk_pp_slushy_days` CHECK
(
    `slushy_days`
    >=
    0
    AND
    `slushy_days`
    <=
    999
),
    CONSTRAINT `chk_pp_inventory_target` CHECK
(
    `inventory_target`
    >=
    0
),
    CONSTRAINT `chk_pp_holding_cost_rate` CHECK
(
    `holding_cost_rate`
    >=
    0
),
    CONSTRAINT `chk_pp_max_inventory` CHECK
(
    `max_inventory`
    >=
    0
),
    CONSTRAINT `chk_plan_parameter_lot_range` CHECK
(
    `lot_size_max`
    >=
    `lot_size_base`
),
    CONSTRAINT `chk_plan_parameter_safety` CHECK
(
    COALESCE
(
    `safety_stock_level`,
    0
) = 0 OR COALESCE
(
    `safety_coverage_days`,
    0
) = 0)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='计划参数';

CREATE TABLE IF NOT EXISTS `inventory_balance`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `warehouse_id` bigint NOT NULL COMMENT '仓库标识',
    `warehouse_code` varchar
(
    20
) NOT NULL COMMENT '仓库代码',
    `warehouse_name` varchar
(
    100
) DEFAULT NULL COMMENT '仓库名称',
    `org_id` bigint DEFAULT NULL COMMENT '所属组织标识',
    `org_code` varchar
(
    20
) DEFAULT NULL COMMENT '所属组织编码',
    `org_name` varchar
(
    100
) DEFAULT NULL COMMENT '所属组织名称',
    `lot_no` varchar
(
    20
) NOT NULL DEFAULT '' COMMENT '批次号',
    `shelf_life_until` date DEFAULT NULL COMMENT '保质期至',
    `on_hand_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '库存数量',
    `allocated_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '已分配量',
    `inventory_type` varchar
(
    20
) NOT NULL COMMENT '库存类型',
    `inventory_upper_limit` decimal
(
    24,
    4
) DEFAULT NULL COMMENT '库存上限',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_inventory_balance_unit`
(
    `plan_unit_id`
),
    UNIQUE KEY `uk_inventory_balance_unit_warehouse_lot`
(
    `plan_unit_id`,
    `warehouse_id`,
    `lot_no`
),
    CONSTRAINT `chk_inventory_allocated` CHECK
(
    `allocated_qty`
    <=
    `on_hand_qty`
),
    CONSTRAINT `chk_inventory_lot_shelf` CHECK
(
    `lot_no` =
    ''
    OR
    `shelf_life_until`
    IS
    NOT
    NULL
),
    CONSTRAINT `chk_inventory_balance_on_hand_qty` CHECK
(
    `on_hand_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_allocated_qty` CHECK
(
    `allocated_qty`
    >=
    0
),
    CONSTRAINT `chk_inventory_balance_inventory_upper_limit` CHECK
(
    `inventory_upper_limit`
    >=
    0
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='库存余额';

CREATE TABLE IF NOT EXISTS `in_transit_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `doc_type` varchar
(
    20
) NOT NULL COMMENT '单据类型',
    `doc_no` varchar
(
    30
) NOT NULL COMMENT '单据号',
    `receipt_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '供应数量',
    `expected_date` date NOT NULL COMMENT '预计到期日',
    `receipt_status` varchar
(
    10
) NOT NULL COMMENT '供应状态',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_in_transit_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_in_transit_inventory_receipt_qty` CHECK
(
    `receipt_qty` >
    0
),
    CONSTRAINT `chk_in_transit_inventory_doc_type` CHECK
(
    `doc_type`
    IN
(
    'PURCHASE',
    'PRODUCTION',
    'TRANSFER'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在途库存';

CREATE TABLE IF NOT EXISTS `wip_inventory`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `plan_unit_id`
    bigint
    NOT
    NULL
    COMMENT
    '计划单元标识',
    `item_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '物料标识',
    `item_code`
    varchar
(
    20
) DEFAULT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) DEFAULT NULL COMMENT '计划地点代码',
    `plan_location_name` varchar
(
    100
) DEFAULT NULL COMMENT '计划地点名称',
    `wip_qty` decimal
(
    24,
    4
) NOT NULL COMMENT '在制数量',
    `expected_completion_date` date NOT NULL COMMENT '预计完工日期',
    `wip_status` varchar
(
    20
) NOT NULL COMMENT '在制状态',
    `source_prod_order_no` varchar
(
    30
) DEFAULT NULL COMMENT '来源生产订单号',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_wip_inventory_unit`
(
    `plan_unit_id`
),
    CONSTRAINT `chk_wip_inventory_wip_qty` CHECK
(
    `wip_qty` >
    0
),
    CONSTRAINT `chk_wip_inventory_wip_status` CHECK
(
    `wip_status`
    IN
(
    'RELEASED',
    'PROCESSING',
    'COMPLETED'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='在制库存';

-- 资源池及资源
CREATE TABLE IF NOT EXISTS `resource_pool`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `pool_type` varchar
(
    20
) NOT NULL COMMENT '资源池类型',
    `plan_location_id` bigint NOT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar
(
    20
) NOT NULL COMMENT '计划地点编码',
    `plan_location_name` varchar
(
    50
) NOT NULL COMMENT '计划地点名称',
    `critical_resource_flag` varchar
(
    2
) NOT NULL DEFAULT '否' COMMENT '是否关键资源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_pool_code`
(
    `pool_code`
),
    KEY `idx_resource_pool_reference`
(
    `plan_location_code`
),
    CONSTRAINT `chk_resource_pool_critical` CHECK
(
    (
    `critical_resource_flag`
    in
(
    _utf8mb4
    '是',
    _utf8mb4
    '否'
))),
    CONSTRAINT `chk_resource_pool_type` CHECK
(
    (
    `pool_type`
    in
(
    _utf8mb4
    'EQUIPMENT_GROUP',
    _utf8mb4
    'PRODUCTION_LINE',
    _utf8mb4
    'OUTSOURCE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源池';

CREATE TABLE IF NOT EXISTS `resource`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '技术主键',
    `resource_code`
    varchar
(
    20
) NOT NULL COMMENT '资源编码',
    `resource_name` varchar
(
    50
) NOT NULL COMMENT '资源名称',
    `resource_type` varchar
(
    20
) NOT NULL COMMENT '资源类型',
    `pool_id` bigint NOT NULL COMMENT '资源池标识',
    `pool_code` varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    50
) NOT NULL COMMENT '资源池名称',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_resource_code`
(
    `resource_code`
),
    KEY `idx_resource_reference`
(
    `pool_code`
),
    CONSTRAINT `chk_resource_type` CHECK
(
    (
    `resource_type`
    in
(
    _utf8mb4
    'PERSON',
    _utf8mb4
    'EQUIPMENT',
    _utf8mb4
    'TOOL',
    _utf8mb4
    'PRODUCTION_LINE'
)))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='资源';

-- 2026-10-29：消耗矩阵与池产能桶。
CREATE TABLE IF NOT EXISTS `pool_item_matrix`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar
(
    20
) NOT NULL COMMENT '物料编码',
    `item_name` varchar
(
    100
) DEFAULT NULL COMMENT '物料名称',
    `std_hours_per_unit` decimal
(
    13,
    4
) NOT NULL COMMENT '单件标准工时',
    `setup_time` decimal
(
    13,
    4
) DEFAULT NULL COMMENT '准备时间',
    `yield_rate` decimal
(
    9,
    4
) DEFAULT NULL COMMENT '良率',
    `changeover_cost` decimal
(
    16,
    4
) DEFAULT NULL COMMENT '换型成本',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_pool_item_matrix`
(
    `pool_id`,
    `item_id`
),
    KEY `idx_pool_item_matrix_item`
(
    `item_id`
),
    CONSTRAINT `chk_pim_std_hours` CHECK
(
    `std_hours_per_unit` >
    0
),
    CONSTRAINT `chk_pim_setup` CHECK
(
    `setup_time`
    >=
    0
),
    CONSTRAINT `chk_pim_yield` CHECK
(
    `yield_rate`
    >=
    0
    AND
    `yield_rate`
    <=
    1
),
    CONSTRAINT `chk_pim_cost` CHECK
(
    `changeover_cost`
    >=
    0
),
    CONSTRAINT `chk_pool_item_matrix_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='消耗矩阵';

CREATE TABLE IF NOT EXISTS `pool_capacity_bucket`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '记录标识',
    `pool_id`
    bigint
    NOT
    NULL
    COMMENT
    '资源池标识',
    `pool_code`
    varchar
(
    20
) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar
(
    100
) DEFAULT NULL COMMENT '资源池名称',
    `bucket_start_date` date NOT NULL COMMENT '时桶起始日期',
    `bucket_granularity` varchar
(
    10
) NOT NULL COMMENT '时桶粒度',
    `available_hours` decimal
(
    16,
    4
) NOT NULL COMMENT '可用量（小时）',
    `source_type` varchar
(
    20
) DEFAULT NULL COMMENT '来源',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '启停状态，0启用、1停用',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_pool_capacity_bucket`
(
    `pool_id`,
    `bucket_start_date`,
    `bucket_granularity`
),
    CONSTRAINT `chk_pcb_granularity` CHECK
(
    `bucket_granularity`
    IN
(
    'DAY',
    'WEEK'
)),
    CONSTRAINT `chk_pcb_hours` CHECK
(
    `available_hours`
    >=
    0
),
    CONSTRAINT `chk_pool_capacity_bucket_status` CHECK
(
    `status`
    IN
(
    '0',
    '1'
))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='池产能桶';

-- 班次规则、假日规则、异常日历；仅默认数值 id 唯一，不设置业务组合唯一键。

CREATE TABLE IF NOT EXISTS `shift_rule` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `shift_code` varchar(20) NOT NULL COMMENT '班次编码',
    `shift_name` varchar(100) NOT NULL COMMENT '班次名称',
    `start_date` date DEFAULT NULL COMMENT '起始日期',
    `end_date` date DEFAULT NULL COMMENT '截止日期',
    `shift_hours_per_day` decimal(9,4) NOT NULL COMMENT '每天班次时长（小时）',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态（0启用 1停用）',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shift_rule_code` (`shift_code`),
    CONSTRAINT `chk_shift_rule_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_shift_rule_dates` CHECK (`start_date` IS NULL OR `end_date` IS NULL OR `end_date` >= `start_date`),
    CONSTRAINT `chk_shift_rule_hours` CHECK (`shift_hours_per_day` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班次规则';

CREATE TABLE IF NOT EXISTS `holiday_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `rule_code` varchar(20) NOT NULL COMMENT '规则编码',
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `org_id` bigint NOT NULL COMMENT '组织标识',
  `org_code` varchar(20) NOT NULL COMMENT '组织编码',
  `org_name` varchar(100) DEFAULT NULL COMMENT '组织名称快照',
  `recurrence_type` varchar(20) NOT NULL COMMENT '日期模式：ONCE指定日期、WEEKLY每周、MONTHLY每月',
  `specific_date` date DEFAULT NULL COMMENT '指定日期',
  `week_day` int DEFAULT NULL COMMENT '星期几，1周一至7周日',
  `month_day` int DEFAULT NULL COMMENT '每月几号，不存在该日期时跳过',
  `effective_from` date DEFAULT NULL COMMENT '生效开始日期',
  `effective_to` date DEFAULT NULL COMMENT '生效结束日期',
  `time_ranges` varchar(2000) NOT NULL COMMENT '放假时间段',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_holiday_rule_code` (`rule_code`),
  KEY `idx_holiday_rule_org` (`org_id`),
  CONSTRAINT `chk_holiday_rule_recurrence` CHECK (
    (`recurrence_type`='ONCE' AND `specific_date` IS NOT NULL AND `week_day` IS NULL AND `month_day` IS NULL)
    OR (`recurrence_type`='WEEKLY' AND `specific_date` IS NULL AND `week_day` IS NOT NULL AND `week_day` BETWEEN 1 AND 7 AND `month_day` IS NULL AND `effective_from` IS NOT NULL)
    OR (`recurrence_type`='MONTHLY' AND `specific_date` IS NULL AND `week_day` IS NULL AND `month_day` IS NOT NULL AND `month_day` BETWEEN 1 AND 31 AND `effective_from` IS NOT NULL)),
  CONSTRAINT `chk_holiday_rule_dates` CHECK ((`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`)
    AND (`specific_date` IS NULL OR ((`effective_from` IS NULL OR `specific_date` >= `effective_from`) AND (`effective_to` IS NULL OR `specific_date` <= `effective_to`)))),
  CONSTRAINT `chk_holiday_rule_ranges` CHECK (CHAR_LENGTH(TRIM(`time_ranges`)) > 0),
  CONSTRAINT `chk_holiday_rule_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='假日规则';

CREATE TABLE IF NOT EXISTS `exception_calendar` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `rule_code` varchar(20) NOT NULL COMMENT '规则编码',
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `object_type` varchar(20) NOT NULL COMMENT '对象类型：CalendarObjectType，RESOURCE_POOL资源池、RESOURCE资源',
  `object_id` varchar(2000) NOT NULL COMMENT '对象标识',
  `object_code` varchar(2000) NOT NULL COMMENT '对象编码',
  `object_name` text DEFAULT NULL COMMENT '对象名称快照',
  `recurrence_type` varchar(20) NOT NULL COMMENT '日期模式：ONCE指定日期、WEEKLY每周、MONTHLY每月',
  `specific_date` date DEFAULT NULL COMMENT '指定日期',
  `week_day` int DEFAULT NULL COMMENT '星期几，1周一至7周日',
  `month_day` int DEFAULT NULL COMMENT '每月几号，不存在该日期时跳过',
  `effective_from` date DEFAULT NULL COMMENT '生效开始日期',
  `effective_to` date DEFAULT NULL COMMENT '生效结束日期',
  `time_ranges` varchar(2000) NOT NULL COMMENT '异常时间段',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exception_calendar_code` (`rule_code`),
  KEY `idx_exception_calendar_object` (`object_type`,`object_id`(191)),
  CONSTRAINT `chk_exception_calendar_type` CHECK (`object_type` IN ('RESOURCE_POOL','RESOURCE')),
  CONSTRAINT `chk_exception_calendar_recurrence` CHECK (
    (`recurrence_type`='ONCE' AND `specific_date` IS NOT NULL AND `week_day` IS NULL AND `month_day` IS NULL)
    OR (`recurrence_type`='WEEKLY' AND `specific_date` IS NULL AND `week_day` IS NOT NULL AND `week_day` BETWEEN 1 AND 7 AND `month_day` IS NULL AND `effective_from` IS NOT NULL)
    OR (`recurrence_type`='MONTHLY' AND `specific_date` IS NULL AND `week_day` IS NULL AND `month_day` IS NOT NULL AND `month_day` BETWEEN 1 AND 31 AND `effective_from` IS NOT NULL)),
  CONSTRAINT `chk_exception_calendar_dates` CHECK ((`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`)
    AND (`specific_date` IS NULL OR ((`effective_from` IS NULL OR `specific_date` >= `effective_from`) AND (`effective_to` IS NULL OR `specific_date` <= `effective_to`)))),
  CONSTRAINT `chk_exception_calendar_ranges` CHECK (CHAR_LENGTH(TRIM(`time_ranges`)) > 0),
  CONSTRAINT `chk_exception_calendar_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常日历';

-- 2026-10-30 物料供应方法。
CREATE TABLE IF NOT EXISTS `supply_method` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar(20) NOT NULL COMMENT '物料编码',
    `item_name` varchar(100) DEFAULT NULL COMMENT '物料名称',
    `bom_version` varchar(20) DEFAULT NULL COMMENT 'BOM版本',
    `routing_code` varchar(20) DEFAULT NULL COMMENT '工艺路径编码',
    `plan_location_id` bigint DEFAULT NULL COMMENT '计划地点标识',
    `plan_location_code` varchar(20) DEFAULT NULL COMMENT '计划地点编码',
    `plan_location_name` varchar(100) DEFAULT NULL COMMENT '计划地点名称',
    `method_type` varchar(2) NOT NULL COMMENT '方法类型',
    `source_code` varchar(20) DEFAULT NULL COMMENT '来源编码',
    `lot_size_min` decimal(20,4) NOT NULL COMMENT '批量下限',
    `lot_size_inc` decimal(20,4) NOT NULL COMMENT '批量增量',
    `lot_size_max` decimal(20,4) NOT NULL COMMENT '批量上限',
    `fixed_lead_time_days` int DEFAULT NULL COMMENT '固定提前期（天）',
    `yield_rate` decimal(5,4) NOT NULL COMMENT '产出率',
    `effective_from` date DEFAULT NULL COMMENT '生效日期起',
    `effective_to` date DEFAULT NULL COMMENT '生效日期止',
    `method_priority` int DEFAULT NULL COMMENT '优先级',
    `default_flag` varchar(1) NOT NULL DEFAULT 'N' COMMENT '是否默认',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    `default_item_id` bigint GENERATED ALWAYS AS (CASE WHEN `default_flag` = 'Y' THEN `item_id` ELSE NULL END) STORED COMMENT '默认方法唯一性辅助标识',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supply_method_default_item` (`default_item_id`),
    KEY `idx_supply_method_item` (`item_id`),
    KEY `idx_supply_method_location` (`plan_location_id`),
    CONSTRAINT `chk_supply_method_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_supply_method_type` CHECK (`method_type` IN ('MK', 'PU', 'TR')),
    CONSTRAINT `chk_supply_method_default` CHECK (`default_flag` IN ('Y', 'N')),
    CONSTRAINT `chk_supply_method_lots` CHECK (`lot_size_min` >= 0 AND `lot_size_inc` > 0 AND `lot_size_max` >= `lot_size_min`),
    CONSTRAINT `chk_supply_method_lead_time` CHECK (`fixed_lead_time_days` IS NULL OR `fixed_lead_time_days` BETWEEN 0 AND 999999999),
    CONSTRAINT `chk_supply_method_yield` CHECK (`yield_rate` BETWEEN 0 AND 1),
    CONSTRAINT `chk_supply_method_priority` CHECK (`method_priority` IS NULL OR `method_priority` BETWEEN 0 AND 99),
    CONSTRAINT `chk_supply_method_dates` CHECK (`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`),
    CONSTRAINT `chk_supply_method_configuration` CHECK (
        (`method_type` = 'MK' AND `bom_version` IS NOT NULL AND LENGTH(TRIM(`bom_version`)) > 0
          AND `routing_code` IS NOT NULL AND LENGTH(TRIM(`routing_code`)) > 0
          AND (`source_code` IS NULL OR LENGTH(TRIM(`source_code`)) = 0))
        OR (`method_type` IN ('PU', 'TR') AND `source_code` IS NOT NULL AND LENGTH(TRIM(`source_code`)) > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物料供应方法';

-- 2026-10-30 转运路径。
CREATE TABLE IF NOT EXISTS `transfer_path` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
    `from_plan_location_id` bigint NOT NULL COMMENT '来源计划地点标识',
    `from_plan_location` varchar(20) NOT NULL COMMENT '来源计划地点编码',
    `from_plan_location_name` varchar(100) DEFAULT NULL COMMENT '来源计划地点名称',
    `to_plan_location_id` bigint NOT NULL COMMENT '终点计划地点标识',
    `to_plan_location` varchar(20) NOT NULL COMMENT '终点计划地点编码',
    `to_plan_location_name` varchar(100) DEFAULT NULL COMMENT '终点计划地点名称',
    `item_id` bigint NOT NULL COMMENT '物料标识',
    `item_code` varchar(20) NOT NULL COMMENT '物料编码',
    `item_name` varchar(100) DEFAULT NULL COMMENT '物料名称',
    `transit_time_days` decimal(9,4) NOT NULL COMMENT '转运时长（天）',
    `unit_transfer_cost` decimal(12,4) DEFAULT NULL COMMENT '单位转运成本（元/件）',
    `min_transfer_qty` decimal(20,4) DEFAULT NULL COMMENT '最小转运批量',
    `max_transfer_qty` decimal(20,4) DEFAULT NULL COMMENT '最大转运批量',
    `effective_from` date DEFAULT NULL COMMENT '生效日期起',
    `effective_to` date DEFAULT NULL COMMENT '生效日期止',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
    `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_transfer_path_locations_item` (`from_plan_location_id`, `to_plan_location_id`, `item_id`),
    KEY `idx_transfer_path_item` (`item_id`),
    CONSTRAINT `chk_transfer_path_status` CHECK (`status` IN ('0', '1')),
    CONSTRAINT `chk_transfer_path_locations` CHECK (`from_plan_location_id` <> `to_plan_location_id`
        AND `from_plan_location` <> `to_plan_location`),
    CONSTRAINT `chk_transfer_path_time` CHECK (`transit_time_days` > 0),
    CONSTRAINT `chk_transfer_path_cost` CHECK (`unit_transfer_cost` IS NULL OR `unit_transfer_cost` >= 0),
    CONSTRAINT `chk_transfer_path_min_qty` CHECK (`min_transfer_qty` IS NULL OR `min_transfer_qty` >= 0),
    CONSTRAINT `chk_transfer_path_max_qty` CHECK (`max_transfer_qty` IS NULL OR
        (`max_transfer_qty` >= 0 AND (`min_transfer_qty` IS NULL OR `max_transfer_qty` >= `min_transfer_qty`))),
    CONSTRAINT `chk_transfer_path_dates` CHECK (`effective_from` IS NULL OR `effective_to` IS NULL OR `effective_to` >= `effective_from`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转运路径';

-- 2026-10-30：资源池耗材消耗，默认数值主键，关联快照及通用状态。
CREATE TABLE IF NOT EXISTS `pool_consumable` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `pool_id` bigint NOT NULL COMMENT '资源池标识',
  `pool_code` varchar(20) NOT NULL COMMENT '资源池编码',
  `pool_name` varchar(100) DEFAULT NULL COMMENT '资源池名称',
  `output_item_id` bigint DEFAULT NULL COMMENT '产出物料标识',
  `output_item_code` varchar(20) DEFAULT NULL COMMENT '产出物料编码，可空',
  `output_item_name` varchar(100) DEFAULT NULL COMMENT '产出物料名称',
  `consumable_item_id` bigint NOT NULL COMMENT '耗材备件标识',
  `consumable_item_code` varchar(20) NOT NULL COMMENT '耗材备件编码',
  `consumable_item_name` varchar(100) DEFAULT NULL COMMENT '耗材备件名称',
  `consumption_base_type` varchar(20) NOT NULL COMMENT '消耗基数类型：OUTPUT/RUN_HOURS/MAINTENANCE',
  `consumption_rate` decimal(12,4) NOT NULL COMMENT '消耗系数，必须大于0',
  `effective_from` date DEFAULT NULL COMMENT '生效日期起',
  `effective_to` date DEFAULT NULL COMMENT '生效日期止',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态：0启用，1停用',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_pool_consumable_pool` (`pool_id`),
  KEY `idx_pool_consumable_output` (`output_item_id`),
  KEY `idx_pool_consumable_consumable` (`consumable_item_id`),
  CONSTRAINT `chk_pool_consumable_rate` CHECK (`consumption_rate` > 0),
  CONSTRAINT `chk_pool_consumable_dates` CHECK (`effective_to` IS NULL OR `effective_from` IS NULL OR `effective_to` >= `effective_from`),
  CONSTRAINT `chk_pool_consumable_base` CHECK (`consumption_base_type` IN ('OUTPUT', 'RUN_HOURS', 'MAINTENANCE')),
  CONSTRAINT `chk_pool_consumable_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源池耗材消耗';

-- 2026-11-11 班组日历实例：默认主键，只关联班次规则；日期与班次规则唯一。
CREATE TABLE IF NOT EXISTS `shift_group_calendar_instance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `cal_date` date NOT NULL COMMENT '日期',
  `effective_available_hours` decimal(12,6) NOT NULL COMMENT '有效可用小时数',
  `shift_rule_id` bigint NOT NULL COMMENT '班次规则标识',
  `shift_rule_code` varchar(20) DEFAULT NULL COMMENT '班次规则编码',
  `shift_rule_name` varchar(100) DEFAULT NULL COMMENT '班次规则名称',
  `generated_at` varchar(2000) DEFAULT NULL COMMENT '日期内可用时间',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sgci_date_shift` (`cal_date`, `shift_rule_id`),
  KEY `idx_sgci_shift` (`shift_rule_id`),
  KEY `idx_sgci_date` (`cal_date`),
  CONSTRAINT `fk_sgci_shift` FOREIGN KEY (`shift_rule_id`) REFERENCES `shift_rule` (`id`),
  CONSTRAINT `chk_sgci_hours` CHECK (`effective_available_hours` >= 0),
  CONSTRAINT `chk_sgci_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班组日历实例';

-- 2026-11-11 资源日历实例，按对象类型、业务编码和日期唯一。
CREATE TABLE IF NOT EXISTS `resource_calendar_instance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录标识',
  `object_type` varchar(20) NOT NULL COMMENT '对象类型：RESOURCE_POOL资源池、RESOURCE资源',
  `object_id` bigint NOT NULL COMMENT '对象标识',
  `object_code` varchar(20) NOT NULL COMMENT '对象编码',
  `object_name` varchar(100) DEFAULT NULL COMMENT '对象名称快照',
  `cal_date` date NOT NULL COMMENT '日期',
  `effective_available_hours` decimal(12,6) NOT NULL COMMENT '有效可用小时数',
  `generated_at` varchar(2000) DEFAULT NULL COMMENT '日期内可用时间',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rci_object_date` (`object_type`,`object_code`,`cal_date`),
  KEY `idx_rci_object` (`object_type`,`object_id`),
  KEY `idx_rci_date` (`cal_date`),
  CONSTRAINT `chk_rci_type` CHECK (`object_type` IN ('RESOURCE_POOL','RESOURCE')),
  CONSTRAINT `chk_rci_hours` CHECK (`effective_available_hours` >= 0),
  CONSTRAINT `chk_rci_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源日历实例';

-- 2026-11-13：供应商主数据，主键沿用默认 id，不包含 enable_flag。
CREATE TABLE IF NOT EXISTS `supplier` (
  `id` bigint NOT NULL COMMENT '供应商标识',
  `supplier_code` varchar(20) NOT NULL COMMENT '供应商编码，与组织编码组合唯一',
  `supplier_name` varchar(50) NOT NULL COMMENT '供应商名称',
  `supplier_type` varchar(20) DEFAULT NULL COMMENT '供应商类别：原材料、外协、贸易',
  `supplier_grade` varchar(10) DEFAULT NULL COMMENT '供应商等级，仅作为管理属性',
  `org_id` bigint DEFAULT NULL COMMENT '所属生产组织标识',
  `org_code` varchar(20) DEFAULT NULL COMMENT '所属生产组织编码快照',
  `org_name` varchar(100) DEFAULT NULL COMMENT '所属生产组织名称快照',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '通用数据状态：0启用，1停用',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`id`), UNIQUE KEY `uk_supplier_code_org` (`supplier_code`, (COALESCE(`org_code`, ''))), KEY `idx_supplier_org` (`org_id`),
  CONSTRAINT `chk_supplier_type` CHECK (`supplier_type` IS NULL OR `supplier_type` IN ('RAW_MATERIAL','OUTSOURCING','TRADING')),
  CONSTRAINT `chk_supplier_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商主数据';

-- 2026-11-16：供应商编码与组织编码组合唯一；空组织按空字符串归组，函数索引要求 MySQL 8.0.13 或更新版本。
-- 已有 uk_supplier_code 单列索引的环境，核对目标索引不存在后按需单独执行，不属于空库初始化。
-- ALTER TABLE `supplier` DROP INDEX `uk_supplier_code`,
--   ADD UNIQUE KEY `uk_supplier_code_org` (`supplier_code`, (COALESCE(`org_code`, ''))),
--   MODIFY COLUMN `supplier_code` varchar(20) NOT NULL COMMENT '供应商编码，与组织编码组合唯一';

-- 2026-11-16：全局计划周期，由 basic-data 服务维护；结束日期按冻结期和展望期顺序计算，不落表。
CREATE TABLE IF NOT EXISTS `plan_period` (
  `id` bigint NOT NULL COMMENT '雪花算法生成的主键，不使用自增',
  `singleton_key` tinyint NOT NULL DEFAULT 1 COMMENT '固定单例标识1',
  `start_date` date NOT NULL COMMENT '周期开始日期，包含当天',
  `frozen_duration` int NOT NULL COMMENT '冻结期时长，零表示不冻结',
  `frozen_unit` varchar(8) NOT NULL COMMENT '冻结期单位：DAY、WEEK、MONTH、YEAR',
  `outlook_duration` int NOT NULL COMMENT '展望期时长，必须大于零',
  `outlook_unit` varchar(8) NOT NULL COMMENT '展望期单位：DAY、WEEK、MONTH、YEAR',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '公共状态，固定启用，不提供停用操作',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime(3) DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '修改人',
  `update_time` datetime(3) NOT NULL COMMENT '修改时间，用于并发校验',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_period_singleton` (`singleton_key`),
  CONSTRAINT `chk_plan_period_singleton` CHECK (`singleton_key` = 1),
  CONSTRAINT `chk_plan_period_duration` CHECK (`frozen_duration` >= 0 AND `outlook_duration` > 0),
  CONSTRAINT `chk_plan_period_frozen_unit` CHECK (`frozen_unit` IN ('DAY','WEEK','MONTH','YEAR')),
  CONSTRAINT `chk_plan_period_outlook_unit` CHECK (`outlook_unit` IN ('DAY','WEEK','MONTH','YEAR')),
  CONSTRAINT `chk_plan_period_status` CHECK (`status` = '0')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='全局计划周期';

-- 2026-11-16：仅适用于已按旧版固定主键1建表的环境，保留原记录主键；按需单独执行，不属于空库初始化。
-- ALTER TABLE `plan_period` DROP CHECK `chk_plan_period_singleton`,
--   ADD CONSTRAINT `chk_plan_period_singleton` CHECK (`singleton_key` = 1),
--   MODIFY COLUMN `id` bigint NOT NULL COMMENT '雪花算法生成的主键，不使用自增';

-- 2026-11-16：物料组及物料组规格重命名。仅供旧库手动迁移，不属于空库初始化。
-- 前置条件：原表、字段及约束仍为 product 命名，目标 item 表尚不存在；部署新版前执行。
-- ALTER TABLE `hk-basic`.`product_family`
--   DROP CHECK `chk_product_family_name`,
--   DROP CHECK `chk_product_family_level`,
--   DROP CHECK `chk_product_family_code`,
--   CHANGE COLUMN `id` `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物料组标识',
--   CHANGE COLUMN `product_family_code` `item_family_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组编码',
--   CHANGE COLUMN `product_family_name` `item_family_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组名称',
--   RENAME INDEX `uk_product_family_code` TO `uk_item_family_code`,
--   RENAME INDEX `idx_product_family_status` TO `idx_item_family_status`,
--   ADD CONSTRAINT `chk_item_family_code` CHECK ((char_length(trim(`item_family_code`)) > 0)),
--   ADD CONSTRAINT `chk_item_family_level` CHECK ((`agg_level` between 1 and 99)),
--   ADD CONSTRAINT `chk_item_family_name` CHECK ((char_length(trim(`item_family_name`)) > 0)),
--   COMMENT='物料组（大类）';
-- ALTER TABLE `hk-basic`.`product_group_specification`
--   CHANGE COLUMN `id` `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物料组规格标识',
--   CHANGE COLUMN `product_group_id` `item_group_id` bigint NOT NULL COMMENT '物料组标识',
--   CHANGE COLUMN `product_group_code` `item_group_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组代码',
--   CHANGE COLUMN `product_group_name` `item_group_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组名称',
--   RENAME INDEX `uk_product_group_specification` TO `uk_item_group_specification`,
--   RENAME INDEX `idx_product_group_specification_group_id` TO `idx_item_group_specification_group_id`,
--   RENAME INDEX `idx_product_group_specification_status` TO `idx_item_group_specification_status`,
--   COMMENT='物料组规格表';
-- ALTER TABLE `hk-basic`.`item`
--   DROP CHECK `chk_item_family`,
--   CHANGE COLUMN `product_family_id` `item_family_id` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料组标识',
--   CHANGE COLUMN `product_family_code` `item_family_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '物料组编码快照',
--   CHANGE COLUMN `product_family_name` `item_family_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '物料组名称快照',
--   ADD CONSTRAINT `chk_item_family` CHECK ((char_length(trim(`item_family_id`)) > 0));
-- RENAME TABLE `hk-basic`.`product_family` TO `hk-basic`.`item_family`, `hk-basic`.`product_group_specification` TO `hk-basic`.`item_group_specification`;





-- 2026-11-19：异常日历对象标识支持具体 ID 或全部对象 *，可重复执行。


-- 2026-11-23：异常日历支持逗号分隔的多选对象，保留单独通配符。
ALTER TABLE exception_calendar DROP INDEX idx_exception_calendar_object, MODIFY COLUMN object_id varchar(2000) NOT NULL COMMENT '对象ID列表，逗号分隔或*', MODIFY COLUMN object_code varchar(2000) NOT NULL COMMENT '对象编码列表，逗号分隔或*', MODIFY COLUMN object_name text DEFAULT NULL COMMENT '对象名称列表，逗号分隔', ADD INDEX idx_exception_calendar_object (object_type, object_id(191));

/*
2026-11-25：standard 命名旧库手动迁移，不属于空库初始化。
适用旧表 routing、routing_step、routing_resource_pool 仍存在、目标表不存在的 MySQL 8 环境；先备份并核对旧约束名称。
这些语句仅执行一次；新建环境使用上方最终 CREATE TABLE 定义。DDL 会隐式提交，不能作为整体事务回滚。
当前 luogu 配置对应 hk-basic 已完成迁移，不要再次执行。
ALTER TABLE `routing` DROP CHECK `chk_routing_code`;
ALTER TABLE `routing` DROP CHECK `chk_routing_name`;
ALTER TABLE `routing` DROP CHECK `chk_routing_status`;
ALTER TABLE `routing_step` DROP FOREIGN KEY `fk_routing_step_routing`;
ALTER TABLE `routing_step` DROP CHECK `chk_routing_step_code`;
ALTER TABLE `routing_step` DROP CHECK `chk_routing_step_seq`;
ALTER TABLE `routing_step` DROP CHECK `chk_routing_step_status`;
ALTER TABLE `routing_resource_pool` DROP FOREIGN KEY `fk_routing_resource_pool_pool_code`;
ALTER TABLE `routing_resource_pool` DROP FOREIGN KEY `fk_routing_resource_pool_pool_id`;
ALTER TABLE `routing_resource_pool` DROP FOREIGN KEY `fk_routing_resource_pool_routing`;
ALTER TABLE `routing_resource_pool` DROP CHECK `chk_routing_resource_pool_priority`;
ALTER TABLE `routing_resource_pool` DROP CHECK `chk_routing_resource_pool_status`;
ALTER TABLE `supply_method` DROP CHECK `chk_supply_method_configuration`;
ALTER TABLE `routing` CHANGE COLUMN `routing_code` `standard_routing_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准工序编码';
ALTER TABLE `routing` CHANGE COLUMN `routing_name` `standard_routing_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准工序名称';
ALTER TABLE `routing` RENAME INDEX `uk_routing_code` TO `uk_standard_routing_code`;
ALTER TABLE `routing_step` CHANGE COLUMN `routing_step_code` `standard_routing_step_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准工艺路径编号，同编号组成一条路径';
ALTER TABLE `routing_step` CHANGE COLUMN `routing_id` `standard_routing_id` bigint NOT NULL COMMENT '标准工序默认主键';
ALTER TABLE `routing_step` CHANGE COLUMN `routing_code` `standard_routing_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准工序编码快照';
ALTER TABLE `routing_step` CHANGE COLUMN `routing_name` `standard_routing_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准工序名称快照';
ALTER TABLE `routing_step` RENAME INDEX `uk_routing_step_code_seq` TO `uk_standard_routing_step_code_seq`;
ALTER TABLE `routing_step` RENAME INDEX `idx_routing_step_routing_id` TO `idx_standard_routing_step_standard_routing_id`;
ALTER TABLE `routing_resource_pool` CHANGE COLUMN `routing_id` `standard_routing_id` bigint NOT NULL COMMENT '标准工序默认主键';
ALTER TABLE `routing_resource_pool` CHANGE COLUMN `routing_code` `standard_routing_code` varchar(20) NOT NULL COMMENT '标准工序编码快照';
ALTER TABLE `routing_resource_pool` CHANGE COLUMN `routing_name` `standard_routing_name` varchar(50) NOT NULL COMMENT '标准工序名称快照';
ALTER TABLE `routing_resource_pool` RENAME INDEX `uk_routing_resource_pool` TO `uk_standard_routing_resource_pool`;
ALTER TABLE `routing_resource_pool` RENAME INDEX `idx_routing_resource_pool_pool_id` TO `idx_standard_routing_resource_pool_pool_id`;
ALTER TABLE `routing_resource_pool` RENAME INDEX `idx_routing_resource_pool_pool_code` TO `idx_standard_routing_resource_pool_pool_code`;
ALTER TABLE `supply_method` CHANGE COLUMN `routing_id` `routing_code` varchar(20) DEFAULT NULL COMMENT '工艺路径编码';
RENAME TABLE routing TO standard_routing, routing_step TO standard_routing_step, routing_resource_pool TO standard_routing_resource_pool;
ALTER TABLE `standard_routing` ADD CONSTRAINT `chk_standard_routing_code` CHECK ((char_length(trim(`standard_routing_code`)) > 0));
ALTER TABLE `standard_routing` ADD CONSTRAINT `chk_standard_routing_name` CHECK ((char_length(trim(`standard_routing_name`)) > 0));
ALTER TABLE `standard_routing` ADD CONSTRAINT `chk_standard_routing_status` CHECK ((`status` in (_utf8mb4'0',_utf8mb4'1')));
ALTER TABLE `standard_routing_step` ADD CONSTRAINT `fk_standard_routing_step_standard_routing` FOREIGN KEY (`standard_routing_id`) REFERENCES `standard_routing` (`id`);
ALTER TABLE `standard_routing_step` ADD CONSTRAINT `chk_standard_routing_step_code` CHECK ((char_length(trim(`standard_routing_step_code`)) > 0));
ALTER TABLE `standard_routing_step` ADD CONSTRAINT `chk_standard_routing_step_seq` CHECK ((`seq_no` between 1 and 9999));
ALTER TABLE `standard_routing_step` ADD CONSTRAINT `chk_standard_routing_step_status` CHECK ((`status` in (_utf8mb4'0',_utf8mb4'1')));
ALTER TABLE `standard_routing_resource_pool` ADD CONSTRAINT `fk_standard_routing_resource_pool_pool_code` FOREIGN KEY (`pool_code`) REFERENCES `resource_pool` (`pool_code`);
ALTER TABLE `standard_routing_resource_pool` ADD CONSTRAINT `fk_standard_routing_resource_pool_pool_id` FOREIGN KEY (`pool_id`) REFERENCES `resource_pool` (`id`);
ALTER TABLE `standard_routing_resource_pool` ADD CONSTRAINT `fk_standard_routing_resource_pool_standard_routing` FOREIGN KEY (`standard_routing_id`) REFERENCES `standard_routing` (`id`);
ALTER TABLE `standard_routing_resource_pool` ADD CONSTRAINT `chk_standard_routing_resource_pool_priority` CHECK ((`priority_flag` in (_utf8mb4'MAIN',_utf8mb4'BACK')));
ALTER TABLE `standard_routing_resource_pool` ADD CONSTRAINT `chk_standard_routing_resource_pool_status` CHECK ((`status` in (_utf8mb4'0',_utf8mb4'1')));
ALTER TABLE `supply_method` ADD CONSTRAINT `chk_supply_method_configuration` CHECK ((((`method_type` = _utf8mb4'MK') and (`bom_version` is not null) and (length(trim(`bom_version`)) > 0) and (`standard_routing_id` is not null) and (length(trim(`standard_routing_id`)) > 0) and ((`source_code` is null) or (length(trim(`source_code`)) = 0))) or ((`method_type` in (_utf8mb4'PU',_utf8mb4'TR')) and (`source_code` is not null) and (length(trim(`source_code`)) > 0))));
ALTER TABLE standard_routing COMMENT='标准工序主数据';
ALTER TABLE standard_routing_step COMMENT='标准工艺路径步骤';
ALTER TABLE standard_routing_resource_pool COMMENT='标准工序资源池关联';
*/

-- 2026-11-27：工艺路径头，默认主键，路径编码全局唯一。
CREATE TABLE IF NOT EXISTS `routing` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `routing_code` varchar(20) NOT NULL COMMENT '工艺路径编码，业务唯一键',
    `routing_name` varchar(50) NOT NULL COMMENT '工艺路径名称',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '数据状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_routing_code` (`routing_code`),
    CONSTRAINT `chk_routing_code` CHECK (CHAR_LENGTH(TRIM(`routing_code`)) > 0),
    CONSTRAINT `chk_routing_name` CHECK (CHAR_LENGTH(TRIM(`routing_name`)) > 0),
    CONSTRAINT `chk_routing_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工艺路径头';

-- 2026-11-27：工艺路径步骤，路径及顺序号组合唯一，引用路径头及标准工序。

/*
2026-11-27：routing_step标准工序关联字段命名调整。
仅适用于已有operation_id、operation_code、operation_name及对应旧索引、约束的旧库。
空库使用上方最终建表定义；确认旧字段存在且新字段尚不存在后，手动执行以下语句一次。
外键仍引用standard_routing.id，保留数据与默认主键，不改变路径位置唯一规则。
ALTER TABLE routing_step DROP FOREIGN KEY fk_routing_step_operation, DROP CHECK chk_routing_step_operation_code, DROP CHECK chk_routing_step_operation_name, RENAME COLUMN operation_id TO standard_routing_step_id, RENAME COLUMN operation_code TO standard_routing_step_code, RENAME COLUMN operation_name TO standard_routing_step_name, RENAME INDEX idx_routing_step_operation_id TO idx_routing_step_standard_routing_step_id, ADD CONSTRAINT fk_routing_step_standard_routing_step FOREIGN KEY (standard_routing_step_id) REFERENCES standard_routing(id), ADD CONSTRAINT chk_routing_step_standard_routing_step_code CHECK (CHAR_LENGTH(TRIM(standard_routing_step_code)) > 0), ADD CONSTRAINT chk_routing_step_standard_routing_step_name CHECK (CHAR_LENGTH(TRIM(standard_routing_step_name)) > 0);
*/

-- 2026-11-27：Operation工序主数据及资源池关联，替代旧标准工艺路径业务。
CREATE TABLE IF NOT EXISTS `operation` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `operation_code` varchar(20) NOT NULL COMMENT '工序编码，业务唯一键',
    `operation_name` varchar(50) NOT NULL COMMENT '工序名称',
    `seq_no` int DEFAULT NULL COMMENT '工序序号，可空正整数',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '数据状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_operation_code` (`operation_code`),
    CONSTRAINT `chk_operation_code` CHECK (CHAR_LENGTH(TRIM(`operation_code`)) > 0),
    CONSTRAINT `chk_operation_name` CHECK (CHAR_LENGTH(TRIM(`operation_name`)) > 0),
    CONSTRAINT `chk_operation_seq` CHECK (`seq_no` > 0),
    CONSTRAINT `chk_operation_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工序主数据';
CREATE TABLE IF NOT EXISTS `operation_resource_pool` (
    `id` bigint NOT NULL COMMENT '默认关联主键',
    `operation_id` bigint NOT NULL COMMENT '工序默认主键',
    `operation_code` varchar(20) NOT NULL COMMENT '工序编码快照',
    `operation_name` varchar(50) NOT NULL COMMENT '工序名称快照',
    `pool_id` bigint NOT NULL COMMENT '资源池默认主键',
    `pool_code` varchar(20) NOT NULL COMMENT '资源池编码',
    `pool_name` varchar(50) NOT NULL COMMENT '资源池名称快照',
    `priority_flag` varchar(4) NOT NULL COMMENT '主备优先级（MAIN主 BACK备）',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '数据状态（0启用 1停用）',
    `create_by` varchar(64) DEFAULT '' COMMENT '创建人',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT '' COMMENT '更新人',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_operation_resource_pool` (`operation_id`, `pool_code`),
    KEY `idx_operation_resource_pool_pool_id` (`pool_id`),
    KEY `idx_operation_resource_pool_pool_code` (`pool_code`),
    CONSTRAINT `fk_operation_resource_pool_operation` FOREIGN KEY (`operation_id`) REFERENCES `operation` (`id`),
    CONSTRAINT `fk_operation_resource_pool_pool_id` FOREIGN KEY (`pool_id`) REFERENCES `resource_pool` (`id`),
    CONSTRAINT `fk_operation_resource_pool_pool_code` FOREIGN KEY (`pool_code`) REFERENCES `resource_pool` (`pool_code`),
    CONSTRAINT `chk_operation_resource_pool_priority` CHECK (`priority_flag` IN ('MAIN','BACK')),
    CONSTRAINT `chk_operation_resource_pool_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工序资源池关联';
-- 2026-11-27：路径步骤关联Operation工序主数据。
CREATE TABLE IF NOT EXISTS `routing_step` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `routing_id` bigint NOT NULL COMMENT '工艺路径主键，引用routing.id',
    `routing_code` varchar(20) NOT NULL COMMENT '工艺路径编码快照',
    `routing_name` varchar(50) NOT NULL COMMENT '工艺路径名称快照',
    `operation_id` bigint NOT NULL COMMENT '工序主键，引用operation.id',
    `operation_code` varchar(20) NOT NULL COMMENT '工序编码快照',
    `operation_name` varchar(50) NOT NULL COMMENT '工序名称快照',
    `seq_no` smallint unsigned NOT NULL COMMENT '路径内顺序号，1至9999',
    `sandblasting_number` int DEFAULT NULL COMMENT '喷砂层数',
    `sandblasting_time` int DEFAULT NULL COMMENT '喷砂时间（分钟）',
    `dry_time` int DEFAULT NULL COMMENT '干燥时间（小时）',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '数据状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_routing_step_path_seq` (`routing_id`,`seq_no`),
    UNIQUE KEY `uk_routing_step_path_operation` (`routing_id`,`operation_id`),
    KEY `idx_routing_step_operation` (`operation_id`),
    CONSTRAINT `fk_routing_step_operation` FOREIGN KEY (`operation_id`) REFERENCES `operation` (`id`),
    CONSTRAINT `chk_routing_step_operation_code` CHECK (CHAR_LENGTH(TRIM(`operation_code`)) > 0),
    CONSTRAINT `chk_routing_step_operation_name` CHECK (CHAR_LENGTH(TRIM(`operation_name`)) > 0),
    CONSTRAINT `fk_routing_step_routing` FOREIGN KEY (`routing_id`) REFERENCES `routing` (`id`),
    CONSTRAINT `chk_routing_step_seq` CHECK (`seq_no` BETWEEN 1 AND 9999),
    CONSTRAINT `chk_routing_step_routing_code` CHECK (CHAR_LENGTH(TRIM(`routing_code`)) > 0),
    CONSTRAINT `chk_routing_step_routing_name` CHECK (CHAR_LENGTH(TRIM(`routing_name`)) > 0),
    CONSTRAINT `chk_routing_step_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工艺路径步骤';

/*
2026-11-27：删除StandardRouting维护，旧StandardRoutingStep转为Operation主数据。
以下语句仅适用于旧结构：standard_routing_step、standard_routing_resource_pool及routing_step三个工序字段仍存在。
执行前备份数据并检查旧路径编码是否重复；非空旧表需先确定路径编号到独立工序的映射，不能直接套用本次空表迁移。
本次目标库三表均为空，已核验后执行。原standard_routing物理表及数据保留，不在初始化定义中重新创建。
ALTER TABLE routing_step DROP FOREIGN KEY fk_routing_step_standard_routing_step, DROP CHECK chk_routing_step_standard_routing_step_code, DROP CHECK chk_routing_step_standard_routing_step_name, DROP COLUMN standard_routing_step_id, DROP COLUMN standard_routing_step_code, DROP COLUMN standard_routing_step_name;
ALTER TABLE standard_routing_step DROP FOREIGN KEY fk_standard_routing_step_standard_routing, DROP CHECK chk_standard_routing_step_code, DROP CHECK chk_standard_routing_step_seq, DROP CHECK chk_standard_routing_step_status, DROP INDEX uk_standard_routing_step_code_seq, DROP INDEX idx_standard_routing_step_standard_routing_id, DROP COLUMN seq_no, DROP COLUMN standard_routing_id, DROP COLUMN standard_routing_code, RENAME COLUMN standard_routing_step_code TO operation_code, RENAME COLUMN standard_routing_name TO operation_name, ADD UNIQUE KEY uk_operation_code(operation_code), ADD CONSTRAINT chk_operation_code CHECK(CHAR_LENGTH(TRIM(operation_code))>0), ADD CONSTRAINT chk_operation_name CHECK(CHAR_LENGTH(TRIM(operation_name))>0), ADD CONSTRAINT chk_operation_status CHECK(status IN('0','1'));
RENAME TABLE standard_routing_step TO operation;
ALTER TABLE operation COMMENT='工序主数据';
ALTER TABLE standard_routing_resource_pool DROP FOREIGN KEY fk_standard_routing_resource_pool_standard_routing, RENAME COLUMN standard_routing_id TO operation_id, RENAME COLUMN standard_routing_code TO operation_code, RENAME COLUMN standard_routing_name TO operation_name, RENAME INDEX uk_standard_routing_resource_pool TO uk_operation_resource_pool, RENAME INDEX idx_standard_routing_resource_pool_pool_id TO idx_operation_resource_pool_pool_id, RENAME INDEX idx_standard_routing_resource_pool_pool_code TO idx_operation_resource_pool_pool_code, DROP FOREIGN KEY fk_standard_routing_resource_pool_pool_code, DROP FOREIGN KEY fk_standard_routing_resource_pool_pool_id, DROP CHECK chk_standard_routing_resource_pool_priority, DROP CHECK chk_standard_routing_resource_pool_status, ADD CONSTRAINT fk_operation_resource_pool_operation FOREIGN KEY(operation_id) REFERENCES operation(id), ADD CONSTRAINT fk_operation_resource_pool_pool_code FOREIGN KEY(pool_code) REFERENCES resource_pool(pool_code), ADD CONSTRAINT fk_operation_resource_pool_pool_id FOREIGN KEY(pool_id) REFERENCES resource_pool(id), ADD CONSTRAINT chk_operation_resource_pool_priority CHECK(priority_flag IN('MAIN','BACK')), ADD CONSTRAINT chk_operation_resource_pool_status CHECK(status IN('0','1'));
RENAME TABLE standard_routing_resource_pool TO operation_resource_pool;
ALTER TABLE operation_resource_pool COMMENT='工序资源池关联';
ALTER TABLE supply_method DROP CHECK chk_supply_method_configuration, CHANGE COLUMN standard_routing_id routing_code varchar(20) DEFAULT NULL COMMENT 'Routing code', ADD CONSTRAINT `chk_supply_method_configuration` CHECK ((((`method_type` = _utf8mb4'MK') and (`bom_version` is not null) and (length(trim(`bom_version`)) > 0) and (`routing_code` is not null) and (length(trim(`routing_code`)) > 0) and ((`source_code` is null) or (length(trim(`source_code`)) = 0))) or ((`method_type` in (_utf8mb4'PU',_utf8mb4'TR')) and (`source_code` is not null) and (length(trim(`source_code`)) > 0))));
*/

/*
2026-11-27：RoutingStep关联Operation并增加路径工序唯一性，Operation增加可空正整数序号。
以下旧库升级仅适用于routing_step为空且尚未包含operation三字段的环境。
非空旧表必须先明确每行来源工序，回填后再启用非空及唯一约束，禁止猜测关联。
ALTER TABLE operation ADD COLUMN seq_no int DEFAULT NULL COMMENT '工序序号，可空正整数' AFTER operation_name, ADD CONSTRAINT chk_operation_seq CHECK (seq_no > 0);
ALTER TABLE routing_step ADD COLUMN operation_id bigint NOT NULL COMMENT '工序主键，引用operation.id' AFTER routing_name, ADD COLUMN operation_code varchar(20) NOT NULL COMMENT '工序编码快照' AFTER operation_id, ADD COLUMN operation_name varchar(50) NOT NULL COMMENT '工序名称快照' AFTER operation_code, ADD UNIQUE KEY uk_routing_step_path_operation (routing_id,operation_id), ADD KEY idx_routing_step_operation (operation_id), ADD CONSTRAINT fk_routing_step_operation FOREIGN KEY (operation_id) REFERENCES operation(id), ADD CONSTRAINT chk_routing_step_operation_code CHECK (CHAR_LENGTH(TRIM(operation_code)) > 0), ADD CONSTRAINT chk_routing_step_operation_name CHECK (CHAR_LENGTH(TRIM(operation_name)) > 0);
*/

-- 2026-11-25：MPS 外协限额，每个公司维护一条单月上限，单位使用枚举。
CREATE TABLE IF NOT EXISTS `outsourcing_quota` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `company_code` varchar(20) NOT NULL COMMENT '公司编码，来源生产组织编码',
    `company_name` varchar(50) NOT NULL COMMENT '公司名称，生产组织名称快照',
    `monthly_limit` decimal(20,6) NOT NULL DEFAULT '0.000000' COMMENT '单月外协数量上限',
    `unit` varchar(20) NOT NULL DEFAULT 'PIECE' COMMENT '计量单位枚举编码',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '默认状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_outsourcing_quota_company` (`company_code`),
    CONSTRAINT `chk_outsourcing_quota_code` CHECK (CHAR_LENGTH(TRIM(`company_code`)) > 0),
    CONSTRAINT `chk_outsourcing_quota_name` CHECK (CHAR_LENGTH(TRIM(`company_name`)) > 0),
    CONSTRAINT `chk_outsourcing_quota_limit` CHECK (`monthly_limit` >= 0),
    CONSTRAINT `chk_outsourcing_quota_unit` CHECK (`unit` IN ('PIECE','UNIT','SET','MACHINE','KILOGRAM','TON','METER','SQUARE_METER','CUBIC_METER','LITER')),
    CONSTRAINT `chk_outsourcing_quota_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外协限额';

-- 2026-11-25：MPS 工艺段，编码全局唯一，组织快照来源生产组织。
CREATE TABLE IF NOT EXISTS `process_segment` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `org_id` bigint NOT NULL COMMENT '所属生产组织默认主键快照',
    `org_code` varchar(20) NOT NULL COMMENT '所属生产组织编码',
    `org_name` varchar(50) NOT NULL COMMENT '所属生产组织名称快照',
    `process_segment_code` varchar(20) NOT NULL COMMENT '全局唯一工艺段编码',
    `process_segment_name` varchar(50) NOT NULL COMMENT '工艺段名称',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '默认状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_process_segment_code` (`process_segment_code`),
    KEY `idx_process_segment_org_id` (`org_id`),
    KEY `idx_process_segment_org_code` (`org_code`),
    CONSTRAINT `chk_process_segment_org_id` CHECK (`org_id` > 0),
    CONSTRAINT `chk_process_segment_org_code` CHECK (CHAR_LENGTH(TRIM(`org_code`)) > 0),
    CONSTRAINT `chk_process_segment_org_name` CHECK (CHAR_LENGTH(TRIM(`org_name`)) > 0),
    CONSTRAINT `chk_process_segment_code` CHECK (CHAR_LENGTH(TRIM(`process_segment_code`)) > 0),
    CONSTRAINT `chk_process_segment_name` CHECK (CHAR_LENGTH(TRIM(`process_segment_name`)) > 0),
    CONSTRAINT `chk_process_segment_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工艺段';

-- 2026-11-25：MPS 外协产能，按供应商标识唯一，周期按天。
CREATE TABLE IF NOT EXISTS `outsourcing_capacity` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `supplier_id` bigint NOT NULL COMMENT '厂家供应商主键，唯一',
    `supplier_code` varchar(20) NOT NULL COMMENT '厂家编码快照',
    `supplier_name` varchar(50) NOT NULL COMMENT '厂家名称快照',
    `supplier_org_id` bigint DEFAULT NULL COMMENT '厂家所属组织标识快照',
    `supplier_org_code` varchar(20) DEFAULT NULL COMMENT '厂家所属组织编码快照',
    `supplier_org_name` varchar(100) DEFAULT NULL COMMENT '厂家所属组织名称快照',
    `capacity_type` varchar(20) NOT NULL COMMENT '产能类型：FINITE有限，INFINITE无限',
    `capacity_value` decimal(20,6) DEFAULT NULL COMMENT '每日产能数量，无限产能为空',
    `unit` varchar(20) DEFAULT NULL COMMENT '数量单位枚举，无限产能为空',
    `lead_time_days` int NOT NULL DEFAULT '3' COMMENT '交付周期天数，零表示当天',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '默认状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_outsourcing_capacity_supplier` (`supplier_id`),
    KEY `idx_outsourcing_capacity_supplier_code_org` (`supplier_code`,`supplier_org_code`),
    CONSTRAINT `chk_outsourcing_capacity_supplier_id` CHECK (`supplier_id` > 0),
    CONSTRAINT `chk_outsourcing_capacity_supplier_code` CHECK (CHAR_LENGTH(TRIM(`supplier_code`)) > 0),
    CONSTRAINT `chk_outsourcing_capacity_supplier_name` CHECK (CHAR_LENGTH(TRIM(`supplier_name`)) > 0),
    CONSTRAINT `chk_outsourcing_capacity_type` CHECK (`capacity_type` IN ('FINITE','INFINITE')),
    CONSTRAINT `chk_outsourcing_capacity_values` CHECK (
        (`capacity_type`='FINITE' AND `capacity_value` IS NOT NULL AND `capacity_value` >= 0 AND `unit` IS NOT NULL AND `unit` IN ('PIECE','UNIT','SET','MACHINE','KILOGRAM','TON','METER','SQUARE_METER','CUBIC_METER','LITER'))
        OR (`capacity_type`='INFINITE' AND `capacity_value` IS NULL AND `unit` IS NULL)
    ),
    CONSTRAINT `chk_outsourcing_capacity_period` CHECK (`lead_time_days` >= 0),
    CONSTRAINT `chk_outsourcing_capacity_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外协产能';

-- 2026-11-25：MPS 物料工艺路线，物料编码、版本及工艺段编码组合唯一。
CREATE TABLE IF NOT EXISTS `item_routing_stage` (
    `id` bigint NOT NULL COMMENT '默认雪花主键',
    `item_id` bigint NOT NULL COMMENT '关联物料默认主键快照',
    `item_code` varchar(20) NOT NULL COMMENT '物料编码',
    `item_name` varchar(50) NOT NULL COMMENT '物料名称快照',
    `routing_version` varchar(20) NOT NULL COMMENT '工艺路线版本',
    `process_segment_id` bigint NOT NULL COMMENT '关联工艺段默认主键快照',
    `process_segment_code` varchar(20) NOT NULL COMMENT '工艺段编码',
    `process_segment_name` varchar(50) NOT NULL COMMENT '工艺段名称快照',
    `cycle_days` decimal(12,6) NOT NULL DEFAULT '0.000000' COMMENT '周期天数，支持小数',
    `status` char(1) NOT NULL DEFAULT '0' COMMENT '默认状态：0启用，1停用',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_item_routing_stage_item_version_segment` (`item_code`,`routing_version`,`process_segment_code`),
    KEY `idx_item_routing_stage_item_id` (`item_id`),
    KEY `idx_item_routing_stage_segment_id` (`process_segment_id`),
    CONSTRAINT `chk_item_routing_stage_item_id` CHECK (`item_id` > 0),
    CONSTRAINT `chk_item_routing_stage_segment_id` CHECK (`process_segment_id` > 0),
    CONSTRAINT `chk_item_routing_stage_item_code` CHECK (CHAR_LENGTH(TRIM(`item_code`)) > 0),
    CONSTRAINT `chk_item_routing_stage_item_name` CHECK (CHAR_LENGTH(TRIM(`item_name`)) > 0),
    CONSTRAINT `chk_item_routing_stage_version` CHECK (CHAR_LENGTH(TRIM(`routing_version`)) > 0),
    CONSTRAINT `chk_item_routing_stage_segment_code` CHECK (CHAR_LENGTH(TRIM(`process_segment_code`)) > 0),
    CONSTRAINT `chk_item_routing_stage_segment_name` CHECK (CHAR_LENGTH(TRIM(`process_segment_name`)) > 0),
    CONSTRAINT `chk_item_routing_stage_cycle` CHECK (`cycle_days` >= 0),
    CONSTRAINT `chk_item_routing_stage_status` CHECK (`status` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物料工艺路线';

/*
2026-11-26：物料工艺路线统一命名为 item_routing_stage。
仅适用于已存在 item_routing、尚无 item_routing_stage 的旧库；确认表名及以下旧索引、检查约束存在后手动执行。
整段仅执行一次，数据、字段及主键保持不变；空库直接使用上方最终建表定义。
RENAME TABLE `item_routing` TO `item_routing_stage`;
ALTER TABLE `item_routing_stage`
    RENAME INDEX `idx_item_routing_item_id` TO `idx_item_routing_stage_item_id`,
    RENAME INDEX `idx_item_routing_segment_id` TO `idx_item_routing_stage_segment_id`,
    RENAME INDEX `uk_item_routing_item_version_segment` TO `uk_item_routing_stage_item_version_segment`,
    DROP CHECK `chk_item_routing_cycle`,
    ADD CONSTRAINT `chk_item_routing_stage_cycle` CHECK (`cycle_days` >= 0),
    DROP CHECK `chk_item_routing_item_code`,
    ADD CONSTRAINT `chk_item_routing_stage_item_code` CHECK (char_length(trim(`item_code`)) > 0),
    DROP CHECK `chk_item_routing_item_id`,
    ADD CONSTRAINT `chk_item_routing_stage_item_id` CHECK (`item_id` > 0),
    DROP CHECK `chk_item_routing_item_name`,
    ADD CONSTRAINT `chk_item_routing_stage_item_name` CHECK (char_length(trim(`item_name`)) > 0),
    DROP CHECK `chk_item_routing_segment_code`,
    ADD CONSTRAINT `chk_item_routing_stage_segment_code` CHECK (char_length(trim(`process_segment_code`)) > 0),
    DROP CHECK `chk_item_routing_segment_id`,
    ADD CONSTRAINT `chk_item_routing_stage_segment_id` CHECK (`process_segment_id` > 0),
    DROP CHECK `chk_item_routing_segment_name`,
    ADD CONSTRAINT `chk_item_routing_stage_segment_name` CHECK (char_length(trim(`process_segment_name`)) > 0),
    DROP CHECK `chk_item_routing_status`,
    ADD CONSTRAINT `chk_item_routing_stage_status` CHECK (`status` in (_utf8mb4'0',_utf8mb4'1')),
    DROP CHECK `chk_item_routing_version`,
    ADD CONSTRAINT `chk_item_routing_stage_version` CHECK (char_length(trim(`routing_version`)) > 0);
*/

-- 2026-12-01：工艺路径步骤补充喷砂和干燥参数，可重复执行，原有记录保留空值。
SET @routing_step_column_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'routing_step' AND column_name = 'sandblasting_number'),
    'SELECT 1',
    'ALTER TABLE routing_step ADD COLUMN sandblasting_number int DEFAULT NULL COMMENT ''喷砂层数'' AFTER seq_no'
);
PREPARE routing_step_column_stmt FROM @routing_step_column_sql;
EXECUTE routing_step_column_stmt;
DEALLOCATE PREPARE routing_step_column_stmt;

SET @routing_step_column_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'routing_step' AND column_name = 'sandblasting_time'),
    'SELECT 1',
    'ALTER TABLE routing_step ADD COLUMN sandblasting_time int DEFAULT NULL COMMENT ''喷砂时间（分钟）'' AFTER sandblasting_number'
);
PREPARE routing_step_column_stmt FROM @routing_step_column_sql;
EXECUTE routing_step_column_stmt;
DEALLOCATE PREPARE routing_step_column_stmt;

SET @routing_step_column_sql = IF(
    EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'routing_step' AND column_name = 'dry_time'),
    'SELECT 1',
    'ALTER TABLE routing_step ADD COLUMN dry_time int DEFAULT NULL COMMENT ''干燥时间（小时）'' AFTER sandblasting_time'
);
PREPARE routing_step_column_stmt FROM @routing_step_column_sql;
EXECUTE routing_step_column_stmt;
DEALLOCATE PREPARE routing_step_column_stmt;

/*
2026-12-01：组织新增可空类型，历史数据不按层级自动推断。仅适用于尚无org_type列的旧库。
ALTER TABLE production_org ADD COLUMN org_type varchar(32) DEFAULT NULL COMMENT '组织类型：GROUP集团、SUBSIDIARY子公司、PRODUCTION_DEPARTMENT生产部门' AFTER org_name, ADD KEY idx_production_org_type (org_type), ADD CONSTRAINT chk_production_org_type CHECK (org_type IN ('GROUP','SUBSIDIARY','PRODUCTION_DEPARTMENT'));
*/

/* 2026-12-01：物料主数据补齐图片字段，旧库按缺失字段执行。
ALTER TABLE `item`
  ADD COLUMN `drawing_no` varchar(100) DEFAULT NULL COMMENT '图号',
  ADD COLUMN `product_type` varchar(20) DEFAULT NULL COMMENT '产品类型',
  ADD COLUMN `process_type` varchar(20) DEFAULT NULL COMMENT '工艺类型',
  ADD COLUMN `specification` varchar(200) DEFAULT NULL COMMENT '规格',
  ADD COLUMN `model` varchar(100) DEFAULT NULL COMMENT '型号',
  ADD COLUMN `unit_weight` decimal(20,6) DEFAULT NULL COMMENT '单件重量',
  ADD COLUMN `material` varchar(100) DEFAULT NULL COMMENT '材料',
  ADD COLUMN `group_count` int DEFAULT NULL COMMENT '组数',
  ADD COLUMN `yield_rate` decimal(7,6) DEFAULT NULL COMMENT '合格率',
  ADD COLUMN `order_merge_flag` varchar(3) DEFAULT NULL COMMENT '订单可串';
*/
