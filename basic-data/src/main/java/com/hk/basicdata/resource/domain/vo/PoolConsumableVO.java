package com.hk.basicdata.resource.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资源池耗材消耗视图对象。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Getter
@Setter
public class PoolConsumableVO extends BaseVO {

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
    private String consumableItemCode;

    /**
     * 耗材备件名称。
     */
    private String consumableItemName;

    /**
     * 消耗基数类型。
     */
    private String consumptionBaseType;

    /**
     * 消耗系数。
     */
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
     * 启停状态。
     */
    private String status;

}
