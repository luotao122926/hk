-- 03_角色与数据权限最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_data_scope：角色数据权限主表
CREATE TABLE IF NOT EXISTS `sys_data_scope`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '数据权限标识',
    `role_id`
    bigint
    NOT
    NULL
    COMMENT
    '角色标识',
    `scope_name`
    varchar
(
    100
) NOT NULL COMMENT '权限名称',
    `data_scope` char
(
    1
) NOT NULL DEFAULT '1' COMMENT '数据范围（1全部 2自定义部门 3本部门 4本部门及下级 5仅本人）',
    `dept_ids` text COMMENT '自定义部门标识 JSON 数组',
    `include_children` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '自定义部门是否包含下级',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `role_key` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '角色权限编码快照',
    `role_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '角色名称快照',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_data_scope_role_status`
(
    `role_id`,
    `status`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='角色数据权限主表';

-- hk.sys_data_scope_column：数据权限页面列条件表
CREATE TABLE IF NOT EXISTS `sys_data_scope_column`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '条件标识',
    `data_scope_id`
    bigint
    NOT
    NULL
    COMMENT
    '数据权限主表标识',
    `page_id`
    bigint
    NOT
    NULL
    COMMENT
    '页面标识',
    `page_name`
    varchar
(
    200
) NOT NULL COMMENT '页面名称快照',
    `column_id` bigint NOT NULL COMMENT '列标识',
    `column_label` varchar
(
    200
) NOT NULL COMMENT '列名称快照',
    `field_code` varchar
(
    128
) NOT NULL COMMENT '后端字段编码',
    `data_type` varchar
(
    32
) DEFAULT NULL COMMENT '字段数据类型快照',
    `data_source` text COMMENT '字段数据来源快照',
    `operator` varchar
(
    32
) NOT NULL COMMENT '过滤运算符',
    `value_type` varchar
(
    32
) DEFAULT NULL COMMENT '条件值类型',
    `value_content` text COMMENT '条件值 JSON 内容',
    `value_labels` text COMMENT '条件标签 JSON 内容',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '条件排序号',
    `status` char
(
    1
) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1停用）',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    `create_by` varchar
(
    64
) DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `scope_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '数据权限规则名称快照',
    PRIMARY KEY
(
    `id`
),
    KEY `idx_data_scope_column_scope`
(
    `data_scope_id`
),
    KEY `idx_data_scope_column_page`
(
    `page_id`
),
    KEY `idx_data_scope_column_column`
(
    `column_id`
),
    CONSTRAINT `fk_data_scope_column_scope` FOREIGN KEY
(
    `data_scope_id`
) REFERENCES `sys_data_scope`
(
    `id`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='数据权限页面列条件表';

-- hk.sys_role_btn：role page button display permission
CREATE TABLE IF NOT EXISTS `sys_role_btn`
(
    `role_id`
    bigint
    NOT
    NULL,
    `system_id`
    bigint
    NOT
    NULL,
    `menu_id`
    bigint
    NOT
    NULL,
    `page_id`
    bigint
    NOT
    NULL,
    `btn_id`
    bigint
    NOT
    NULL,
    PRIMARY
    KEY
(
    `role_id`,
    `system_id`,
    `menu_id`,
    `page_id`,
    `btn_id`
),
    KEY `idx_sys_role_btn_scope`
(
    `system_id`,
    `menu_id`,
    `page_id`,
    `btn_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='role page button display permission';

-- hk.sys_role_column：role page column display permission
CREATE TABLE IF NOT EXISTS `sys_role_column`
(
    `role_id`
    bigint
    NOT
    NULL
    COMMENT
    'role id',
    `system_id`
    bigint
    NOT
    NULL
    COMMENT
    'system id',
    `menu_id`
    bigint
    NOT
    NULL
    COMMENT
    'menu id',
    `page_id`
    bigint
    NOT
    NULL
    COMMENT
    'page id',
    `column_id`
    bigint
    NOT
    NULL
    COMMENT
    'column id',
    PRIMARY
    KEY
(
    `role_id`,
    `system_id`,
    `menu_id`,
    `page_id`,
    `column_id`
),
    KEY `idx_sys_role_column_scope`
(
    `system_id`,
    `menu_id`,
    `page_id`,
    `column_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='role page column display permission';

-- hk.sys_role_dept：角色和部门关联表
CREATE TABLE IF NOT EXISTS `sys_role_dept`
(
    `role_id`
    bigint
    NOT
    NULL
    COMMENT
    '角色ID',
    `dept_id`
    bigint
    NOT
    NULL
    COMMENT
    '部门ID',
    PRIMARY
    KEY
(
    `role_id`,
    `dept_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='角色和部门关联表';

-- hk.sys_role_menu：role system menu permission
CREATE TABLE IF NOT EXISTS `sys_role_menu`
(
    `role_id`
    bigint
    NOT
    NULL,
    `system_id`
    bigint
    NOT
    NULL,
    `menu_id`
    bigint
    NOT
    NULL,
    PRIMARY
    KEY
(
    `role_id`,
    `system_id`,
    `menu_id`
),
    KEY `idx_sys_role_menu_system_menu`
(
    `system_id`,
    `menu_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='role system menu permission';

-- hk.sys_role_page：role system menu page permission
CREATE TABLE IF NOT EXISTS `sys_role_page`
(
    `role_id`
    bigint
    NOT
    NULL,
    `system_id`
    bigint
    NOT
    NULL,
    `menu_id`
    bigint
    NOT
    NULL,
    `page_id`
    bigint
    NOT
    NULL,
    PRIMARY
    KEY
(
    `role_id`,
    `system_id`,
    `menu_id`,
    `page_id`
),
    KEY `idx_sys_role_page_scope`
(
    `system_id`,
    `menu_id`,
    `page_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='role system menu page permission';

-- hk.sys_role_system：角色和系统关联表
CREATE TABLE IF NOT EXISTS `sys_role_system`
(
    `role_id`
    bigint
    NOT
    NULL
    COMMENT
    '角色ID',
    `system_id`
    bigint
    NOT
    NULL
    COMMENT
    '系统ID',
    PRIMARY
    KEY
(
    `role_id`,
    `system_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='角色和系统关联表';

-- hk.sys_role_tenant：角色和租户关联表
CREATE TABLE IF NOT EXISTS `sys_role_tenant`
(
    `role_id`
    bigint
    NOT
    NULL
    COMMENT
    '角色ID',
    `tenant_id`
    bigint
    NOT
    NULL
    COMMENT
    '租户ID',
    PRIMARY
    KEY
(
    `role_id`,
    `tenant_id`
),
    KEY `idx_sys_role_tenant_tenant`
(
    `tenant_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='角色和租户关联表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
