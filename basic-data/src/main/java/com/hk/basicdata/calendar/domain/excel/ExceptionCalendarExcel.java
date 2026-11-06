package com.hk.basicdata.calendar.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.calendar.enums.ExceptionCalendarSourceType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 异常日历独立导入导出模型，不包含技术主键。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class ExceptionCalendarExcel {

    /**
     * 资源编码。
     */
    @Excel(name = "资源编码", sort = 1)
    private String resourceCode;

    /**
     * 资源名称。
     */
    @Excel(name = "资源名称", sort = 2)
    private String resourceName;

    /**
     * 规则。
     */
    @Excel(name = "规则", sort = 3)
    private String rule;

    /**
     * 维护保养时长（小时）。
     */
    @Excel(name = "维护保养时长（小时）", sort = 4)
    private BigDecimal maintenanceHours;

    /**
     * 来源。
     */
    @Excel(name = "来源", sort = 5, converter = EnumExcelConverter.class, enumClass = ExceptionCalendarSourceType.class)
    private String sourceType;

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
