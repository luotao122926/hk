package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * BOM导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class BomExcel {

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 1)
    private String materialCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 2)
    private String materialName;

    /**
     * 父件编码。
     */
    @Excel(name = "父件编码", sort = 3)
    private String parentMaterialCode;

    /**
     * 父件名称。
     */
    @Excel(name = "父件名称", sort = 4)
    private String parentMaterialName;

    /**
     * BOM用量。
     */
    @Excel(name = "数量", converter = NumericExcelConverter.class, sort = 5)
    private BigDecimal quantity;

    /**
     * 是否虚拟件。
     */
    @Excel(name = "是否虚拟件", sort = 6)
    private String virtualPart;

    /**
     * 版本号。
     */
    @Excel(name = "版本号", sort = 7)
    private String version;

    /**
     * 启用状态。
     */
    @Excel(name = "状态", sort = 8)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 9)
    private String remark;
}





