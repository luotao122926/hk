package com.hk.basicdata.domain.dto;

import com.hk.common.core.enums.CommonStatus;

import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.YesOrNo;
import com.hk.basicdata.enums.PlanLocationType;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 计划地点请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class PlanLocationDTO extends BaseDTO {

    /**
     * 计划地点标识。
     */
    private Long id;

    /**
     * 计划地点代码。
     */
    @NotBlank(message = "计划地点代码不能为空")
    @Size(max = 20, message = "计划地点代码不能超过20个字符")
    private String planLocationCode;

    /**
     * 地点名称。
     */
    @NotBlank(message = "地点名称不能为空")
    @Size(max = 50, message = "地点名称不能超过50个字符")
    private String locationName;

    /**
     * 地点类型，工厂、仓或DC。
     */
    @EnumValue(value = PlanLocationType.class, useCode = true, message = "地点类型只能为工厂、仓或DC")
    private String locationType;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码，空值表示多组织挂点。
     */
    @Size(max = 20, message = "所属组织编码不能超过20个字符")
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 是否启用，取值为是或否。
     */
    @NotBlank(message = "是否启用不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "是否启用只能为是或否")
    private String enabledFlag;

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

