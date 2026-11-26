-- hk / 02_页面与资源：最终表结构。
-- 后续结构变更直接维护本文件；CREATE IF NOT EXISTS 不会升级已有表。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_btn：按钮权限表
CREATE TABLE IF NOT EXISTS `sys_btn`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '按钮ID',
    `page_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '页面ID',
    `btn_name`
    varchar
(
    50
) NOT NULL COMMENT '按钮名称',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '按钮状态（0正常 1停用）',
    `create_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    `page_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '页面名称快照',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_sys_btn_page`
(
    `page_id`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=2336 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='按钮权限表';

-- hk.sys_column：页面列定义表
CREATE TABLE IF NOT EXISTS `sys_column`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '列ID',
    `page_id`
    bigint
    DEFAULT
    NULL
    COMMENT
    '页面ID',
    `parent_id`
    bigint
    NOT
    NULL
    DEFAULT
    '0'
    COMMENT
    '父列节点标识，顶层节点为0',
    `column_code`
    varchar
(
    64
) NOT NULL COMMENT '列编码',
    `column_name` varchar
(
    100
) NOT NULL COMMENT '列名称',
    `data_type` varchar
(
    20
) NOT NULL DEFAULT 'STRING' COMMENT '数据类型：STRING字符串、NUMBER数字、ENUM枚举、BOOLEAN布尔、DATE日期、DATETIME日期时间',
    `data_source` varchar
(
    255
) DEFAULT NULL COMMENT '枚举数据来源，对应枚举对象完整标识',
    `data_source_params` text COMMENT 'API鏁版嵁鏉ユ簮鍙傛暟閰嶇疆',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '列状态（0正常 1停用）',
    `create_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    `page_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '页面名称快照',
    `parent_column_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '上级列编码快照',
    `parent_column_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '上级列名称快照',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_sys_column_page_code`
(
    `page_id`,
    `column_code`
),
    KEY `idx_sys_column_page`
(
    `page_id`
),
    KEY `idx_sys_column_page_parent`
(
    `page_id`,
    `parent_id`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=1252 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='页面列定义表';

-- hk.sys_menu：菜单权限表
CREATE TABLE IF NOT EXISTS `sys_menu`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '菜单ID',
    `menu_name`
    varchar
(
    50
) NOT NULL COMMENT '菜单名称',
    `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
    `order_num` int DEFAULT '0' COMMENT '显示顺序',
    `path` varchar
(
    200
) DEFAULT '' COMMENT '路由地址',
    `is_frame` int DEFAULT '1' COMMENT '是否为外链（0是 1否）',
    `is_cache` int DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
    `visible` char
(
    1
) DEFAULT '0' COMMENT '菜单状态（0显示 1隐藏）',
    `status` char
(
    1
) DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    `perms` varchar
(
    100
) DEFAULT NULL COMMENT '权限标识',
    `icon` varchar
(
    100
) DEFAULT '#' COMMENT '菜单图标',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    `parent_menu_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '上级菜单名称快照',
    PRIMARY KEY
(
    `id`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=2087 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='菜单权限表';

-- hk.sys_menu_page：菜单和页面关联表
CREATE TABLE IF NOT EXISTS `sys_menu_page`
(
    `menu_id`
    bigint
    NOT
    NULL
    COMMENT
    '菜单ID',
    `page_id`
    bigint
    NOT
    NULL
    COMMENT
    '页面ID',
    PRIMARY
    KEY
(
    `menu_id`,
    `page_id`
),
    KEY `idx_sys_menu_page_page`
(
    `page_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='菜单和页面关联表';

-- hk.sys_page：页面信息表
-- 2026-11-26：既有库先执行以下三个字段的 ADD COLUMN（已存在时跳过），再执行 DML 拼音回填。
-- ALTER TABLE sys_page ADD COLUMN search_pinyin varchar(600) DEFAULT NULL COMMENT '页面名称完整拼音';
-- ALTER TABLE sys_page ADD COLUMN search_initials varchar(200) DEFAULT NULL COMMENT '页面名称拼音首字母';
-- ALTER TABLE sys_page ADD COLUMN search_aliases varchar(1000) DEFAULT NULL COMMENT '自定义搜索别名';
CREATE TABLE IF NOT EXISTS `sys_page`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '页面ID',
    `parent_id`
    bigint
    NOT
    NULL
    DEFAULT
    '0'
    COMMENT
    '父页面ID',
    `page_name`
    varchar
(
    50
) NOT NULL COMMENT '页面名称',
    `search_pinyin` varchar(600) DEFAULT NULL COMMENT '页面名称完整拼音',
    `search_initials` varchar(200) DEFAULT NULL COMMENT '页面名称拼音首字母',
    `search_aliases` varchar(1000) DEFAULT NULL COMMENT '自定义搜索别名',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
    `path` varchar
(
    200
) NOT NULL DEFAULT '' COMMENT '路由地址',
    `component` varchar
(
    255
) DEFAULT NULL COMMENT '组件路径',
    `query` varchar
(
    255
) DEFAULT NULL COMMENT '路由参数',
    `route_name` varchar
(
    50
) NOT NULL DEFAULT '' COMMENT '路由名称',
    `is_frame` int NOT NULL DEFAULT '1' COMMENT '是否外链（0是 1否）',
    `is_cache` int NOT NULL DEFAULT '0' COMMENT '是否缓存（0缓存 1不缓存）',
    `visible` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '显示状态（0显示 1隐藏）',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '页面状态（0正常 1停用）',
    `perms` varchar
(
    100
) DEFAULT NULL COMMENT '权限标识',
    `icon` varchar
(
    100
) NOT NULL DEFAULT '#' COMMENT '页面图标',
    `create_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT '' COMMENT '备注',
    `parent_page_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '上级页面名称快照',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_sys_page_parent`
(
    `parent_id`
),
    KEY `idx_sys_page_status`
(
    `status`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=2118 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='页面信息表';

-- hk.sys_system：系统信息表
CREATE TABLE IF NOT EXISTS `sys_system`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '系统ID',
    `system_code`
    varchar
(
    64
) NOT NULL COMMENT '系统编码',
    `system_name` varchar
(
    100
) NOT NULL COMMENT '系统名称',
    `system_type` char
(
    1
) NOT NULL DEFAULT '1' COMMENT 'system type (0 system management, 1 business platform)',
    `icon` varchar
(
    100
) DEFAULT '' COMMENT '系统图标',
    `path` varchar
(
    255
) DEFAULT '' COMMENT '路由路径',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '系统状态（0正常 1停用）',
    `create_by` varchar
(
    64
) DEFAULT '' COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT '' COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_sys_system_code`
(
    `system_code`
),
    UNIQUE KEY `uk_sys_system_name`
(
    `system_name`
),
    KEY `idx_sys_system_type_status_order`
(
    `system_type`,
    `status`,
    `order_num`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='系统信息表';

-- hk.sys_system_menu：系统和菜单关联表
CREATE TABLE IF NOT EXISTS `sys_system_menu`
(
    `system_id`
    bigint
    NOT
    NULL
    COMMENT
    '系统ID',
    `menu_id`
    bigint
    NOT
    NULL
    COMMENT
    '菜单ID',
    PRIMARY
    KEY
(
    `system_id`,
    `menu_id`
),
    KEY `idx_sys_system_menu_menu`
(
    `menu_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='系统和菜单关联表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
