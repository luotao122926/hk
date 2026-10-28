package com.hk.demand.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.*;
import com.hk.common.core.web.domain.BaseEntity;

/**
 * 客户订单行实体。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
@TableName("Sales_order")
public class SalesOrder extends BaseEntity {

    /**
     * 客户订单行标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单行编号。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String orderLineId;

    /**
     * 客户标识。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long customerId;

    /**
     * 客户编码。
     */
    private String customerCode;

    /**
     * 客户名称。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String customerName;

    /**
     * 计划单元编号。
     */
    private String planUnitId;

    /**
     * 订单数量。
     */
    private BigDecimal orderQty;

    /**
     * 交付日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryDate;

    /**
     * 优先级。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer priority;

    /**
     * 是否接受提前。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Boolean acceptEarlyFlag;

    /**
     * 提前交付时长。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer earlyToleranceDays;

    /**
     * 延迟交付时长。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer lateToleranceDays;

    /**
     * 延迟成本率。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal delayCostRate;

    /**
     * 客户订单号。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String customerOrderNo;

    /**
     * 数据状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
