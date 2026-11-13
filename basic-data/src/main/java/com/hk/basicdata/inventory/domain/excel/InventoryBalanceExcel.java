package com.hk.basicdata.inventory.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.inventory.enums.InventoryType;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 库存余额独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
public class InventoryBalanceExcel {

    /**
     * 计划单元标识。
     */
    @Excel(name = "计划单元标识", sort = 1)
    private Long planUnitId;

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 2)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 3)
    private String itemName;

    /**
     * 计划地点代码。
     */
    @Excel(name = "计划地点代码", sort = 4)
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @Excel(name = "计划地点名称", sort = 5)
    private String planLocationName;

    /**
     * 仓库代码。
     */
    @Excel(name = "仓库代码", sort = 6)
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    @Excel(name = "仓库名称", sort = 7)
    private String warehouseName;

    /**
     * 所属组织编码。
     */
    @Excel(name = "所属组织编码", sort = 8)
    private String orgCode;

    /**
     * 所属组织名称。
     */
    @Excel(name = "所属组织名称", sort = 9)
    private String orgName;

    /**
     * 批次号。
     */
    @Excel(name = "批次号", sort = 10)
    private String lotNo;

    /**
     * 保质期至。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "保质期至", sort = 11, dateFormat = "yyyy-MM-dd")
    private LocalDate shelfLifeUntil;

    /**
     * 库存数量。
     */
    @Excel(name = "库存数量", sort = 12)
    private BigDecimal onHandQty;

    /**
     * 已分配量。
     */
    @Excel(name = "已分配量", sort = 13)
    private BigDecimal allocatedQty;

    /**
     * 库存类型。
     */
    @Excel(name = "库存类型", sort = 14, converter = EnumExcelConverter.class, enumClass = InventoryType.class)
    private String inventoryType;

    /**
     * 库存上限。
     */
    @Excel(name = "库存上限", sort = 15)
    private BigDecimal inventoryUpperLimit;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 16, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 17)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 18)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 19)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 20)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 21)
    private String remark;

}

