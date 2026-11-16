package com.hk.basicdata.supplier.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.supplier.enums.SupplierType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 供应商导入导出模型。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Getter
@Setter
public class SupplierExcel {

    /**
     * 供应商唯一编码。
     */
    @Excel(name = "供应商编码", sort = 1)
    private String supplierCode;

    /**
     * 供应商名称。
     */
    @Excel(name = "供应商名称", sort = 2)
    private String supplierName;

    /**
     * 供应商类别。
     */
    @Excel(name = "供应商类别", sort = 3, converter = EnumExcelConverter.class, enumClass = SupplierType.class)
    private String supplierType;

    /**
     * 供应商等级，仅作为管理属性。
     */
    @Excel(name = "供应商等级", sort = 4)
    private String supplierGrade;

    /**
     * 所属组织编码快照，可空。
     */
    @Excel(name = "所属组织编码", sort = 5)
    private String orgCode;

    /**
     * 所属组织名称快照，可空。
     */
    @Excel(name = "所属组织名称", sort = 6, type = Excel.Type.EXPORT)
    private String orgName;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 8, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 9, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 10, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 11, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;

}
