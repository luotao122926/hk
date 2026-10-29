package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源池实体。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
@TableName("resource_pool")
public class ResourcePool extends BaseEntity {

    /**
     * 资源池标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 资源池类型，设备组、产线或外协。
     */
    private String poolType;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点编码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 是否关键资源，决定是否参与粗能力验算。
     */
    private String criticalResourceFlag;

    /**
     * 数据状态，0启用、1停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
