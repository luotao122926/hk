package com.hk.demand.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;

/**
 * 客户订单行请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class SalesOrderDTO extends BaseDTO {

    /**
     * 客户订单行标识。
     */
    private Long id;

    /**
     * 订单行编号。
     */
    @Size(max = 20, message = "订单行编号不能超过20个字符")
    private String orderLineId;

    /**
     * 客户标识。
     */
    private Long customerId;

    /**
     * 客户编码。
     */
    @NotBlank(message = "客户编码不能为空")
    @Size(max = 20, message = "客户编码不能超过20个字符")
    private String customerCode;

    /**
     * 客户名称。
     */
    @Size(max = 50, message = "客户名称不能超过50个字符")
    private String customerName;

    /**
     * 计划单元编号。
     */
    @NotBlank(message = "计划单元编号不能为空")
    @Size(max = 20, message = "计划单元编号不能超过20个字符")
    private String planUnitId;

    /**
     * 订单数量。
     */
    @NotNull(message = "订单数量不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "订单数量必须大于0")
    @Digits(integer = 16, fraction = 4, message = "订单数量最多16位整数、4位小数")
    private BigDecimal orderQty;

    /**
     * 交付日期。
     */
    @NotNull(message = "交付日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryDate;

    /**
     * 优先级。
     */
    @Min(value = 0, message = "优先级不能小于0")
    @Max(value = 99, message = "优先级不能超过99")
    private Integer priority;

    /**
     * 是否接受提前。
     */
    private Boolean acceptEarlyFlag;

    /**
     * 提前交付时长。
     */
    @Min(value = 0, message = "提前交付时长不能小于0")
    @Max(value = 999, message = "提前交付时长不能超过999")
    private Integer earlyToleranceDays;

    /**
     * 延迟交付时长。
     */
    @Min(value = 0, message = "延迟交付时长不能小于0")
    @Max(value = 999, message = "延迟交付时长不能超过999")
    private Integer lateToleranceDays;

    /**
     * 延迟成本率。
     */
    @DecimalMin(value = "0", inclusive = true, message = "延迟成本率不能小于0")
    @Digits(integer = 5, fraction = 4, message = "延迟成本率最多5位整数、4位小数")
    private BigDecimal delayCostRate;

    /**
     * 客户订单号。
     */
    @Size(max = 30, message = "客户订单号不能超过30个字符")
    private String customerOrderNo;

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
     * 交付日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryDateStart;

    /**
     * 交付日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryDateEnd;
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
