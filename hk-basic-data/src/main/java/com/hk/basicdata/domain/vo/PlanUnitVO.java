package com.hk.basicdata.domain.vo;

import lombok.Getter;
import lombok.Setter;

import com.hk.common.core.web.domain.BaseVO;

/**
 * 计划单元视图对象。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanUnitVO extends BaseVO {

    /**
     * 计划单元标识。
     */
    private Long id;

    /**
     * 计划单元编号。
     */
    private String planUnitId;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点代码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 建行规则。
     */
    private String growthRule;

    /**
     * 启停状态。
     */
    private String status;
}

