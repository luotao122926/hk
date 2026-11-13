package com.hk.basicdata.planning.domain.excel;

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
 * 转运路径独立导入导出模型，不包含技术主键。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Getter
@Setter
public class TransferPathExcel {

    /**
     * 来源计划地点编码。
     */
    @Excel(name = "来源计划地点编码", sort = 1)
    private String fromPlanLocation;

    /**
     * 来源计划地点名称。
     */
    @Excel(name = "来源计划地点名称", sort = 2)
    private String fromPlanLocationName;

    /**
     * 终点计划地点编码。
     */
    @Excel(name = "终点计划地点编码", sort = 3)
    private String toPlanLocation;

    /**
     * 终点计划地点名称。
     */
    @Excel(name = "终点计划地点名称", sort = 4)
    private String toPlanLocationName;

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 5)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 6)
    private String itemName;

    /**
     * 转运时长（天）。
     */
    @Excel(name = "转运时长（天）", sort = 7)
    private BigDecimal transitTimeDays;

    /**
     * 单位转运成本（元/件）。
     */
    @Excel(name = "单位转运成本（元/件）", sort = 8)
    private BigDecimal unitTransferCost;

    /**
     * 最小转运批量。
     */
    @Excel(name = "最小转运批量", sort = 9)
    private BigDecimal minTransferQty;

    /**
     * 最大转运批量。
     */
    @Excel(name = "最大转运批量", sort = 10)
    private BigDecimal maxTransferQty;

    /**
     * 生效日期起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期起", sort = 11, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效日期止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期止", sort = 12, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 13, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 14)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 15, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 16)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 17, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 18)
    private String remark;
}

