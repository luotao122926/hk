package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组规格实体。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Getter
@Setter
@TableName("product_group_specification")
public class ProductGroupSpecification extends BaseEntity {

    /**
     * 产品组规格标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 产品组标识。
     */
    private Long productGroupId;

    /**
     * 产品组代码。
     */
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    private String productGroupName;

    /**
     * 规格名称。
     */
    private String specification;

    /**
     * 规格数据。
     */
    private String specificationData;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
