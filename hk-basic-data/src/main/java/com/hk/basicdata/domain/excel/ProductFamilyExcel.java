package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.YesOrNo;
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
    @Excel(name = "产品组编码", sort = 2)
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    @Excel(name = "产品组名称", sort = 3)
    private String productFamilyName;

    /**
     * 聚合层级，取值为1至99的整数。
     */
    @Excel(name = "聚合层级", sort = 4)
    private Integer aggLevel;

    /**
     * 是否启用。
     */
    @Excel(name = "是否启用", sort = 5, converter = EnumExcelConverter.class,
            enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String enabledFlag;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 6)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 7)
    private String remark;
}


