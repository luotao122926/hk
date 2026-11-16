package com.hk.basicdata.planning.domain.excel;

import com.hk.basicdata.planning.enums.LotSizeRule;
import com.hk.basicdata.planning.enums.PlanBucketGranularity;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 计划参数独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanParameterExcel {

    /**
     * 计划单元标识。
     */
    @Excel(name = "计划单元标识", sort = 1)
    private Long planUnitId;

    /**
     * 批量规则。
     */
    @Excel(name = "批量规则", converter = EnumExcelConverter.class, enumClass = LotSizeRule.class, sort = 2)
    private String lotSizeRule;

    /**
     * 批量基数。
     */
    @Excel(name = "批量基数", sort = 3)
    private BigDecimal lotSizeBase;

    /**
     * 最大批量。
     */
    @Excel(name = "最大批量", sort = 4)
    private BigDecimal lotSizeMax;

    /**
     * 安全库存水位。
     */
    @Excel(name = "安全库存水位", sort = 5)
    private BigDecimal safetyStockLevel;

    /**
     * 安全覆盖天数。
     */
    @Excel(name = "安全覆盖天数", sort = 6)
    private Integer safetyCoverageDays;

    /**
     * 冻结天数。
     */
    @Excel(name = "冻结天数", sort = 7)
    private Integer frozenDays;

    /**
     * 协商期天数。
     */
    @Excel(name = "协商期天数", sort = 8)
    private Integer slushyDays;

    /**
     * 计划时间粒度。
     */
    @Excel(name = "计划时间粒度", converter = EnumExcelConverter.class, enumClass = PlanBucketGranularity.class, sort = 9)
    private String planBucketGranularity;

    /**
     * 目标库存。
     */
    @Excel(name = "目标库存", sort = 10)
    private BigDecimal inventoryTarget;

    /**
     * 持有成本费率。
     */
    @Excel(name = "持有成本费率", sort = 11)
    private BigDecimal holdingCostRate;

    /**
     * 最大库存。
     */
    @Excel(name = "最大库存", sort = 12)
    private BigDecimal maxInventory;

    /**
     * 启停状态。
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class, enumClass = CommonStatus.class, sort = 13)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 14)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 15)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 16)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 17)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 18)
    private String remark;
}

