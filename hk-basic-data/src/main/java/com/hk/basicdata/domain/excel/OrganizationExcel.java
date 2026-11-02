package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class OrganizationExcel {

    /**
     * 组织编码。
     */
    @Excel(name = "组织编码", sort = 2)
    private String orgCode;

    /**
     * 组织名称。
     */
    @Excel(name = "组织名称", sort = 3)
    private String orgName;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 5)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 6)
    private String remark;
}


