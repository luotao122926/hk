package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.enums.PlanBucketGranularity;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 池产能桶请求及查询对象。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
public class PoolCapacityBucketDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "资源池编码不能为空")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Size(max = 100, message = "资源池名称不能超过100个字符")
    private String poolName;

    /**
     * 时桶起始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "时桶起始日期不能为空")
    private LocalDate bucketStartDate;

    /**
     * 时桶粒度。
     */
    @NotBlank(message = "时桶粒度不能为空")
    @Size(max = 10, message = "时桶粒度不能超过10个字符")
    @EnumValue(value = PlanBucketGranularity.class, useCode = true, message = "时桶粒度无效")
    private String bucketGranularity;

    /**
     * 可用量（小时）。
     */
    @NotNull(message = "可用量（小时）不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "可用量（小时）不能小于0")
    @Digits(integer = 12, fraction = 4, message = "可用量（小时）最多12位整数和4位小数")
    private BigDecimal availableHours;

    /**
     * 来源。
     */
    @Size(max = 20, message = "来源不能超过20个字符")
    private String sourceType;

    /**
     * 时桶起始日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bucketStartDateStart;

    /**
     * 时桶起始日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bucketStartDateEnd;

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
     * 获取通用启停状态，空值由业务默认值处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
