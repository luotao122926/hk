package com.hk.demand.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.*;
import com.hk.common.core.web.domain.BaseEntity;

/**
 * 客户信息实体。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
@TableName("customer")
public class Customer extends BaseEntity {

    /**
     * 客户信息标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 客户编码。
     */
    private String customerCode;

    /**
     * 客户名称。
     */
    private String customerName;

    /**
     * 客户等级。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String customerGrade;

    /**
     * 是否启用。
     */
    private String enabledFlag;

    /**
     * 联系方式。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String contactPhone;

    /**
     * 客户地址。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String address;

    /**
     * 数据状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
