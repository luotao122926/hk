package com.hk.basicdata.domain.vo;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

import com.hk.common.core.web.domain.BaseVO;

/**
 * 计划参数视图对象。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanParameterVO extends BaseVO {

    /**
     * 计划参数标识。
     */
    private Long id;

    /**
     * 关联计划单元技术标识。
     */
    private Long planUnitRecordId;

    /**
     * 计划单元编号。
     */
    private String planUnitId;

    /**
     * 批量规则。
     */
    private String lotSizeRule;

    /**
     * 批量基数。
     */
    private BigDecimal lotSizeBase;

    /**
     * 最大批量。
     */
    private BigDecimal lotSizeMax;

    /**
     * 安全库存水位。
     */
    private BigDecimal safetyStockLevel;

    /**
     * 安全覆盖天数。
     */
    private Integer safetyCoverageDays;

    /**
     * 冻结天数。
     */
    private Integer frozenDays;

    /**
     * 协商期天数。
     */
    private Integer slushyDays;

    /**
     * 计划时间粒度。
     */
    private String planBucketGranularity;

    /**
     * 目标库存。
     */
    private BigDecimal inventoryTarget;

    /**
     * 持有成本费率。
     */
    private BigDecimal holdingCostRate;

    /**
     * 最大库存。
     */
    private BigDecimal maxInventory;

    /**
     * 启停状态。
     */
    private String status;
}

