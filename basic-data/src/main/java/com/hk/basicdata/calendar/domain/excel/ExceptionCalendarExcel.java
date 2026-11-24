package com.hk.basicdata.calendar.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;

/**
 * 异常日历导入导出模型。
 *
 * @author hk
 * @date 2026-11-11 12:30:00
 */
@Getter
@Setter
public class ExceptionCalendarExcel {

    /**
     * 规则编码。
     */
    @Excel(name = "规则编码", sort = 1)
    private String ruleCode;

    /**
     * 规则名称。
     */
    @Excel(name = "规则名称", sort = 2)
    private String ruleName;

    /**
     * 对象类型。
     */
    @Excel(name = "对象类型", sort = 3, converter = EnumExcelConverter.class, enumClass = CalendarObjectType.class)
    private String objectType;

    /**
     * 对象编码，填写 * 表示所选类型的全部对象。
     */
    @Excel(name = "对象编码", sort = 4)
    private String objectCode;

    /**
     * 对象名称。
     */
    @Excel(name = "对象名称", sort = 5)
    private String objectName;

    /**
     * 日期模式。
     */
    @Excel(name = "日期模式", sort = 6, converter = EnumExcelConverter.class, enumClass = ExceptionCalendarRecurrenceType.class)
    private ExceptionCalendarRecurrenceType recurrenceType;

    /**
     * 指定日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "指定日期", sort = 7, dateFormat = "yyyy-MM-dd")
    private LocalDate specificDate;

    /**
     * 星期几。
     */
    @Excel(name = "星期几", sort = 8)
    private Integer weekDay;

    /**
     * 每月几号。
     */
    @Excel(name = "每月几号", sort = 9)
    private Integer monthDay;

    /**
     * 生效开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效开始日期", sort = 10, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效结束日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效结束日期", sort = 11, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 异常时间段。
     */
    @Excel(name = "异常时间段", sort = 12)
    private String timeRanges;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 13, converter = EnumExcelConverter.class, enumClass = com.hk.common.core.enums.CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 14)
    private String remark;
}
