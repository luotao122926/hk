package com.hk.basicdata.calendar.domain;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 假日规则规则实体。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Getter
@Setter
@TableName("holiday_rule")
public class HolidayRule extends BaseEntity {

    /**
     * 规则编码。
     */
    private String ruleCode;

    /**
     * 规则名称。
     */
    private String ruleName;

    /**
     * 组织标识。
     */
    private Long orgId;

    /**
     * 组织编码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
    private String orgName;

    /**
     * 日期模式。
     */
    private ExceptionCalendarRecurrenceType recurrenceType;

    /**
     * 指定日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specificDate;

    /**
     * 星期几。
     */
    private Integer weekDay;

    /**
     * 每月几号。
     */
    private Integer monthDay;

    /**
     * 生效开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效结束日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 放假时间段。
     */
    private String timeRanges;
}
