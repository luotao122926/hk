-- 10_基础数据兼容最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.bom：标准BOM数据表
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
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料编码',
    `material_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
    `parent_material_code` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '父件编码',
    `parent_material_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '父件名称',
    `quantity` decimal
(
    18,
    6
) NOT NULL COMMENT '数量',
    `virtual_part` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '是否虚拟件（0否 1是）',
    `version` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '版本号',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_bom_parent_material_version`
(
    `parent_material_code`,
    `material_code`,
    `version`
),
    KEY `idx_bom_material_name`
(
    `material_name`
),
    KEY `idx_bom_parent_material_name`
(
    `parent_material_name`
),
    KEY `idx_bom_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='标准BOM数据表';

-- hk.customer：客户信息表
CREATE TABLE IF NOT EXISTS `customer`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '客户标识',
    `customer_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户编码',
    `customer_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户名称',
    `customer_level` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户等级',
    `contact_phone` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系方式，支持区号和手机号',
    `address` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户地址',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_customer_code`
(
    `customer_code`
),
    KEY `idx_customer_name`
(
    `customer_name`
),
    KEY `idx_customer_level`
(
    `customer_level`
),
    KEY `idx_customer_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='客户信息表';

-- hk.equipment：设备信息表
CREATE TABLE IF NOT EXISTS `equipment`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '数据主键',
    `equipment_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备代码',
    `equipment_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备名称',
    `arrival_time` datetime NOT NULL COMMENT '到货时间',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_equipment_code`
(
    `equipment_code`
),
    KEY `idx_equipment_name`
(
    `equipment_name`
),
    KEY `idx_equipment_arrival_time`
(
    `arrival_time`
),
    KEY `idx_equipment_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='设备信息表';

-- hk.item：物料主数据表
CREATE TABLE IF NOT EXISTS `item`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '物料标识',
    `material_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料代码',
    `material_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
    `product_group_id` bigint NOT NULL COMMENT '产品组标识',
    `product_group_code` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组代码',
    `product_group_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组名称',
    `manufacturing_enabled` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '制造属性（0否 1是）',
    `purchasing_enabled` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '采购属性（0否 1是）',
    `material_category` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料类别（FINISHED成品 SEMI_FINISHED半成品 RAW_MATERIAL原材料）',
    `unit` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '计量单位',
    `grade` int NOT NULL DEFAULT '0' COMMENT '物料等级',
    `packaging_type` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '包装类型',
    `manufacturing_cycle` int NOT NULL DEFAULT '0' COMMENT '制造周期',
    `purchasing_cycle` int NOT NULL DEFAULT '0' COMMENT '采购周期',
    `key_material` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '是否关键物料（0否 1是）',
    `custom_spec_enabled` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '是否启用自定义规格（0否 1是）',
    `priority` int NOT NULL DEFAULT '0' COMMENT '物料优先级，数值越小优先级越高',
    `valid_start_time` datetime DEFAULT NULL COMMENT '有效期开始时间',
    `valid_end_time` datetime DEFAULT NULL COMMENT '有效期结束时间',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_item_code`
(
    `material_code`
),
    KEY `idx_item_group_id`
(
    `product_group_id`
),
    KEY `idx_item_category`
(
    `material_category`
),
    KEY `idx_item_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='物料主数据表';

-- hk.item_specification：物料规格表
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
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料代码',
    `item_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物料名称',
    `material_type` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '物料类型',
    `material_source` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '物料来源',
    `specification` varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规格名称',
    `specification_data` text COLLATE utf8mb4_unicode_ci COMMENT '规格数据',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_item_specification`
(
    `item_id`,
    `specification`
),
    KEY `idx_item_specification_item_id`
(
    `item_id`
),
    KEY `idx_item_specification_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='物料规格表';

-- hk.item_substitute：物料替代料关系表
CREATE TABLE IF NOT EXISTS `item_substitute`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '替代关系标识',
    `item_id`
    bigint
    NOT
    NULL
    COMMENT
    '原物料标识',
    `item_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原物料代码',
    `item_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原物料名称',
    `substitute_item_id` bigint NOT NULL COMMENT '替代料标识',
    `substitute_item_code` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '替代料代码',
    `substitute_item_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '替代料名称',
    `effective_time` datetime NOT NULL COMMENT '生效时间',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_item_substitute_relation`
(
    `item_id`,
    `substitute_item_id`,
    `effective_time`
),
    KEY `idx_item_substitute_item_id`
(
    `item_id`
),
    KEY `idx_item_substitute_substitute_id`
(
    `substitute_item_id`
),
    KEY `idx_item_substitute_effective_time`
(
    `effective_time`
),
    KEY `idx_item_substitute_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='物料替代料关系表';

-- hk.organization：组织信息表
CREATE TABLE IF NOT EXISTS `organization`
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
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织代码',
    `org_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织名称',
    `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '上级组织标识，0表示根组织',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_organization_org_code`
(
    `org_code`
),
    KEY `idx_organization_parent_id`
(
    `parent_id`
),
    KEY `idx_organization_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='组织信息表';

-- hk.product_group：产品组信息表
CREATE TABLE IF NOT EXISTS `product_group`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '产品组标识',
    `product_group_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组代码',
    `product_group_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组名称',
    `custom_spec_enabled` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '是否启用自定义规格（0否 1是）',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_product_group_code`
(
    `product_group_code`
),
    KEY `idx_product_group_status`
(
    `status`
),
    KEY `idx_product_group_custom_spec`
(
    `custom_spec_enabled`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='产品组信息表';

-- hk.product_group_specification：产品组规格表
CREATE TABLE IF NOT EXISTS `product_group_specification`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '产品组规格标识',
    `product_group_id`
    bigint
    NOT
    NULL
    COMMENT
    '产品组标识',
    `product_group_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组代码',
    `product_group_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产品组名称',
    `specification` varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规格名称',
    `specification_data` text COLLATE utf8mb4_unicode_ci COMMENT '规格数据',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_product_group_specification`
(
    `product_group_id`,
    `specification`
),
    KEY `idx_product_group_specification_group_id`
(
    `product_group_id`
),
    KEY `idx_product_group_specification_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='产品组规格表';

-- hk.production_line：产线信息表
CREATE TABLE IF NOT EXISTS `production_line`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '产线标识',
    `line_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产线编码',
    `line_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '产线名称',
    `org_id` bigint NOT NULL COMMENT '组织标识',
    `org_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织名称',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_production_line_code`
(
    `line_code`
),
    KEY `idx_production_line_org_id`
(
    `org_id`
),
    KEY `idx_production_line_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='产线信息表';

-- hk.tool：工具信息表
CREATE TABLE IF NOT EXISTS `tool`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '工具标识',
    `tool_code`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工具代码',
    `tool_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工具名称',
    `arrival_time` datetime NOT NULL COMMENT '到货时间',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_tool_code`
(
    `tool_code`
),
    KEY `idx_tool_name`
(
    `tool_name`
),
    KEY `idx_tool_arrival_time`
(
    `arrival_time`
),
    KEY `idx_tool_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='工具信息表';

-- hk.warehouse：仓库信息表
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
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库代码',
    `warehouse_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '仓库名称',
    `org_id` bigint NOT NULL COMMENT '组织标识',
    `org_code` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织代码',
    `org_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '组织名称',
    `warehouse_address` varchar
(
    255
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '仓库地址',
    `status` char
(
    1
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
    `create_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_warehouse_code`
(
    `warehouse_code`
),
    KEY `idx_warehouse_org_id`
(
    `org_id`
),
    KEY `idx_warehouse_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='仓库信息表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
