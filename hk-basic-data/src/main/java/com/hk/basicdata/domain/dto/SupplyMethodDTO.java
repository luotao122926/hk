package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesNoFlag;
import com.hk.basicdata.enums.SupplyMethodType;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 物料供应方法请求及查询对象。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Getter
@Setter
public class SupplyMethodDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 20, message = "物料编码不能超过20个字符")
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * BOM版本。
     */
    @Size(max = 20, message = "BOM版本不能超过20个字符")
    private String bomVersion;

    /**
     * 工艺路线编码。
     */
    @Size(max = 20, message = "工艺路线编码不能超过20个字符")
    private String routingId;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点编码。
     */
    @Size(max = 20, message = "计划地点编码不能超过20个字符")
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 方法类型。
     */
    @NotBlank(message = "方法类型不能为空")
    @EnumValue(value = SupplyMethodType.class, useCode = true, message = "方法类型必须为制造、采购或调拨")
    private String methodType;

    /**
     * 来源编码。
     */
    @Size(max = 20, message = "来源编码不能超过20个字符")
    private String sourceCode;

    /**
     * 批量下限。
     */
    @NotNull(message = "批量下限不能为空")
    @DecimalMin(value = "0", message = "批量下限不能小于0")
    @Digits(integer = 16, fraction = 4, message = "批量下限最多16位整数和4位小数")
    private BigDecimal lotSizeMin;

    /**
     * 批量增量。
     */
    @NotNull(message = "批量增量不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "批量增量必须大于0")
    @Digits(integer = 16, fraction = 4, message = "批量增量最多16位整数和4位小数")
    private BigDecimal lotSizeInc;

    /**
     * 批量上限。
     */
    @NotNull(message = "批量上限不能为空")
    @DecimalMin(value = "0", message = "批量上限不能小于0")
    @Digits(integer = 16, fraction = 4, message = "批量上限最多16位整数和4位小数")
    private BigDecimal lotSizeMax;

    /**
     * 固定提前期（天）。
     */
    @Min(value = 0, message = "固定提前期不能小于0")
    @Max(value = 999999999, message = "固定提前期最多9位整数")
    private Integer fixedLeadTimeDays;

    /**
     * 产出率。
     */
    @NotNull(message = "产出率不能为空")
    @DecimalMin(value = "0", message = "产出率不能小于0")
    @DecimalMax(value = "1", message = "产出率不能大于1")
    @Digits(integer = 1, fraction = 4, message = "产出率最多4位小数")
    private BigDecimal yieldRate;

    /**
     * 生效日期起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效日期止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 优先级。
     */
    @Min(value = 0, message = "优先级不能小于0")
    @Max(value = 99, message = "优先级最多2位整数")
    private Integer methodPriority;

    /**
     * 是否默认。
     */
    @NotBlank(message = "是否默认不能为空")
    @EnumValue(value = YesNoFlag.class, useCode = true, message = "是否默认必须为是或否")
    private String defaultFlag;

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
     * 生效日期起查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromStart;

    /**
     * 生效日期起查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromEnd;

    /**
     * 生效日期止查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToStart;

    /**
     * 生效日期止查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToEnd;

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
     * 校验方法类型对应的必填信息，路线暂采用外部编码。
     *
     * @return 类型要求满足时返回真
     */
    @AssertTrue(message = "制造类型必须填写BOM版本和工艺路线且来源为空，采购或调拨类型必须填写来源编码")
    public boolean isMethodConfigurationValid() {
        if (SupplyMethodType.MANUFACTURE.getCode().equals(methodType)) {
            return bomVersion != null && !bomVersion.isBlank()
                    && routingId != null && !routingId.isBlank()
                    && (sourceCode == null || sourceCode.isBlank());
        }
        return !SupplyMethodType.PURCHASE.getCode().equals(methodType)
                && !SupplyMethodType.TRANSFER.getCode().equals(methodType)
                || sourceCode != null && !sourceCode.isBlank();
    }

    /**
     * 校验批量上下限。
     *
     * @return 上限不小于下限时返回真
     */
    @AssertTrue(message = "批量上限不能小于批量下限")
    public boolean isLotSizeRangeValid() {
        return lotSizeMin == null || lotSizeMax == null || lotSizeMax.compareTo(lotSizeMin) >= 0;
    }

    /**
     * 校验生效日期顺序。
     *
     * @return 截止日期不早于起始日期时返回真
     */
    @AssertTrue(message = "生效日期止不能早于生效日期起")
    public boolean isEffectiveRangeValid() {
        return effectiveFrom == null || effectiveTo == null || !effectiveTo.isBefore(effectiveFrom);
    }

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
     * @return 备注
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() {
        return super.getRemark();
    }
}

