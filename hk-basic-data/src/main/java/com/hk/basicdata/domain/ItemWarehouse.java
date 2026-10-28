package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料仓库关系实体。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@Setter
@TableName("item_warehouse")
public class ItemWarehouse extends BaseEntity {

    /**
     * 关系记录标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 仓库标识。
     */
    private Long warehouseId;

    /**
     * 仓库编码。
     */
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    private String warehouseName;

    /**
     * 生产组织标识。
     */
    private Long orgId;

    /**
     * 生产组织编码。
     */
    private String orgCode;

    /**
     * 生产组织名称。
     */
    private String orgName;

    /**
     * 状态，0启用、1停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
