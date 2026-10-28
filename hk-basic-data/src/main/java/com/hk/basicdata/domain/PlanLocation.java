package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;

/**
 * 计划地点实体。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
@TableName("plan_location")
public class PlanLocation extends BaseEntity {

    /**
     * 计划地点标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 计划地点代码。
     */
    private String planLocationCode;

    /**
     * 地点名称。
     */
    private String locationName;

    /**
     * 地点类型，工厂、仓或DC。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String locationType;

    /**
     * 所属组织标识。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long orgId;

    /**
     * 所属组织编码，空值表示多组织挂点。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String orgCode;

    /**
     * 所属组织名称。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String orgName;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 数据状态，0启用、1停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}

