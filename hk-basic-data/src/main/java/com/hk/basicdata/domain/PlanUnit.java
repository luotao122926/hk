package com.hk.basicdata.domain;

import lombok.Getter;
import lombok.Setter;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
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
     * 系统生成计划单元编号的前缀。
     */
    public static final String NUMBER_PREFIX = "U";

    /**
     * 计划单元标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 计划单元编号。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String planUnitId;

    /**
     * 物料标识。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long itemId;

    /**
     * 物料编码。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String itemCode;

    /**
     * 物料名称。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String itemName;

    /**
     * 计划地点标识。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long planLocationId;

    /**
     * 计划地点代码。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String planLocationName;

    /**
     * 建行规则。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String growthRule;

    /**
     * 启停状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}

