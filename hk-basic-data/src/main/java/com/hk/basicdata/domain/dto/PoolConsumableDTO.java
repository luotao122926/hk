package com.hk.basicdata.domain.dto;

import com.hk.basicdata.enums.ConsumptionBaseType;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 资源池耗材消耗请求及查询对象。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Getter
@Setter
public class PoolConsumableDTO extends BaseDTO {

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
    private String poolName;

    /**
     * 产出物料标识。
     */
    private Long outputItemId;

    /**
     * 产出物料编码。
     */
    @Size(max = 20, message = "产出物料编码不能超过20个字符")
    private String outputItemCode;

    /**
     * 产出物料名称。
     */
    private String outputItemName;

    /**
     * 耗材备件标识。
     */
    private Long consumableItemId;

    /**
     * 耗材备件编码。
     */
    @NotBlank(message = "耗材备件编码不能为空")
    @Size(max = 20, message = "耗材备件编码不能超过20个字符")
    private String consumableItemCode;

    /**
     * 耗材备件名称。
     */
    private String consumableItemName;

    /**
     * 消耗基数类型。
     */
    @NotBlank(message = "消耗基数类型不能为空")
    @EnumValue(value = ConsumptionBaseType.class, useCode = true, message = "消耗基数类型必须为按产出量、按运行小时或按维护次数")
    private String consumptionBaseType;

    /**
     * 消耗系数。
     */
    @NotNull(message = "消耗系数不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "消耗系数必须大于0")
    @Digits(integer = 8, fraction = 4, message = "消耗系数最多8位整数和4位小数")
    private BigDecimal consumptionRate;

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
     * 校验已填写的生效日期顺序。
     *
     * @return 截止日期不早于起始日期时返回真
     */
    @AssertTrue(message = "生效日期止不能早于生效日期起")
    public boolean isEffectiveRangeValid() {
        return effectiveFrom == null || effectiveTo == null || !effectiveTo.isBefore(effectiveFrom);
    }

    /**
     * 校验通用启停状态，未填写时由业务设置默认值。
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
