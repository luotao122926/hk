package com.hk.basicdata.inventory.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.inventory.enums.WipStatus;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 在制库存独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
public class WipInventoryExcel {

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
     * 在制数量。
     */
    @Excel(name = "在制数量", sort = 6)
    private BigDecimal wipQty;

    /**
     * 预计完工日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "预计完工日期", sort = 7, dateFormat = "yyyy-MM-dd")
    private LocalDate expectedCompletionDate;

    /**
     * 在制状态。
     */
    @Excel(name = "在制状态", sort = 8, converter = EnumExcelConverter.class, enumClass = WipStatus.class)
    private String wipStatus;

    /**
     * 来源生产订单号。
     */
    @Excel(name = "来源生产订单号", sort = 9)
    private String sourceProdOrderNo;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 10, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 11)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 12)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 13)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 14)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 15)
    private String remark;

}

