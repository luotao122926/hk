package com.hk.mps.execution.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单行执行视图对象。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Getter
@Setter
public class OrderExecutionVO extends BaseVO {

    /**
     * 订单行执行标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 客户订单行标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long orderLineId;

    /**
     * 订单编码快照。
     */
    private String orderCode;

    /**
     * 订单行号快照。
     */
    private String orderLineNo;

    /**
     * 订单行对应的计划单元标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long planUnitId;

    /**
     * 物料编码快照。
     */
    private String itemCode;

    /**
     * 物料名称快照。
     */
    private String itemName;

    /**
     * 计划地点编码快照。
     */
    private String planLocationCode;

    /**
     * 计划地点名称快照。
     */
    private String planLocationName;

    /**
     * 累计实际完成数量。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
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
    private Date expectedFinishDate;

    /**
     * 实际完工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDate;

    /**
     * 执行事实回传渠道。
     */
    private String dataSource;

    /**
     * 执行状态。
     */
    private String status;
}
