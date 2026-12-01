-- hk-basic / 02_需求管理：最终表结构。
-- 后续结构变更直接维护本文件；CREATE IF NOT EXISTS 不会升级已有表。
-- 需求模块表结构，与实际数据库同步。
USE
`hk-basic`;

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
    20
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户编码',
    `customer_name` varchar
(
    50
) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户名称',
    `customer_grade` varchar
(
    10
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户等级',
    `customer_weight` int NOT NULL DEFAULT 1 COMMENT '客户权重，0至100的整数',
    `contact_phone` varchar
(
    32
) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '联系方式，支持区号和手机号',
    `address` varchar
(
    500
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户地址',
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
    CONSTRAINT `chk_customer_weight` CHECK (`customer_weight` BETWEEN 0 AND 100),
    PRIMARY KEY
(
    `id`
)
                                                     USING BTREE,
    UNIQUE KEY `uk_customer_code`
(
    `customer_code`
)
                                                     USING BTREE,
    KEY `idx_customer_name`
(
    `customer_name`
)
                                                     USING BTREE,
    KEY `idx_customer_level`
(
    `customer_grade`
)
                                                     USING BTREE,
    KEY `idx_customer_status`
(
    `status`
)
                                                     USING BTREE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci ROW_FORMAT= DYNAMIC COMMENT='客户信息表';

CREATE TABLE `Sales_order`
(
    `id`                   bigint                                 NOT NULL AUTO_INCREMENT COMMENT '客户订单行标识',
    `order_code`           varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单编码',
    `order_line_no`        varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单行号',
    `customer_id`          bigint                                          DEFAULT NULL COMMENT '客户标识',
    `customer_code`        varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户编码',
    `customer_name`        varchar(50) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '客户名称',
    `plan_unit_id`         bigint                                 NOT NULL COMMENT '计划单元标识',
    `order_qty`            decimal(20, 4)                         NOT NULL COMMENT '订单数量',
    `delivery_date`        date                                   NOT NULL COMMENT '交付日期',
    `priority`             int                                             DEFAULT NULL COMMENT '优先级',
    `accept_early_flag`    tinyint(1) DEFAULT NULL COMMENT '是否接受提前',
    `early_tolerance_days` int                                             DEFAULT NULL COMMENT '提前交付时长',
    `late_tolerance_days`  int                                             DEFAULT NULL COMMENT '延迟交付时长',
    `delay_cost_rate`      decimal(9, 4)                                   DEFAULT NULL COMMENT '延迟成本率',
    `customer_order_no`    varchar(30) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '客户订单号',
    `status`               char(1) COLLATE utf8mb4_unicode_ci     NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by`            varchar(64) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '创建人',
    `create_time`          datetime                                        DEFAULT NULL COMMENT '创建时间',
    `update_by`            varchar(64) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '更新人',
    `update_time`          datetime                                        DEFAULT NULL COMMENT '更新时间',
    `remark`               varchar(500) COLLATE utf8mb4_unicode_ci         DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sales_order_code_line` (`order_code`,`order_line_no`),
    KEY                    `idx_sales_order_customer` (`customer_id`),
    KEY                    `idx_sales_order_plan_delivery` (`plan_unit_id`,`delivery_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户订单行';

-- 2026-11-09：订单行执行当前态，所属持久化服务为 mps；20261109 收编，待评审。
-- 与来源业务表使用相同的 bigint ID；计划单元没有独立编码、名称，快照其物料及地点信息。
CREATE TABLE IF NOT EXISTS `order_execution`
(
    `id`                     bigint NOT NULL COMMENT '订单行执行标识，系统分配默认id',
    `order_line_id` bigint NOT NULL COMMENT '客户订单行标识，引用Sales_order.id',
    `order_code`             varchar(20) NOT NULL COMMENT '来源订单编码快照',
    `order_line_no`          varchar(20) NOT NULL COMMENT '来源订单行号快照',
    `plan_unit_id`           bigint DEFAULT NULL COMMENT '计划单元标识，引用plan_unit.id，可空',
    `item_code`              varchar(20) DEFAULT NULL COMMENT '计划单元物料编码快照',
    `item_name`              varchar(100) DEFAULT NULL COMMENT '计划单元物料名称快照',
    `plan_location_code`     varchar(20) DEFAULT NULL COMMENT '计划单元计划地点编码快照',
    `plan_location_name`     varchar(100) DEFAULT NULL COMMENT '计划单元计划地点名称快照',
    `actual_completed_qty`   decimal(20, 0) NOT NULL DEFAULT 0 COMMENT '累计实际完成数量，非负整数，非计划量',
    `actual_start_date`      date DEFAULT NULL COMMENT '首次实际开工日期',
    `expected_finish_date`   date NOT NULL COMMENT '滚动预计完工日期，非订单需求日期',
    `actual_finish_date`     date DEFAULT NULL COMMENT '实际完工日期',
    `status`                 varchar(20) NOT NULL DEFAULT 'NOT_STARTED' COMMENT '执行状态：NOT_STARTED未开工、IN_PRODUCTION生产中、PARTIALLY_COMPLETED部分完工、COMPLETED已完工、PAUSED已暂停、CANCELLED已取消',
    `data_source`            varchar(20) NOT NULL DEFAULT 'MANUAL' COMMENT '数据来源：CUSTOMER_INTERFACE客户接口、MANUAL手工',
    `create_by`              varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time`            datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`              varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time`            datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`                 varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_execution_line` (`order_line_id`),
    KEY `idx_order_execution_order` (`order_code`, `order_line_no`),
    KEY `idx_order_execution_plan_finish` (`plan_unit_id`, `expected_finish_date`),
    KEY `idx_order_execution_status_finish` (`status`, `expected_finish_date`),
    CONSTRAINT `fk_order_execution_line` FOREIGN KEY (`order_line_id`) REFERENCES `Sales_order` (`id`),
    CONSTRAINT `fk_order_execution_plan_unit` FOREIGN KEY (`plan_unit_id`) REFERENCES `plan_unit` (`id`),
    CONSTRAINT `ck_order_execution_qty` CHECK (`actual_completed_qty` >= 0),
    CONSTRAINT `ck_order_execution_status` CHECK (`status` IN ('NOT_STARTED', 'IN_PRODUCTION', 'PARTIALLY_COMPLETED', 'COMPLETED', 'PAUSED', 'CANCELLED')),
    CONSTRAINT `ck_order_execution_source` CHECK (`data_source` IN ('CUSTOMER_INTERFACE', 'MANUAL'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单行执行当前态；20261109收编，待评审';

CREATE TABLE `demand`
(
    `id`                bigint                                 NOT NULL AUTO_INCREMENT COMMENT '其他需求标识',
    `demand_row_id`     varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '需求行编号',
    `plan_unit_id`      bigint                                 NOT NULL COMMENT '计划单元标识',
    `demand_version`    varchar(20) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '需求版本',
    `demand_start_date` date                                   NOT NULL COMMENT '需求开始时间',
    `demand_end_date`   date                                   NOT NULL COMMENT '需求完成时间',
    `demand_qty`        decimal(20, 4)                         NOT NULL COMMENT '需求数量',
    `customer_ref`      varchar(2) COLLATE utf8mb4_unicode_ci           DEFAULT NULL COMMENT '客户信息',
    `priority`          int                                             DEFAULT NULL COMMENT '优先级',
    `status`            char(1) COLLATE utf8mb4_unicode_ci     NOT NULL DEFAULT '0' COMMENT '数据状态',
    `create_by`         varchar(64) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '创建人',
    `create_time`       datetime                                        DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64) COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '更新人',
    `update_time`       datetime                                        DEFAULT NULL COMMENT '更新时间',
    `remark`            varchar(500) COLLATE utf8mb4_unicode_ci         DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_demand_demand_row_id` (`demand_row_id`),
    KEY                 `idx_demand_plan_version` (`plan_unit_id`,`demand_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='其他需求';

-- 2026-11-09：已有订单行执行表的关联字段更名（仅旧库手工执行，不纳入空库初始化）。
-- 前置条件：order_execution 存在 customer_order_line_id，且不存在 order_line_id。
-- ALTER TABLE `order_execution` RENAME COLUMN `customer_order_line_id` TO `order_line_id`;

-- 2026-11-09：执行更新时间沿用默认 update_time，不再维护独立状态更新时间。
-- 仅在旧表仍存在 status_update_time 时手动执行，初始化不执行以下迁移。
-- UPDATE `order_execution` SET `update_time` = COALESCE(`status_update_time`, `create_time`) WHERE `update_time` IS NULL;
-- ALTER TABLE `order_execution` DROP COLUMN `status_update_time`;
-- MySQL 8.0 自动同步该字段的唯一索引和外键列引用，保留原关联值。

-- 2026-11-09：删除订单行执行当前工序字段；仅在旧表仍有该列时手动执行。
-- ALTER TABLE `order_execution` DROP COLUMN `current_stage`;

-- 2026-11-24：MPS 模具工装主数据。
CREATE TABLE IF NOT EXISTS `tool` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '默认主键',
  `tool_type` varchar(20) NOT NULL COMMENT '类型：MOLD模具、FIXTURE工装',
  `tool_code` varchar(20) NOT NULL COMMENT '编码',
  `tool_name` varchar(100) NOT NULL COMMENT '名称',
  `available_qty` int NOT NULL COMMENT '可用数量',
  `production_ratio` decimal(20,6) DEFAULT NULL COMMENT '投产比，可空',
  `status` char(1) NOT NULL DEFAULT '0' COMMENT '启停状态',
  `create_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tool_code` (`tool_code`),
  CONSTRAINT `chk_tool_type` CHECK (`tool_type` IN ('MOLD','FIXTURE')),
  CONSTRAINT `chk_tool_qty` CHECK (`available_qty` >= 0),
  CONSTRAINT `chk_tool_ratio` CHECK (`production_ratio` IS NULL OR `production_ratio` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模具工装';

-- 2026-11-25：已有 tooling 环境的手工迁移参考（非初始化执行语句）。
-- 前置条件：确认 tool 为已停用旧表且无业务数据，tool_legacy_20261125 不存在。
-- RENAME TABLE tool TO tool_legacy_20261125, tooling TO tool;
-- ALTER TABLE tool DROP CHECK chk_tooling_type, DROP CHECK chk_tooling_qty, DROP CHECK chk_tooling_ratio;
-- ALTER TABLE tool RENAME COLUMN tooling_type TO tool_type, RENAME COLUMN tooling_code TO tool_code, RENAME COLUMN tooling_name TO tool_name, RENAME INDEX uk_tooling_code TO uk_tool_code;
-- ALTER TABLE tool ADD CONSTRAINT chk_tool_type CHECK (tool_type IN ('MOLD','FIXTURE')),
--   ADD CONSTRAINT chk_tool_qty CHECK (available_qty >= 0),
--   ADD CONSTRAINT chk_tool_ratio CHECK (production_ratio IS NULL OR production_ratio > 0);

/*
2026-12-01：客户增加0至100整数权重，默认1。
仅适用于尚无customer_weight列的旧库；已有客户保留主键和数据，由数据库默认值填充1。
ALTER TABLE customer ADD COLUMN customer_weight int NOT NULL DEFAULT 1 COMMENT '客户权重，0至100的整数' AFTER customer_grade, ADD CONSTRAINT chk_customer_weight CHECK (customer_weight BETWEEN 0 AND 100);
*/
