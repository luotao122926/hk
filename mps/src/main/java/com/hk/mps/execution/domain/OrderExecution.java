package com.hk.mps.execution.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.mps.execution.enums.OrderExecutionDataSource;
import com.hk.mps.execution.enums.OrderExecutionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 客户订单行执行当前态，一个客户订单行最多对应一条记录。
 * 主键沿用 BaseEntity 的 id，由系统分配，不另设 orderExecId。
 *
 * @author hk
 * @date 2026-11-09 14:14:42
 */
@Getter
@Setter
@TableName("order_execution")
public class OrderExecution extends BaseEntity {

    /**
     * 客户订单行标识，对应 Sales_order.id。
     */
    @NotNull(message = "客户订单行不能为空")
    private Long orderLineId;

    /**
     * 客户订单编码快照，与订单行号共同标识来源业务行。
     */
    @NotBlank(message = "订单编码不能为空")
    @Size(max = 20, message = "订单编码长度不能超过20个字符")
    private String orderCode;

    /**
     * 客户订单行号快照，来源订单行没有独立名称。
     */
    @NotBlank(message = "订单行号不能为空")
    @Size(max = 20, message = "订单行号长度不能超过20个字符")
    private String orderLineNo;

    /**
     * 计划单元标识，可由客户订单行取得，允许为空。
     */
    private Long planUnitId;

    /**
     * 计划单元的物料编码快照，来源计划单元没有独立业务编码。
     */
    @Size(max = 20, message = "物料编码长度不能超过20个字符")
    private String itemCode;

    /**
     * 计划单元的物料名称快照。
     */
    @Size(max = 100, message = "物料名称长度不能超过100个字符")
    private String itemName;

    /**
     * 计划单元的计划地点编码快照，与物料编码共同标识计划单元。
     */
    @Size(max = 20, message = "计划地点编码长度不能超过20个字符")
    private String planLocationCode;

    /**
     * 计划单元的计划地点名称快照。
     */
    @Size(max = 100, message = "计划地点名称长度不能超过100个字符")
    private String planLocationName;

    /**
     * 累计实际完成数量，属于执行事实，按 numeric(20) 保存非负整数。
     */
    @NotNull(message = "实际完成数量不能为空")
    @DecimalMin(value = "0", message = "实际完成数量不能小于0")
    @Digits(integer = 20, fraction = 0, message = "实际完成数量最多20位且不能有小数")
    private BigDecimal actualCompletedQty;

    /**
     * 首次实际开工日期，未开工时为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDate;

    /**
     * 滚动修正的预计完工日期，不等同于订单需求日期。
     */
    @NotNull(message = "预计完工日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expectedFinishDate;

    /**
     * 实际完工日期，未完工时为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDate;

    /**
     * 执行事实回传渠道，保存 OrderExecutionDataSource 的枚举名称。
     */
    @NotBlank(message = "数据来源不能为空")
    @EnumValue(value = OrderExecutionDataSource.class, message = "数据来源只能为客户接口或手工")
    private String dataSource;

    /**
     * 获取执行状态，沿用基类字段，具体状态不使用通用启停枚举。
     *
     * @return 执行状态枚举名称
     */
    @Override
    @NotBlank(message = "执行状态不能为空")
    @EnumValue(value = OrderExecutionStatus.class, message = "订单行执行状态不受支持")
    public String getStatus() {
        return super.getStatus();
    }
}
