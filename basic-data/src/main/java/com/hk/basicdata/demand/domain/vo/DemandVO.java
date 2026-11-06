package com.hk.basicdata.demand.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 其他需求视图对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class DemandVO extends BaseVO {

    /**
     * 其他需求标识。
     */
    private Long id;

    /**
     * 需求行编号。
     */
    private String demandRowId;

    /**
     * 计划单元标识。
     */
    private Long planUnitId;

    /**
     * 需求版本。
     */
    private String demandVersion;

    /**
     * 需求开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDate;

    /**
     * 需求完成时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDate;

    /**
     * 需求数量。
     */
    private BigDecimal demandQty;

    /**
     * 客户信息。
     */
    private String customerRef;

    /**
     * 优先级。
     */
    private Integer priority;

    /**
     * 数据状态。
     */
    private String status;
}
