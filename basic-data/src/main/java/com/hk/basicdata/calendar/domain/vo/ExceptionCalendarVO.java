package com.hk.basicdata.calendar.domain.vo;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 异常日历返回对象。
 *
 * @author hk
 * @date 2026-11-11 12:30:00
 */
@Getter
@Setter
public class ExceptionCalendarVO extends BaseVO {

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
     * 对象类型。
     */
    private String objectType;

    /**
     * 对象标识，英文逗号分隔的对象 ID，* 表示该类型全部对象。
     */
    private String objectId;

    /**
     * 英文逗号分隔的对象编码，与对象标识顺序一致。
     */
    private String objectCode;

    /**
     * 英文逗号分隔的对象名称，与对象标识顺序一致。
     */
    private String objectName;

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
     * 异常时间段。
     */
    private String timeRanges;
}
