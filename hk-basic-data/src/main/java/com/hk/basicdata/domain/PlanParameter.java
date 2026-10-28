package com.hk.basicdata.domain;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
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
     * 关联计划单元技术标识。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long planUnitRecordId;

    /**
     * 计划单元编号。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String planUnitId;

    /**
     * 批量规则。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String lotSizeRule;

    /**
     * 批量基数。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal lotSizeBase;

    /**
     * 最大批量。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal lotSizeMax;

    /**
     * 安全库存水位。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal safetyStockLevel;

    /**
     * 安全覆盖天数。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer safetyCoverageDays;

    /**
     * 冻结天数。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer frozenDays;

    /**
     * 协商期天数。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer slushyDays;

    /**
     * 计划时间粒度。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String planBucketGranularity;

    /**
     * 目标库存。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal inventoryTarget;

    /**
     * 持有成本费率。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal holdingCostRate;

    /**
     * 最大库存。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal maxInventory;

    /**
     * 启停状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}

