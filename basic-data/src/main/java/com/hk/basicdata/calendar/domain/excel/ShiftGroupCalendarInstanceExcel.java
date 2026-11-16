package com.hk.basicdata.calendar.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 班组日历实例导入导出模型。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Getter
@Setter
public class ShiftGroupCalendarInstanceExcel {

    /**
     * 班次规则编码。
     */
    @Excel(name = "班次规则编码", sort = 3)
    private String shiftRuleCode;

    /**
     * 班次规则名称。
     */
    @Excel(name = "班次规则名称", sort = 4)
    private String shiftRuleName;

    /**
     * 日期。
     */
    @Excel(name = "日期", sort = 1, dateFormat = "yyyy-MM-dd")
    private LocalDate calDate;

    /**
     * 有效可用小时数。
     */
    @Excel(name = "有效可用小时数", sort = 2)
    private BigDecimal effectiveAvailableHours;

    /**
     * 日期内可用时间。
     */
    @Excel(name = "日期内可用时间", sort = 5)
    private String generatedAt;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 6, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 7)
    private String remark;

}
