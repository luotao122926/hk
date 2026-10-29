package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 在途库存数据库实体。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
@TableName("in_transit_inventory")
public class InTransitInventory extends BaseEntity {

    /**
     * 技术主键。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 计划单元标识。
     */
    private Long planUnitId;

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
     * 单据类型。
     */
    private String docType;

    /**
     * 单据号。
     */
    private String docNo;

    /**
     * 供应数量。
     */
    private BigDecimal receiptQty;

    /**
     * 预计到期日。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDate;

    /**
     * 供应状态。
     */
    private String receiptStatus;

    /**
     * 启停状态。
     */
    private String status;

}

