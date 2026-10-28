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
 * 物料规格实体。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
@TableName("item_specification")
public class ItemSpecification extends BaseEntity {

    /**
     * 物料规格标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料代码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 物料类型。
     */
    private String materialType;

    /**
     * 物料来源。
     */
    private String materialSource;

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
