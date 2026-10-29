package com.hk.basicdata.domain;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.hk.common.core.annotation.EnumValue;

/**
 * 计划参数数据库实体。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
@TableName("plan_parameter")
public class PlanParameter extends BaseEntity {

    /**
     * 计划参数标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 计划单元标识。
     */
    private Long planUnitId;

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
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}

