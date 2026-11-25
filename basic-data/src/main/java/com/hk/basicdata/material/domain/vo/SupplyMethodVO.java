package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 物料供应方法页面返回对象。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Getter
@Setter
public class SupplyMethodVO extends BaseVO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 启停状态。
     */
    private String status;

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
     * BOM版本。
     */
    private String bomVersion;

    /**
     * 标准工艺路线编码。
     */
    private String standardRoutingId;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点编码。
     */
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 方法类型。
     */
    private String methodType;

    /**
     * 来源编码。
     */
    private String sourceCode;

    /**
     * 批量下限。
     */
    private BigDecimal lotSizeMin;

    /**
     * 批量增量。
     */
    private BigDecimal lotSizeInc;

    /**
     * 批量上限。
     */
    private BigDecimal lotSizeMax;

    /**
     * 固定提前期（天）。
     */
    private Integer fixedLeadTimeDays;

    /**
     * 产出率。
     */
    private BigDecimal yieldRate;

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
     * 优先级。
     */
    private Integer methodPriority;

    /**
     * 是否默认。
     */
    private String defaultFlag;
}

