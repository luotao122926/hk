DROP
DATABASE IF EXISTS `ry-seata`;

CREATE
DATABASE  `ry-seata` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

SET NAMES utf8mb4;
SET
FOREIGN_KEY_CHECKS = 0;

USE
`ry-seata`;

-- -------------------------------- storeMode 为 db 时使用的脚本 --------------------------------
-- 存储全局会话数据的表
CREATE TABLE IF NOT EXISTS `global_table`
(
    `xid`
    VARCHAR
(
    128
) NOT NULL,
    `transaction_id` BIGINT,
    `status` TINYINT NOT NULL,
    `application_id` VARCHAR
(
    32
),
    `transaction_service_group` VARCHAR
(
    32
),
    `transaction_name` VARCHAR
(
    128
),
    `timeout` INT,
    `begin_time` BIGINT,
    `application_data` VARCHAR
(
    2000
),
    `gmt_create` DATETIME,
    `gmt_modified` DATETIME,
    PRIMARY KEY
(
    `xid`
),
    KEY `idx_gmt_modified_status`
(
    `gmt_modified`,
    `status`
),
    KEY `idx_transaction_id`
(
    `transaction_id`
)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4;

-- 存储分支会话数据的表
CREATE TABLE IF NOT EXISTS `branch_table`
(
    `branch_id`
    BIGINT
    NOT
    NULL,
    `xid`
    VARCHAR
(
    128
) NOT NULL,
    `transaction_id` BIGINT,
    `resource_group_id` VARCHAR
(
    32
),
    `resource_id` VARCHAR
(
    256
),
    `branch_type` VARCHAR
(
    8
),
    `status` TINYINT,
    `client_id` VARCHAR
(
    64
),
    `application_data` VARCHAR
(
    2000
),
    `gmt_create` DATETIME
(
    6
),
    `gmt_modified` DATETIME
(
    6
),
    PRIMARY KEY
(
    `branch_id`
),
    KEY `idx_xid`
(
    `xid`
)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4;

-- 存储锁数据的表
CREATE TABLE IF NOT EXISTS `lock_table`
(
    `row_key`
    VARCHAR
(
    128
) NOT NULL,
    `xid` VARCHAR
(
    96
),
    `transaction_id` BIGINT,
    `branch_id` BIGINT NOT NULL,
    `resource_id` VARCHAR
(
    256
),
    `table_name` VARCHAR
(
    32
),
    `pk` VARCHAR
(
    36
),
    `gmt_create` DATETIME,
    `gmt_modified` DATETIME,
    PRIMARY KEY
(
    `row_key`
),
    KEY `idx_branch_id`
(
    `branch_id`
)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4;

-- AT 模式下必须在业务数据库中初始化此 SQL，Seata 服务端不需要执行。
CREATE TABLE IF NOT EXISTS `undo_log`
(
    `branch_id`
    BIGINT
(
    20
) NOT NULL COMMENT '分支事务标识',
    `xid` VARCHAR
(
    100
) NOT NULL COMMENT '全局事务标识',
    `context` VARCHAR
(
    128
) NOT NULL COMMENT 'undo_log 上下文，例如序列化方式',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息',
    `log_status` INT
(
    11
) NOT NULL COMMENT '0正常状态，1防御状态',
    `log_created` DATETIME
(
    6
) NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME
(
    6
) NOT NULL COMMENT '修改时间',
    UNIQUE KEY `ux_undo_log`
(
    `xid`,
    `branch_id`
)
    ) ENGINE = InnoDB
    AUTO_INCREMENT = 1
    DEFAULT CHARSET = utf8mb4 COMMENT ='AT transaction mode undo table';
