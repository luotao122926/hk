package com.hk.basicdata.planning.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 转运路径实体，地点字段保存计划地点编码。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
@Getter
@Setter
@TableName("transfer_path")
public class TransferPath extends BaseEntity {

    /**
     * 来源计划地点标识。
     */
    private Long fromPlanLocationId;

    /**
     * 来源计划地点编码。
     */
    private String fromPlanLocation;

    /**
     * 来源计划地点名称。
     */
    private String fromPlanLocationName;

    /**
     * 终点计划地点标识。
     */
    private Long toPlanLocationId;

    /**
     * 终点计划地点编码。
     */
    private String toPlanLocation;

    /**
     * 终点计划地点名称。
     */
    private String toPlanLocationName;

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
     * 转运时长（天）。
     */
    private BigDecimal transitTimeDays;

    /**
     * 单位转运成本（元/件）。
     */
    private BigDecimal unitTransferCost;

    /**
     * 最小转运批量。
     */
    private BigDecimal minTransferQty;

    /**
     * 最大转运批量。
     */
    private BigDecimal maxTransferQty;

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
}

