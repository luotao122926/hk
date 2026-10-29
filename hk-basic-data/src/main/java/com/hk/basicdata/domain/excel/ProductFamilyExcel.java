package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ProductFamilyExcel {

    /**
     * 产品组编码。
     */
    @Excel(name = "产品组编码", sort = 1)
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    @Excel(name = "产品组名称", sort = 2)
    private String productFamilyName;

    /**
     * 聚合层级，取值为1至99的整数。
     */
    @Excel(name = "聚合层级", sort = 3)
    private Integer aggLevel;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 4)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 5)
    private String remark;
}


