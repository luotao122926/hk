package com.hk.basicdata.material.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料组导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ItemFamilyExcel {

    /**
     * 物料组编码。
     */
    @Excel(name = "物料组编码", sort = 1)
    private String itemFamilyCode;

    /**
     * 物料组名称。
     */
    @Excel(name = "物料组名称", sort = 2)
    private String itemFamilyName;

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


