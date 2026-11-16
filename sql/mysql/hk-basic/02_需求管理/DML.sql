-- hk-basic / 02_需求管理：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk-basic`;

-- 当前无预置数据；后续本功能的数据变更维护在此处。

-- 2026-11-04：补齐历史订单行号；原订单编码唯一，因此历史记录默认作为首行。
UPDATE `Sales_order` SET `order_line_no` = '1'
WHERE `order_line_no` IS NULL OR TRIM(`order_line_no`) = '';
