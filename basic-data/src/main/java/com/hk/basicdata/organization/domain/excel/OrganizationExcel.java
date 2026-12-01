package com.hk.basicdata.organization.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.basicdata.organization.enums.OrganizationType;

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
    @Excel(name = "组织编码", sort = 1)
    private String orgCode;

    /**
     * 组织名称。
     */
    @Excel(name = "组织名称", sort = 2)
    private String orgName;

    /**
     * 组织类型，导入支持中文名称及英文编码。
     */
    @Excel(name = "组织类型", sort = 3, converter = EnumExcelConverter.class, enumClass = OrganizationType.class)
    private String orgType;

    /**
     * 上级组织编码，根组织为空。
     */
    @Excel(name = "上级组织编码", sort = 4)
    private String parentOrgCode;

    /**
     * 上级组织名称快照。
     */
    @Excel(name = "上级组织名称")
    private String parentOrgName;

    /**
     * 组织层级。
     */
    @Excel(name = "层级", sort = 5)
    private Integer orgLevel;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 6, type = Excel.Type.EXPORT)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 7, type = Excel.Type.EXPORT)
    private String remark;

}


