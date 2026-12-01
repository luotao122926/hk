-- hk / 11_需求管理：最终表结构。
-- 后续结构变更直接维护本文件；CREATE IF NOT EXISTS 不会升级已有表。
-- 需求模块表结构，与实际数据库同步。
USE
`hk`;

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
    CONSTRAINT `chk_customer_weight` CHECK (`customer_weight` BETWEEN 0 AND 100),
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
    `customer_grade`
),
    KEY `idx_customer_status`
(
    `status`
)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE =utf8mb4_unicode_ci COMMENT='客户信息表';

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

/*
2026-12-01：客户增加0至100整数权重，默认1。
仅适用于尚无customer_weight列的旧库；已有客户保留主键和数据，由数据库默认值填充1。
ALTER TABLE customer ADD COLUMN customer_weight int NOT NULL DEFAULT 1 COMMENT '客户权重，0至100的整数' AFTER customer_grade, ADD CONSTRAINT chk_customer_weight CHECK (customer_weight BETWEEN 0 AND 100);
*/
