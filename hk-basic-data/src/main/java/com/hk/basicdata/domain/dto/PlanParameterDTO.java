package com.hk.basicdata.domain.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.enums.LotSizeRule;
import com.hk.basicdata.enums.PlanBucketGranularity;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 计划参数请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanParameterDTO extends BaseDTO {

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
     * 计划参数标识。
     */
    private Long id;

    /**
     * 计划单元标识。
     */
    @NotNull(message = "计划单元不能为空")
    @Positive(message = "计划单元标识必须大于0")
    private Long planUnitId;

    /**
     * 批量规则。
     */
    @NotBlank(message = "批量规则不能为空")
    @EnumValue(value = LotSizeRule.class, useCode = true, message = "批量规则无效")
    private String lotSizeRule;

    /**
     * 批量基数。
     */
    @DecimalMin(value = "0", inclusive = false, message = "批量基数必须大于0")
    @Digits(integer = 20, fraction = 4, message = "批量基数最多20位整数及4位小数")
    private BigDecimal lotSizeBase;

    /**
     * 最大批量。
     */
    @DecimalMin(value = "0", inclusive = false, message = "最大批量必须大于0")
    @Digits(integer = 20, fraction = 4, message = "最大批量最多20位整数及4位小数")
    private BigDecimal lotSizeMax;

    /**
     * 安全库存水位。
     */
    @DecimalMin(value = "0", inclusive = true, message = "安全库存水位不能为负数")
    @Digits(integer = 20, fraction = 4, message = "安全库存水位最多20位整数及4位小数")
    private BigDecimal safetyStockLevel;

    /**
     * 安全覆盖天数。
     */
    @Min(value = 0, message = "安全覆盖天数不能为负数")
    @Max(value = 99999, message = "安全覆盖天数超过允许范围")
    private Integer safetyCoverageDays;

    /**
     * 冻结天数。
     */
    @Min(value = 0, message = "冻结天数不能为负数")
    @Max(value = 999, message = "冻结天数超过允许范围")
    private Integer frozenDays;

    /**
     * 协商期天数。
     */
    @Min(value = 0, message = "协商期天数不能为负数")
    @Max(value = 999, message = "协商期天数超过允许范围")
    private Integer slushyDays;

    /**
     * 计划时间粒度。
     */
    @NotBlank(message = "计划时间粒度不能为空")
    @EnumValue(value = PlanBucketGranularity.class, useCode = true, message = "计划时间粒度无效")
    private String planBucketGranularity;

    /**
     * 目标库存。
     */
    @DecimalMin(value = "0", inclusive = true, message = "目标库存不能为负数")
    @Digits(integer = 10, fraction = 4, message = "目标库存最多10位整数及4位小数")
    private BigDecimal inventoryTarget;

    /**
     * 持有成本费率。
     */
    @DecimalMin(value = "0", inclusive = true, message = "持有成本费率不能为负数")
    @Digits(integer = 5, fraction = 4, message = "持有成本费率最多5位整数及4位小数")
    private BigDecimal holdingCostRate;

    /**
     * 最大库存。
     */
    @DecimalMin(value = "0", inclusive = true, message = "最大库存不能为负数")
    @Digits(integer = 20, fraction = 4, message = "最大库存最多20位整数及4位小数")
    private BigDecimal maxInventory;

    /**
     * 获取通用启停状态。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }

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
     * 校验固定批量必填及批量上下界。
     *
     * @return 批量配置是否合法
     */
    @JsonIgnore
    @AssertTrue(message = "固定批量必须填写批量基数，最大批量不能小于批量基数")
    public boolean isLotSizeValid() {
        return (!LotSizeRule.FOQ.getCode().equals(lotSizeRule) || lotSizeBase != null)
                && (lotSizeBase == null || lotSizeMax == null || lotSizeMax.compareTo(lotSizeBase) >= 0);
    }

    /**
     * 安全库存水位与安全覆盖天数不能同时为正值。
     *
     * @return 安全库存配置是否合法
     */
    @JsonIgnore
    @AssertTrue(message = "安全库存水位与安全覆盖天数不能同时生效")
    public boolean isSafetyStockValid() {
        return safetyStockLevel == null || safetyStockLevel.signum() == 0
                || safetyCoverageDays == null || safetyCoverageDays == 0;
    }
}

