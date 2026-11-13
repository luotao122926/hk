package com.hk.basicdata.organization.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 产线导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ProductionLineExcel {

    /**
     * 产线编码。
     */
    @Excel(name = "产线编码", sort = 2)
    private String lineCode;

    /**
     * 产线名称。
     */
    @Excel(name = "产线名称", sort = 3)
    private String lineName;

    /**
     * 组织编码。
     */
    @Excel(name = "组织编码", sort = 5)
    private String orgCode;

    /**
     * 组织名称。
     */
    @Excel(name = "组织名称", sort = 6)
    private String orgName;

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


