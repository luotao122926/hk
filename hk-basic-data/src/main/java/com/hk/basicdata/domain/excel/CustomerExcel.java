package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.SensitiveExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 客户导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class CustomerExcel {

    /**
     * 客户编码。
     */
    @Excel(name = "客户编码", sort = 2)
    private String customerCode;

    /**
     * 客户名称。
     */
    @Excel(name = "客户名称", sort = 3)
    private String customerName;

    /**
     * 客户等级。
     */
    @Excel(name = "客户等级", sort = 4)
    private String customerLevel;

    /**
     * 联系方式。
     */
    @Excel(name = "联系方式", converter = SensitiveExcelConverter.class,
            args = {"PHONE"}, sort = 5)
    private String contactPhone;

    /**
     * 客户地址。
     */
    @Excel(name = "地址", sort = 6)
    private String address;

    /**
     * 启用状态。
     */
    @Excel(name = "状态", sort = 7)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 8)
    private String remark;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 9)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 10)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 11)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 12)
    private Date updateTime;
}

