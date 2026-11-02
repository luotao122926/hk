package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.enums.ExceptionCalendarSourceType;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 异常日历请求及查询对象。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class ExceptionCalendarDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 资源标识。
     */
    private Long resourceId;

    /**
     * 资源编码。
     */
    @NotBlank(message = "资源编码不能为空")
    @Size(max = 20, message = "资源编码不能超过20个字符")
    private String resourceCode;

    /**
     * 资源名称。
     */
    @Size(max = 100, message = "资源名称不能超过100个字符")
    private String resourceName;

    /**
     * 规则。
     */
    @Size(max = 100, message = "规则不能超过100个字符")
    private String rule;

    /**
     * 维护保养时长（小时）。
     */
    @NotNull(message = "维护保养时长（小时）不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "维护保养时长（小时）不能小于0")
    @Digits(integer = 5, fraction = 4, message = "维护保养时长（小时）最多5位整数和4位小数")
    private BigDecimal maintenanceHours;

    /**
     * 来源。
     */
    @NotBlank(message = "来源不能为空")
    @Size(max = 20, message = "来源不能超过20个字符")
    @EnumValue(value = ExceptionCalendarSourceType.class, useCode = true, message = "来源无效")
    private String sourceType;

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
     * 校验通用启停状态。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }

    /**
     * 校验备注长度。
     *
     * @return 备注内容
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() {
        return super.getRemark();
    }
}
