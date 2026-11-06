package com.hk.job.admin.scheduler.type;

import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.job.admin.scheduler.type.strategy.CronScheduleType;
import com.hk.job.admin.scheduler.type.strategy.FixRateScheduleType;
import com.hk.job.admin.scheduler.type.strategy.NoneScheduleType;
import com.hk.job.admin.util.I18nUtil;

/**
 * 任务调度类型枚举。
 *
 * @author hk
 * @date 2026-09-17 17:18:50
 */
public enum ScheduleTypeEnum implements BaseCodeEnum {

    /**
     * 不启用调度。
     */
    NONE("schedule_type_none", new NoneScheduleType()),

    /**
     * 使用 Cron 表达式调度。
     */
    CRON("schedule_type_cron", new CronScheduleType()),

    /**
     * 按固定秒数调度。
     */
    FIX_RATE("schedule_type_fix_rate", new FixRateScheduleType());

    /**
     * 国际化资源键。
     */
    private final String titleKey;

    /**
     * 调度实现。
     */
    private final ScheduleType scheduleType;

    /**
     * 创建调度类型。
     *
     * @param titleKey     国际化资源键
     * @param scheduleType 调度实现
     */
    ScheduleTypeEnum(String titleKey, ScheduleType scheduleType) {
        this.titleKey = titleKey;
        this.scheduleType = scheduleType;
    }

    /**
     * 根据编码匹配调度类型。
     *
     * @param name        调度类型编码
     * @param defaultItem 默认调度类型
     * @return 匹配的调度类型
     */
    public static ScheduleTypeEnum match(String name, ScheduleTypeEnum defaultItem) {
        for (ScheduleTypeEnum item : ScheduleTypeEnum.values()) {
            if (item.name().equals(name)) {
                return item;
            }
        }
        return defaultItem;
    }

    /**
     * 获取调度类型显示名称。
     *
     * @return 调度类型显示名称
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title == null ? name() : title;
    }

    /**
     * 获取调度实现。
     *
     * @return 调度实现
     */
    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    /**
     * 获取调度类型编码。
     *
     * @return 调度类型编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取调度类型显示名称。
     *
     * @return 调度类型显示名称
     */
    @Override
    public String getValue() {
        return getTitle();
    }

    /**
     * 获取枚举值类型。
     *
     * @return 字符串类型名称
     */
    @Override
    public String getValueType() {
        return "String";
    }

}
