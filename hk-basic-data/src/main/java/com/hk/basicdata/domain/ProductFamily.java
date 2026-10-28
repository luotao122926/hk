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
 * 产品组信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
@TableName("product_family")
public class ProductFamily extends BaseEntity {

    /**
     * 产品组标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 产品组编码。
     */
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    private String productFamilyName;

    /**
     * 聚合层级，取值为1至99的整数。
     */
    private Integer aggLevel;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
