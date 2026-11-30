package com.hk.basicdata.resource.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.resource.enums.ResourceType;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 资源请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class ResourceDTO extends BaseQueryDTO {

    /**
     * 资源编码。
     */
    @NotBlank(message = "资源编码不能为空")
    @Size(max = 20, message = "资源编码不能超过20个字符")
    private String resourceCode;

    /**
     * 资源名称。
     */
    @NotBlank(message = "资源名称不能为空")
    @Size(max = 50, message = "资源名称不能超过50个字符")
    private String resourceName;

    /**
     * 资源类型，人、设备、工装或产线。
     */
    @NotBlank(message = "资源类型不能为空")
    @EnumValue(value = ResourceType.class, useCode = true, message = "资源类型只能为人、设备、工装或产线")
    private String resourceType;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 批量查询的资源池标识集合，仅用于筛选所属资源池。
     */
    private List<Long> poolIds;

    /**
     * 批量查询的资源池标识集合，仅用于筛选所属资源池。
     */
    private List<String> poolCodes;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "资源池编码不能为空")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
