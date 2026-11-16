package com.hk.basicdata.calendar.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.common.core.enums.CommonStatus;

/**
 * 资源日历实例导入导出模型。
 *
 * @author hk
 * @date 2026-11-11
 */
@Getter
@Setter
public class ResourceCalendarInstanceExcel {

    /**
     * 对象类型。
     */
    @Excel(name = "对象类型", sort = 1, converter = EnumExcelConverter.class, enumClass = CalendarObjectType.class)
    private String objectType;

    /**
     * 对象编码。
     */
    @Excel(name = "对象编码", sort = 2)
    private String objectCode;

    /**
     * 对象名称。
     */
    @Excel(name = "对象名称", sort = 3)
    private String objectName;

    /**
     * 日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "日期", sort = 4, dateFormat = "yyyy-MM-dd")
    private LocalDate calDate;

    /**
     * 有效可用小时数。
     */
    @Excel(name = "有效可用小时数", sort = 5)
    private BigDecimal effectiveAvailableHours;

    /**
     * 日期内可用时间。
     */
    @Excel(name = "日期内可用时间", sort = 6)
    private String generatedAt;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 8)
    private String remark;
}
