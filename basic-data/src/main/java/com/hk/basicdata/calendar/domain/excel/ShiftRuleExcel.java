package com.hk.basicdata.calendar.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 班次规则独立导入导出模型，不包含技术主键。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Getter
@Setter
public class ShiftRuleExcel {

    /**
     * 班次编码。
     */
    @Excel(name = "班次编码", sort = 1)
    private String shiftCode;

    /**
     * 班次名称。
     */
    @Excel(name = "班次名称", sort = 2)
    private String shiftName;

    /**
     * 起始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "起始日期", sort = 3, dateFormat = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 截止日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "截止日期", sort = 4, dateFormat = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 每天班次时长（小时）。
     */
    @Excel(name = "每天班次时长（小时）", sort = 5)
    private BigDecimal shiftHoursPerDay;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 6, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 7)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 8, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 9)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 10, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 11)
    private String remark;
}
