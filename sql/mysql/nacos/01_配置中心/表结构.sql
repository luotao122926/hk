-- 01_配置中心最终表结构
-- 来源：MySQL 实际库 nacos，快照日期 2026-10-16。
-- 仅用于空库初始化；IF NOT EXISTS 不会升级已存在的表结构。
SET NAMES utf8mb4;
USE
`nacos`;

SET
@HK_SCHEMA_OLD_FK_CHECKS = @@FOREIGN_KEY_CHECKS;
SET
FOREIGN_KEY_CHECKS = 0;

-- nacos.ai_resource：AI资源元数据表
CREATE TABLE IF NOT EXISTS `ai_resource`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'id',
    `gmt_create`
    datetime
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP
    COMMENT
    '创建时间',
    `gmt_modified`
    datetime
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP
    COMMENT
    '修改时间',
    `name`
    varchar
(
    256
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源名称',
    `type` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源类型',
    `c_desc` varchar
(
    2048
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '资源描述',
    `status` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '资源状态',
    `namespace_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '命名空间ID',
    `biz_tags` varchar
(
    1024
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务标签',
    `ext` longtext COLLATE utf8mb4_unicode_ci COMMENT '扩展信息(JSON)',
    `c_from` varchar
(
    256
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'local' COMMENT '来源标识(导入/同步来源)',
    `version_info` longtext COLLATE utf8mb4_unicode_ci COMMENT '版本信息(JSON)',
    `meta_version` bigint NOT NULL DEFAULT '1' COMMENT '元数据版本(乐观锁)',
    `scope` varchar
(
    16
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PRIVATE' COMMENT '可见性: PUBLIC/PRIVATE',
    `owner` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者用户名',
    `download_count` bigint NOT NULL DEFAULT '0' COMMENT '下载次数',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_ai_resource_ns_name_type`
(
    `namespace_id`,
    `name`,
    `type`,
    `c_from`
),
    KEY `idx_ai_resource_name`
(
    `name`
),
    KEY `idx_ai_resource_type`
(
    `type`
),
    KEY `idx_ai_resource_gmt_modified`
(
    `gmt_modified`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='AI资源元数据表';

-- nacos.ai_resource_version：AI资源版本表
CREATE TABLE IF NOT EXISTS `ai_resource_version`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'id',
    `gmt_create`
    datetime
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP
    COMMENT
    '创建时间',
    `gmt_modified`
    datetime
    NOT
    NULL
    DEFAULT
    CURRENT_TIMESTAMP
    COMMENT
    '修改时间',
    `type`
    varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源类型',
    `author` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '作者',
    `name` varchar
(
    256
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源名称',
    `c_desc` varchar
(
    2048
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '版本描述',
    `status` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '版本状态',
    `version` varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '版本号',
    `namespace_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '命名空间ID',
    `storage` longtext COLLATE utf8mb4_unicode_ci COMMENT '存储信息(JSON)',
    `publish_pipeline_info` longtext COLLATE utf8mb4_unicode_ci COMMENT '发布流水线信息(JSON)',
    `download_count` bigint NOT NULL DEFAULT '0' COMMENT '下载次数',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_ai_resource_ver_ns_name_type_ver`
(
    `namespace_id`,
    `name`,
    `type`,
    `version`
),
    KEY `idx_ai_resource_ver_name`
(
    `name`
),
    KEY `idx_ai_resource_ver_status`
(
    `status`
),
    KEY `idx_ai_resource_ver_gmt_modified`
(
    `gmt_modified`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='AI资源版本表';

-- nacos.config_info：config_info
CREATE TABLE IF NOT EXISTS `config_info`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'id',
    `data_id`
    varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'data_id',
    `group_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'group_id',
    `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'content',
    `md5` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'md5',
    `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `src_user` text COLLATE utf8mb4_unicode_ci COMMENT 'source user',
    `src_ip` varchar
(
    50
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'source ip',
    `app_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'app_name',
    `tenant_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '租户字段',
    `c_desc` varchar
(
    256
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'configuration description',
    `c_use` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'configuration usage',
    `effect` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '配置生效的描述',
    `type` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '配置的类型',
    `c_schema` text COLLATE utf8mb4_unicode_ci COMMENT '配置的模式',
    `encrypted_data_key` varchar
(
    1024
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '密钥',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_configinfo_datagrouptenant`
(
    `data_id`,
    `group_id`,
    `tenant_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='config_info';

-- nacos.config_info_gray：config_info_gray
CREATE TABLE IF NOT EXISTS `config_info_gray`
(
    `id`
    bigint
    unsigned
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'id',
    `data_id`
    varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'data_id',
    `group_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'group_id',
    `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'content',
    `md5` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'md5',
    `src_user` text COLLATE utf8mb4_unicode_ci COMMENT 'src_user',
    `src_ip` varchar
(
    100
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'src_ip',
    `gmt_create` datetime
(
    3
) NOT NULL DEFAULT CURRENT_TIMESTAMP
(
    3
) COMMENT 'gmt_create',
    `gmt_modified` datetime
(
    3
) NOT NULL DEFAULT CURRENT_TIMESTAMP
(
    3
) COMMENT 'gmt_modified',
    `app_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'app_name',
    `tenant_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT 'tenant_id',
    `gray_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'gray_name',
    `gray_rule` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'gray_rule',
    `encrypted_data_key` varchar
(
    256
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'encrypted_data_key',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_configinfogray_datagrouptenantgray`
(
    `data_id`,
    `group_id`,
    `tenant_id`,
    `gray_name`
),
    KEY `idx_dataid_gmt_modified`
(
    `data_id`,
    `gmt_modified`
),
    KEY `idx_gmt_modified`
(
    `gmt_modified`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='config_info_gray';

-- nacos.config_tags_relation：config_tag_relation
CREATE TABLE IF NOT EXISTS `config_tags_relation`
(
    `id`
    bigint
    NOT
    NULL
    COMMENT
    'id',
    `tag_name`
    varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'tag_name',
    `tag_type` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'tag_type',
    `data_id` varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'data_id',
    `group_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'group_id',
    `tenant_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT 'tenant_id',
    `nid` bigint NOT NULL AUTO_INCREMENT COMMENT 'nid, 自增长标识',
    PRIMARY KEY
(
    `nid`
),
    UNIQUE KEY `uk_configtagrelation_configidtag`
(
    `id`,
    `tag_name`,
    `tag_type`
),
    KEY `idx_tenant_id`
(
    `tenant_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='config_tag_relation';

-- nacos.group_capacity：集群、各Group容量信息表
CREATE TABLE IF NOT EXISTS `group_capacity`
(
    `id`
    bigint
    unsigned
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '主键ID',
    `group_id`
    varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Group ID，空字符表示整个集群',
    `quota` int unsigned NOT NULL DEFAULT '0' COMMENT '配额，0表示使用默认值',
    `usage` int unsigned NOT NULL DEFAULT '0' COMMENT '使用量',
    `max_size` int unsigned NOT NULL DEFAULT '0' COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
    `max_aggr_count` int unsigned NOT NULL DEFAULT '0' COMMENT '聚合子配置最大个数，，0表示使用默认值',
    `max_aggr_size` int unsigned NOT NULL DEFAULT '0' COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
    `max_history_count` int unsigned NOT NULL DEFAULT '0' COMMENT '最大变更历史数量',
    `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_group_id`
(
    `group_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='集群、各Group容量信息表';

-- nacos.his_config_info：多租户改造
CREATE TABLE IF NOT EXISTS `his_config_info`
(
    `id`
    bigint
    unsigned
    NOT
    NULL
    COMMENT
    'id',
    `nid`
    bigint
    unsigned
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'nid, 自增标识',
    `data_id`
    varchar
(
    255
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'data_id',
    `group_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'group_id',
    `app_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'app_name',
    `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'content',
    `md5` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'md5',
    `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `src_user` text COLLATE utf8mb4_unicode_ci COMMENT 'source user',
    `src_ip` varchar
(
    50
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'source ip',
    `op_type` char
(
    10
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'operation type',
    `tenant_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '租户字段',
    `encrypted_data_key` varchar
(
    1024
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '密钥',
    `publish_type` varchar
(
    50
) COLLATE utf8mb4_unicode_ci DEFAULT 'formal' COMMENT 'publish type gray or formal',
    `gray_name` varchar
(
    50
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'gray name',
    `ext_info` longtext COLLATE utf8mb4_unicode_ci COMMENT 'ext info',
    PRIMARY KEY
(
    `nid`
),
    KEY `idx_gmt_create`
(
    `gmt_create`
),
    KEY `idx_gmt_modified`
(
    `gmt_modified`
),
    KEY `idx_did`
(
    `data_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='多租户改造';

-- nacos.permissions：
CREATE TABLE IF NOT EXISTS `permissions`
(
    `role`
    varchar
(
    50
) NOT NULL COMMENT 'role',
    `resource` varchar
(
    128
) NOT NULL COMMENT 'resource',
    `action` varchar
(
    8
) NOT NULL COMMENT 'action',
    UNIQUE KEY `uk_role_permission`
(
    `role`,
    `resource`,
    `action`
) USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

-- nacos.pipeline_execution：AI资源发布审核Pipeline执行记录
CREATE TABLE IF NOT EXISTS `pipeline_execution`
(
    `execution_id`
    varchar
(
    64
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '执行ID',
    `resource_type` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源类型',
    `resource_name` varchar
(
    256
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资源名称',
    `namespace_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '命名空间ID',
    `version` varchar
(
    64
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '版本',
    `status` varchar
(
    32
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '执行状态',
    `pipeline` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'pipeline节点结果JSON',
    `create_time` bigint NOT NULL COMMENT '创建时间',
    `update_time` bigint NOT NULL COMMENT '修改时间',
    PRIMARY KEY
(
    `execution_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='AI资源发布审核Pipeline执行记录';

-- nacos.roles：
CREATE TABLE IF NOT EXISTS `roles`
(
    `username`
    varchar
(
    50
) NOT NULL COMMENT 'username',
    `role` varchar
(
    50
) NOT NULL COMMENT 'role',
    UNIQUE KEY `idx_user_role`
(
    `username`,
    `role`
) USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

-- nacos.tenant_capacity：租户容量信息表
CREATE TABLE IF NOT EXISTS `tenant_capacity`
(
    `id`
    bigint
    unsigned
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    '主键ID',
    `tenant_id`
    varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT 'Tenant ID',
    `quota` int unsigned NOT NULL DEFAULT '0' COMMENT '配额，0表示使用默认值',
    `usage` int unsigned NOT NULL DEFAULT '0' COMMENT '使用量',
    `max_size` int unsigned NOT NULL DEFAULT '0' COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
    `max_aggr_count` int unsigned NOT NULL DEFAULT '0' COMMENT '聚合子配置最大个数',
    `max_aggr_size` int unsigned NOT NULL DEFAULT '0' COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
    `max_history_count` int unsigned NOT NULL DEFAULT '0' COMMENT '最大变更历史数量',
    `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_tenant_id`
(
    `tenant_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='租户容量信息表';

-- nacos.tenant_info：tenant_info
CREATE TABLE IF NOT EXISTS `tenant_info`
(
    `id`
    bigint
    NOT
    NULL
    AUTO_INCREMENT
    COMMENT
    'id',
    `kp`
    varchar
(
    128
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'kp',
    `tenant_id` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT 'tenant_id',
    `tenant_name` varchar
(
    128
) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT 'tenant_name',
    `tenant_desc` varchar
(
    256
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'tenant_desc',
    `create_source` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'create_source',
    `gmt_create` bigint NOT NULL COMMENT '创建时间',
    `gmt_modified` bigint NOT NULL COMMENT '修改时间',
    PRIMARY KEY
(
    `id`
),
    UNIQUE KEY `uk_tenant_info_kptenantid`
(
    `kp`,
    `tenant_id`
),
    KEY `idx_tenant_id`
(
    `tenant_id`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='tenant_info';

-- nacos.users：
CREATE TABLE IF NOT EXISTS `users`
(
    `username`
    varchar
(
    50
) NOT NULL COMMENT 'username',
    `password` varchar
(
    500
) NOT NULL COMMENT 'password',
    `enabled` tinyint
(
    1
) NOT NULL COMMENT 'enabled',
    PRIMARY KEY
(
    `username`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_0900_ai_ci;

SET
FOREIGN_KEY_CHECKS = @HK_SCHEMA_OLD_FK_CHECKS;
