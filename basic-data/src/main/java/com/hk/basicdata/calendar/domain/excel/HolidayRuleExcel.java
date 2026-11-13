package com.hk.basicdata.calendar.domain.excel;

import com.hk.basicdata.calendar.enums.ExceptionCalendarRecurrenceType;
import com.hk.common.core.enums.CommonStatus;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;

/**
 * 假日规则导入导出模型。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Getter
@Setter
public class HolidayRuleExcel {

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
     * 组织编码。
     */
    @Excel(name = "组织编码", sort = 3)
    private String orgCode;

    /**
     * 组织名称。
     */
    @Excel(name = "组织名称", sort = 4)
    private String orgName;

    /**
     * 日期模式。
     */
    @Excel(name = "日期模式", sort = 5, converter = EnumExcelConverter.class, enumClass = ExceptionCalendarRecurrenceType.class)
    private ExceptionCalendarRecurrenceType recurrenceType;

    /**
     * 指定日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "指定日期", sort = 6, dateFormat = "yyyy-MM-dd")
    private LocalDate specificDate;

    /**
     * 星期几。
     */
    @Excel(name = "星期几", sort = 7)
    private Integer weekDay;

    /**
     * 每月几号。
     */
    @Excel(name = "每月几号", sort = 8)
    private Integer monthDay;

    /**
     * 生效开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效开始日期", sort = 9, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效结束日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效结束日期", sort = 10, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 放假时间段。
     */
    @Excel(name = "放假时间段", sort = 11)
    private String timeRanges;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 12, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 13)
    private String remark;
}
