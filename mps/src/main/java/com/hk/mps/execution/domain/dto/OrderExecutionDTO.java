package com.hk.mps.execution.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.mps.execution.enums.OrderExecutionDataSource;
import com.hk.mps.execution.enums.OrderExecutionStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单行执行请求及查询对象。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Getter
@Setter
public class OrderExecutionDTO extends BaseQueryDTO {

    /**
     * 批量关联订单行标识，仅用于批次预加载。
     */
    private List<Long> orderLineIds;

    /**
     * 客户订单行标识。
     */
    @NotNull(message = "客户订单行不能为空")
    private Long orderLineId;

    /**
     * 订单编码快照。
     */
    @Size(max = 20, message = "订单编码快照长度超限")
    private String orderCode;

    /**
     * 订单行号快照。
     */
    @Size(max = 20, message = "订单行号快照长度超限")
    private String orderLineNo;

    /**
     * 订单行对应的计划单元标识。
     */
    private Long planUnitId;

    /**
     * 物料编码快照。
     */
    @Size(max = 20, message = "物料编码快照长度超限")
    private String itemCode;

    /**
     * 物料名称快照。
     */
    @Size(max = 100, message = "物料名称快照长度超限")
    private String itemName;

    /**
     * 计划地点编码快照。
     */
    @Size(max = 20, message = "计划地点编码快照长度超限")
    private String planLocationCode;

    /**
     * 计划地点名称快照。
     */
    @Size(max = 100, message = "计划地点名称快照长度超限")
    private String planLocationName;

    /**
     * 累计实际完成数量。
     */
    @NotNull(message = "实际完成数量不能为空")
    @DecimalMin(value = "0", message = "实际完成数量不能小于0")
    @Digits(integer = 20, fraction = 0, message = "实际完成数量最多20位且不能有小数")
    private BigDecimal actualCompletedQty;

    /**
     * 实际开工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDate;

    /**
     * 预计完工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "预计完工日期不能为空")
    private Date expectedFinishDate;

    /**
     * 实际完工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDate;

    /**
     * 执行事实回传渠道。
     */
    @Size(max = 20, message = "执行事实回传渠道长度超限")
    @EnumValue(value = OrderExecutionDataSource.class, message = "数据来源不受支持")
    private String dataSource;

    /**
     * 实际开工日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDateStart;

    /**
     * 实际开工日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDateEnd;

    /**
     * 预计完工日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expectedFinishDateStart;

    /**
     * 预计完工日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expectedFinishDateEnd;

    /**
     * 实际完工日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDateStart;

    /**
     * 实际完工日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDateEnd;

    /**
     * 获取执行状态编码。
     *
     * @return 执行状态枚举名称
     */
    @Override
    @EnumValue(value = OrderExecutionStatus.class, message = "订单行执行状态不受支持")
    public String getStatus() {
        return super.getStatus();
    }
}
