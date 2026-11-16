package com.hk.basicdata.material.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料规格导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ItemSpecificationExcel {

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 3)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 4)
    private String itemName;

    /**
     * 物料类型。
     */
    @Excel(name = "物料类型", sort = 5)
    private String materialType;

    /**
     * 物料来源。
     */
    @Excel(name = "物料来源", sort = 6)
    private String materialSource;

    /**
     * 规格。
     */
    @Excel(name = "规格", sort = 7)
    private String specification;

    /**
     * 规格数据。
     */
    @Excel(name = "规格数据", sort = 8)
    private String specificationData;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 9)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}


