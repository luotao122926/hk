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
 * 库存余额数据库实体。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
@TableName("inventory_balance")
public class InventoryBalance extends BaseEntity {

    /**
     * 业务字典类型编码。
     */
    public static final String INVENTORY_TYPE_DICT = "inventory_type";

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
     * 仓库标识。
     */
    private Long warehouseId;

    /**
     * 仓库代码。
     */
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    private String warehouseName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码。
     */
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 批次号。
     */
    private String lotNo;

    /**
     * 保质期至。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate shelfLifeUntil;

    /**
     * 库存数量。
     */
    private BigDecimal onHandQty;

    /**
     * 已分配量。
     */
    private BigDecimal allocatedQty;

    /**
     * 库存类型。
     */
    private String inventoryType;

    /**
     * 库存上限。
     */
    private BigDecimal inventoryUpperLimit;

    /**
     * 启停状态。
     */
    private String status;

}

