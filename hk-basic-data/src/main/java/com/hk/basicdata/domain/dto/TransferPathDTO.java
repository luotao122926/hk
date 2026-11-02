package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 转运路径请求及查询对象。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Getter
@Setter
public class TransferPathDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 来源计划地点标识。
     */
    private Long fromPlanLocationId;

    /**
     * 来源计划地点编码。
     */
    @NotBlank(message = "来源计划地点不能为空")
    @Size(max = 20, message = "来源计划地点编码不能超过20个字符")
    private String fromPlanLocation;

    /**
     * 来源计划地点名称。
     */
    private String fromPlanLocationName;

    /**
     * 终点计划地点标识。
     */
    private Long toPlanLocationId;

    /**
     * 终点计划地点编码。
     */
    @NotBlank(message = "终点计划地点不能为空")
    @Size(max = 20, message = "终点计划地点编码不能超过20个字符")
    private String toPlanLocation;

    /**
     * 终点计划地点名称。
     */
    private String toPlanLocationName;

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
     * 转运时长（天）。
     */
    @NotNull(message = "转运时长不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "转运时长必须大于0")
    @Digits(integer = 5, fraction = 4, message = "转运时长最多5位整数和4位小数")
    private BigDecimal transitTimeDays;

    /**
     * 单位转运成本（元/件）。
     */
    @DecimalMin(value = "0", message = "单位转运成本不能小于0")
    @Digits(integer = 8, fraction = 4, message = "单位转运成本最多8位整数和4位小数")
    private BigDecimal unitTransferCost;

    /**
     * 最小转运批量。
     */
    @DecimalMin(value = "0", message = "最小转运批量不能小于0")
    @Digits(integer = 16, fraction = 4, message = "最小转运批量最多16位整数和4位小数")
    private BigDecimal minTransferQty;

    /**
     * 最大转运批量。
     */
    @DecimalMin(value = "0", message = "最大转运批量不能小于0")
    @Digits(integer = 16, fraction = 4, message = "最大转运批量最多16位整数和4位小数")
    private BigDecimal maxTransferQty;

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
     * 校验来源与终点地点不能相同，允许字段约束独立报告空值。
     *
     * @return 地点不同时返回真
     */
    @AssertTrue(message = "来源计划地点与终点计划地点不能相同")
    public boolean isLocationPairValid() {
        return fromPlanLocation == null || toPlanLocation == null
                || !fromPlanLocation.stripTrailing().equalsIgnoreCase(toPlanLocation.stripTrailing());
    }

    /**
     * 校验已填写的转运批量上下限。
     *
     * @return 上限不小于下限时返回真
     */
    @AssertTrue(message = "最大转运批量不能小于最小转运批量")
    public boolean isTransferQtyRangeValid() {
        return minTransferQty == null || maxTransferQty == null || maxTransferQty.compareTo(minTransferQty) >= 0;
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
     * 校验通用启停状态，替代结构文档中的启用标志。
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

