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
 * 在制库存数据库实体。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
@TableName("wip_inventory")
public class WipInventory extends BaseEntity {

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
     * 在制数量。
     */
    private BigDecimal wipQty;

    /**
     * 预计完工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedCompletionDate;

    /**
     * 在制状态。
     */
    private String wipStatus;

    /**
     * 来源生产订单号。
     */
    private String sourceProdOrderNo;

    /**
     * 启停状态。
     */
    private String status;

}

