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
 * 资源实体。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
@TableName("resource")
public class Resource extends BaseEntity {

    /**
     * 资源标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 资源编码。
     */
    private String resourceCode;

    /**
     * 资源名称。
     */
    private String resourceName;

    /**
     * 资源类型，人、设备、工装或产线。
     */
    private String resourceType;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 数据状态，0启用、1停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;
}
