package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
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
     * 是否启用。
     */
    @Excel(name = "是否启用", sort = 6, converter = EnumExcelConverter.class,
            enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String enabledFlag;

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


