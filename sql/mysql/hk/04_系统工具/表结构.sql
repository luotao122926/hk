-- 04_系统工具最终表结构
-- 来源：MySQL 实际库 hk，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`hk`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- hk.sys_calculation_rule：计算规则表
CREATE TABLE IF NOT EXISTS `sys_calculation_rule`
(
    `rule_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '计算规则标识',
    `rule_code`
    varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规则编码',
    `rule_name` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '规则名称',
    `expression` varchar
(
    2000
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '计算表达式',
    `result_type` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '返回类型',
    `decimal_scale` tinyint unsigned DEFAULT NULL COMMENT '数字结果保留的小数位数',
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
    `rule_id`
),
    UNIQUE KEY `uk_calculation_rule_code`
(
    `rule_code`
),
    KEY `idx_calculation_rule_name`
(
    `rule_name`
),
    KEY `idx_calculation_rule_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='计算规则表';

-- hk.sys_calculation_rule_input：计算规则输入参数表
CREATE TABLE IF NOT EXISTS `sys_calculation_rule_input`
(
    `input_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '输入参数标识',
    `rule_id`
    bigint
    NOT
    NULL
    COMMENT
    '计算规则标识',
    `input_name`
    varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '表达式变量名',
    `input_label` varchar
(
    100
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '参数显示名称',
    `input_type` varchar
(
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '参数数据类型',
    `decimal_scale` tinyint unsigned DEFAULT NULL COMMENT '数字输入值保留的小数位数',
    `required_flag` tinyint
(
    1
) NOT NULL DEFAULT '0' COMMENT '是否必填',
    `default_value` varchar
(
    500
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '参数默认值',
    `order_num` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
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
    `rule_code` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '计算规则编码快照',
    `rule_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '计算规则名称快照',
    PRIMARY KEY
(
    `input_id`
),
    UNIQUE KEY `uk_calculation_rule_input_name`
(
    `rule_id`,
    `input_name`
),
    KEY `idx_calculation_rule_input_order`
(
    `rule_id`,
    `order_num`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='计算规则输入参数表';

-- hk.sys_config：参数配置表
CREATE TABLE IF NOT EXISTS `sys_config`
(
    `config_id`
    int
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '参数主键',
    `config_name`
    varchar
(
    100
) DEFAULT '' COMMENT '参数名称',
    `config_key` varchar
(
    100
) DEFAULT '' COMMENT '参数键名',
    `config_value` varchar
(
    500
) DEFAULT '' COMMENT '参数键值',
    `config_type` char
(
    1
) DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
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
    `config_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='参数配置表';

-- hk.sys_dict_data：字典数据表
CREATE TABLE IF NOT EXISTS `sys_dict_data`
(
    `dict_code`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '字典编码',
    `dict_sort`
    int
    DEFAULT
    '0'
    COMMENT
    '字典排序',
    `dict_label`
    varchar
(
    100
) DEFAULT '' COMMENT '字典标签',
    `dict_value` varchar
(
    100
) DEFAULT '' COMMENT '字典键值',
    `dict_type` varchar
(
    100
) DEFAULT '' COMMENT '字典类型',
    `css_class` varchar
(
    100
) DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
    `list_class` varchar
(
    100
) DEFAULT NULL COMMENT '表格回显样式',
    `is_default` char
(
    1
) DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
    `status` char
(
    1
) DEFAULT '0' COMMENT '状态（0正常 1停用）',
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
    `dict_type_id` bigint DEFAULT NULL COMMENT '字典类型标识快照',
    `dict_type_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '字典类型名称快照',
    PRIMARY KEY
(
    `dict_code`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=110 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='字典数据表';

-- hk.sys_dict_type：字典类型表
CREATE TABLE IF NOT EXISTS `sys_dict_type`
(
    `dict_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '字典主键',
    `dict_name`
    varchar
(
    100
) DEFAULT '' COMMENT '字典名称',
    `dict_type` varchar
(
    100
) DEFAULT '' COMMENT '字典类型',
    `status` char
(
    1
) DEFAULT '0' COMMENT '状态（0正常 1停用）',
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
    `dict_id`
),
    UNIQUE KEY `dict_type`
(
    `dict_type`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='字典类型表';

-- hk.sys_notice：通知公告表
CREATE TABLE IF NOT EXISTS `sys_notice`
(
    `notice_id`
    int
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '公告ID',
    `notice_title`
    varchar
(
    50
) NOT NULL COMMENT '公告标题',
    `notice_type` char
(
    1
) NOT NULL COMMENT '公告类型（1通知 2公告）',
    `notice_content` longblob COMMENT '公告内容',
    `status` char
(
    1
) DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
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
    255
) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `notice_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='通知公告表';

-- hk.sys_notice_read：公告已读记录表
CREATE TABLE IF NOT EXISTS `sys_notice_read`
(
    `read_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '已读主键',
    `notice_id`
    int
    NOT
    NULL
    COMMENT
    '公告id',
    `user_id`
    bigint
    NOT
    NULL
    COMMENT
    '用户id',
    `read_time`
    datetime
    NOT
    NULL
    COMMENT
    '阅读时间',
    `notice_title`
    varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '公告标题快照',
    `user_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户账号快照',
    `nick_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户名称快照',
    `create_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    255
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY
(
    `read_id`
),
    UNIQUE KEY `uk_user_notice`
(
    `user_id`,
    `notice_id`
) COMMENT '同一用户同一公告只记录一次'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='公告已读记录表';

-- hk.sys_user_favorite_page：用户页面收藏表
CREATE TABLE IF NOT EXISTS `sys_user_favorite_page`
(
    `favorite_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '收藏标识',
    `user_id`
    bigint
    NOT
    NULL
    COMMENT
    '用户标识',
    `system_id`
    bigint
    NOT
    NULL
    COMMENT
    '系统标识',
    `menu_id`
    bigint
    NOT
    NULL
    COMMENT
    '菜单标识',
    `page_id`
    bigint
    NOT
    NULL
    COMMENT
    '页面标识',
    `order_num`
    int
    NOT
    NULL
    DEFAULT
    '0'
    COMMENT
    '显示顺序',
    `create_by`
    varchar
(
    64
) DEFAULT NULL COMMENT '创建者',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar
(
    64
) DEFAULT NULL COMMENT '更新者',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    `user_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户账号快照',
    `nick_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户名称快照',
    `system_code` varchar
(
    64
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '系统编码快照',
    `system_name` varchar
(
    100
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '系统名称快照',
    `menu_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '菜单名称快照',
    `page_name` varchar
(
    50
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '页面名称快照',
    PRIMARY KEY
(
    `favorite_id`
),
    UNIQUE KEY `uk_user_favorite_page_context`
(
    `user_id`,
    `system_id`,
    `menu_id`,
    `page_id`
),
    KEY `idx_user_favorite_page_order`
(
    `user_id`,
    `order_num`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='用户页面收藏表';

-- hk.sys_user_preference：用户个性化配置表
CREATE TABLE IF NOT EXISTS `sys_user_preference`
(
    `preference_id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '配置标识',
    `user_id`
    bigint
    NOT
    NULL
    COMMENT
    '用户标识',
    `preference_key`
    varchar
(
    64
) NOT NULL COMMENT '配置键',
    `preference_value` text NOT NULL COMMENT '配置值',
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
    `remark` varchar
(
    500
) DEFAULT NULL COMMENT '备注',
    `user_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户账号快照',
    `nick_name` varchar
(
    30
) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户名称快照',
    PRIMARY KEY
(
    `preference_id`
),
    UNIQUE KEY `uk_user_preference`
(
    `user_id`,
    `preference_key`
),
    KEY `idx_user_preference_user`
(
    `user_id`
)
    ) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci COMMENT='用户个性化配置表';

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
