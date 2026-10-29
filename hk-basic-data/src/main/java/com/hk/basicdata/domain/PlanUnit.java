package com.hk.basicdata.domain;

import lombok.Getter;
import lombok.Setter;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.hk.common.core.annotation.EnumValue;

/**
 * 计划单元数据库实体。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
@TableName("plan_unit")
public class PlanUnit extends BaseEntity {

    /**
     * 计划单元标识。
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
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点代码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 建行规则。
     */
    private String growthRule;

    /**
     * 启停状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}

