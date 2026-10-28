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
 * 产线信息实体。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@Getter
@Setter
@TableName("production_line")
public class ProductionLine extends BaseEntity {

    /**
     * 产线标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 产线编码。
     */
    private String lineCode;

    /**
     * 产线名称。
     */
    private String lineName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码。
     */
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
