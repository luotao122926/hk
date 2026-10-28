package com.hk.demand.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * 客户信息导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class CustomerExcel {

    /**
     * 客户编码。
     */
    @Excel(name = "客户编码", sort = 1)
    private String customerCode;

    /**
     * 客户名称。
     */
    @Excel(name = "客户名称", sort = 2)
    private String customerName;

    /**
     * 客户等级。
     */
    @Excel(name = "客户等级", sort = 3)
    private String customerGrade;

    /**
     * 是否启用。
     */
    @Excel(name = "是否启用", sort = 4, converter = EnumExcelConverter.class, enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String enabledFlag;

    /**
     * 联系方式。
     */
    @Excel(name = "联系方式", sort = 5)
    private String contactPhone;

    /**
     * 客户地址。
     */
    @Excel(name = "客户地址", sort = 6)
    private String address;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 8)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 10)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;
}
