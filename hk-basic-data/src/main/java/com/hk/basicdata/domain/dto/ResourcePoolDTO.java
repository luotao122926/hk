package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.enums.ResourcePoolType;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 资源池请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class ResourcePoolDTO extends BaseDTO {

    /**
     * 资源池标识。
     */
    private Long id;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "资源池编码不能为空")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称。
     */
    @NotBlank(message = "资源池名称不能为空")
    @Size(max = 50, message = "资源池名称不能超过50个字符")
    private String poolName;

    /**
     * 资源池类型，设备组、产线或外协。
     */
    @NotBlank(message = "资源池类型不能为空")
    @EnumValue(value = ResourcePoolType.class, useCode = true, message = "资源池类型只能为设备组、产线或外协")
    private String poolType;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点编码。
     */
    @NotBlank(message = "计划地点编码不能为空")
    @Size(max = 20, message = "计划地点编码不能超过20个字符")
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 是否关键资源，决定是否参与粗能力验算。
     */
    @NotBlank(message = "是否关键资源不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "是否关键资源只能为是或否")
    private String criticalResourceFlag;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 创建时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeStart;

    /**
     * 创建时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

    /**
     * 更新时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeStart;

    /**
     * 更新时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeEnd;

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
