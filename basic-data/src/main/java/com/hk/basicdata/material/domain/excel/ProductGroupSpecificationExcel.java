package com.hk.basicdata.material.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组规格导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ProductGroupSpecificationExcel {

    /**
     * 产品组编码。
     */
    @Excel(name = "产品组编码", sort = 3)
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    @Excel(name = "产品组名称", sort = 4)
    private String productGroupName;

    /**
     * 规格。
     */
    @Excel(name = "规格", sort = 5)
    private String specification;

    /**
     * 规格数据。
     */
    @Excel(name = "规格数据", sort = 6)
    private String specificationData;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 7)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 8)
    private String remark;
}


