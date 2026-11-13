package com.hk.basicdata.organization.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 仓库导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class WarehouseExcel {

    /**
     * 仓库编码。
     */
    @Excel(name = "仓库编码", sort = 2)
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    @Excel(name = "仓库名称", sort = 3)
    private String warehouseName;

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
     * 仓库地址。
     */
    @Excel(name = "仓库地址", sort = 7)
    private String warehouseAddress;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 8)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 9)
    private String remark;
}


