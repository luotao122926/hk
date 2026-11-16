package com.hk.basicdata.calendar.domain.vo;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 假日规则返回对象。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Getter
@Setter
public class HolidayRuleVO extends BaseVO {

    /**
     * 启停状态。
     */
    private String status;

    /**
     * 记录标识。
     */
    private Long id;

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
