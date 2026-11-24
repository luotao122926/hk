package com.hk.basicdata.calendar.domain.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import com.hk.common.core.validation.EnumValue;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;

/**
 * 异常日历请求及查询对象。
 *
 * @author hk
 * @date 2026-11-11 12:30:00
 */
@Getter
@Setter
public class ExceptionCalendarDTO extends BaseQueryDTO {

    /**
     * 规则编码。
     */
    @NotBlank(message = "规则编码不能为空")
    @Size(max = 20, message = "规则编码不能超过20个字符")
    private String ruleCode;

    /**
     * 规则名称。
     */
    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称不能超过100个字符")
    private String ruleName;

    /**
     * 对象类型。
     */
    @NotBlank(message = "对象类型不能为空")
    @EnumValue(value = CalendarObjectType.class, useCode = true, message = "对象类型不合法")
    private String objectType;

    /**
     * 对象标识，英文逗号分隔的对象 ID，* 表示该类型全部对象。
     */
    @NotBlank(message = "对象标识不能为空")
    @Size(max = 2000, message = "对象标识列表不能超过2000个字符")
    private String objectId;

    /**
     * 英文逗号分隔的对象编码，与对象标识顺序一致。
     */
    @NotBlank(message = "对象编码不能为空")
    @Size(max = 2000, message = "对象编码列表不能超过2000个字符")
    private String objectCode;

    /**
     * 英文逗号分隔的对象名称，与对象标识顺序一致。
     */
    @Size(max = 10000, message = "对象名称列表不能超过10000个字符")
    private String objectName;

    /**
     * 日期模式。
     */
    @NotNull(message = "日期模式不能为空")
    private ExceptionCalendarRecurrenceType recurrenceType;

    /**
     * 指定日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specificDate;

    /**
     * 星期几。
     */
    @Min(value = 1, message = "星期范围为1至7")
    @Max(value = 7, message = "星期范围为1至7")
    private Integer weekDay;

    /**
     * 每月几号。
     */
    @Min(value = 1, message = "月内日期范围为1至31")
    @Max(value = 31, message = "月内日期范围为1至31")
    private Integer monthDay;

    /**
     * 生效开始日期。
     */
    @NotNull(message = "生效开始日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效结束日期。
     */
    @NotNull(message = "生效结束日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 异常时间段。
     */
    @NotBlank(message = "异常时间段不能为空")
    @Size(max = 2000, message = "异常时间段不能超过2000个字符")
    private String timeRanges;

    /**
     * 指定日期查询起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specificDateStart;

    /**
     * 指定日期查询止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specificDateEnd;

    /**
     * 生效开始日期查询起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromStart;

    /**
     * 生效开始日期查询止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromEnd;

    /**
     * 生效结束日期查询起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToStart;

    /**
     * 生效结束日期查询止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToEnd;

    /**
     * 匹配异常的目标日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate matchDate;

    /**
     * 验证日期模式的必要条件及字段互斥。
     *
     * @return 规则条件是否合法
     */
    @AssertTrue(message = "日期模式条件不合法：指定日期、星期、月内日期必须按模式互斥填写")
    public boolean isRecurrenceValid() {
        if (recurrenceType == null) return true;
        return switch (recurrenceType) {
            case ONCE -> specificDate != null && weekDay == null && monthDay == null;
            case WEEKLY -> specificDate == null && weekDay != null && monthDay == null;
            case MONTHLY -> specificDate == null && weekDay == null && monthDay != null;
        };
    }

    /**
     * 校验生效日期先后顺序，空值由字段必填约束处理，允许同一天生效和结束。
     *
     * @return 生效结束日期是否不早于开始日期
     */
    @AssertTrue(message = "生效结束日期不能早于生效开始日期")
    public boolean isEffectiveRangeValid() {
        return effectiveFrom == null || effectiveTo == null || !effectiveTo.isBefore(effectiveFrom);
    }

    /**
     * 校验指定日期位于包含首尾日期的生效范围内，无效范围由日期顺序约束处理。
     *
     * @return 指定日期是否落在生效范围内
     */
    @AssertTrue(message = "指定日期必须位于生效开始日期和生效结束日期之间")
    public boolean isSpecificDateInEffectiveRange() {
        return specificDate == null || effectiveFrom == null || effectiveTo == null || !isEffectiveRangeValid()
                || (!specificDate.isBefore(effectiveFrom) && !specificDate.isAfter(effectiveTo));
    }

    /**
     * 校验查询日期区间。
     *
     * @return 所有日期查询范围是否有效
     */
    @AssertTrue(message = "查询结束日期不能早于开始日期")
    public boolean isQueryRangeValid() {
        return (specificDateStart == null || specificDateEnd == null || !specificDateEnd.isBefore(specificDateStart))
                && (effectiveFromStart == null || effectiveFromEnd == null || !effectiveFromEnd.isBefore(effectiveFromStart))
                && (effectiveToStart == null || effectiveToEnd == null || !effectiveToEnd.isBefore(effectiveToStart));
    }

    /**
     * 获取匹配日期的星期值。
     *
     * @return 周一为1、周日为7，日期为空时返回空
     */
    public Integer getMatchWeekDay() { return matchDate == null ? null : matchDate.getDayOfWeek().getValue(); }

    /**
     * 获取匹配日期的月内日号。
     *
     * @return 月内日号，日期为空时返回空
     */
    public Integer getMatchMonthDay() { return matchDate == null ? null : matchDate.getDayOfMonth(); }

    /**
     * 校验启停状态。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = com.hk.common.core.enums.CommonStatus.class, useCode = true, message = "状态只能为0或1")
    public String getStatus() { return super.getStatus(); }

    /**
     * 校验备注长度。
     *
     * @return 备注文本
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() { return super.getRemark(); }
}
