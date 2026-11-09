package com.hk.mps.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单行执行新增契约，仅接收执行事实，业务快照和更新时间由服务生成。
 * 状态和备注沿用基类；状态、来源留空时分别默认未开工和手工。
 *
 * @author hk
 * @date 2026-11-09 15:53:51
 */
@Getter
@Setter
public class OrderExecutionCreateApiDTO extends BaseDTO {

    /**
     * 来源客户订单行的技术主键。
     */
    @NotNull(message = "客户订单行不能为空")
    @Positive(message = "客户订单行标识必须为正数")
    private Long orderLineId;

    /**
     * 累计实际完成数量，留空时默认零，最多二十位非负整数。
     */
    @DecimalMin(value = "0", message = "实际完成数量不能小于0")
    @Digits(integer = 20, fraction = 0, message = "实际完成数量最多20位且不能有小数")
    private BigDecimal actualCompletedQty;

    /**
     * 首次实际开工日期，未开工时留空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDate;

    /**
     * 当前预计完工日期，必填且不等同于订单需求日期。
     */
    @NotNull(message = "预计完工日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expectedFinishDate;

    /**
     * 实际完工日期，未完工时留空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDate;

    /**
     * 数据回传渠道，使用 CUSTOMER_INTERFACE 或 MANUAL 枚举名称。
     */
    @Size(max = 20, message = "数据来源长度不能超过20个字符")
    private String dataSource;
}
