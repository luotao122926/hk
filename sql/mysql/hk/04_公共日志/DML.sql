-- hk / 04_公共日志：初始化数据与历史数据修正。
-- 后续数据变更直接追加带日期的幂等区段；不新增日期 SQL 文件。
SET NAMES utf8mb4;
USE `hk`;

-- 不预置业务日志；后续历史数据修正维护在此处。

-- 2026-11-02：规范登录日志基础审计字段，仅补齐历史空值，保留已有人员和时间。
UPDATE sys_logininfor
SET create_by = COALESCE(NULLIF(create_by, ''), NULLIF(user_name, ''), 'system'),
    create_time = COALESCE(create_time, access_time, update_time),
    update_by = COALESCE(NULLIF(update_by, ''), NULLIF(create_by, ''), NULLIF(user_name, ''), 'system'),
    update_time = COALESCE(update_time, create_time, access_time)
WHERE create_by IS NULL OR create_by = '' OR create_time IS NULL
   OR update_by IS NULL OR update_by = '' OR update_time IS NULL;
