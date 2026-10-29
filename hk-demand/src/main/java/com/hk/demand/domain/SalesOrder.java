package com.hk.demand.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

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
    private String orderLineId;

    /**
     * 客户标识。
     */
    private Long customerId;

    /**
     * 客户编码。
     */
    private String customerCode;

    /**
     * 客户名称。
     */
    private String customerName;

    /**
     * 计划单元标识。
     */
    private Long planUnitId;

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
    private Integer priority;

    /**
     * 是否接受提前。
     */
    private Boolean acceptEarlyFlag;

    /**
     * 提前交付时长。
     */
    private Integer earlyToleranceDays;

    /**
     * 延迟交付时长。
     */
    private Integer lateToleranceDays;

    /**
     * 延迟成本率。
     */
    private BigDecimal delayCostRate;

    /**
     * 客户订单号。
     */
    private String customerOrderNo;

    /**
     * 数据状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
