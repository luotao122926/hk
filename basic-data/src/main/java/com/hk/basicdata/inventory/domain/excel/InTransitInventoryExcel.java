package com.hk.basicdata.inventory.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.inventory.enums.InTransitInventoryDocType;
import com.hk.basicdata.inventory.enums.InTransitInventoryReceiptStatus;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 在途库存独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
public class InTransitInventoryExcel {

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
     * 单据类型。
     */
    @Excel(name = "单据类型", sort = 6, converter = EnumExcelConverter.class, enumClass = InTransitInventoryDocType.class)
    private String docType;

    /**
     * 单据号。
     */
    @Excel(name = "单据号", sort = 7)
    private String docNo;

    /**
     * 供应数量。
     */
    @Excel(name = "供应数量", sort = 8)
    private BigDecimal receiptQty;

    /**
     * 预计到期日。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "预计到期日", sort = 9, dateFormat = "yyyy-MM-dd")
    private LocalDate expectedDate;

    /**
     * 供应状态。
     */
    @Excel(name = "供应状态", sort = 10, converter = EnumExcelConverter.class, enumClass = InTransitInventoryReceiptStatus.class)
    private String receiptStatus;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 11, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 12)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 13)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 14)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 15)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 16)
    private String remark;

}

