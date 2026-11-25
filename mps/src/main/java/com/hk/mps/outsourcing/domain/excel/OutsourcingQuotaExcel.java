package com.hk.mps.outsourcing.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.outsourcing.enums.OutsourcingQuotaUnit;
import java.util.Date;

/**
 * 外协限额导入导出行。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
public class OutsourcingQuotaExcel {

    /**
     * 公司编码，来源为生产组织编码。
     */
    @Excel(name = "公司编码", sort = 1)
    private String companyCode;

    /**
     * 公司名称，保存生产组织名称快照。
     */
    @Excel(name = "公司名称", sort = 2, type = Excel.Type.EXPORT)
    private String companyName;

    /**
     * 单月外协数量上限。
     */
    @Excel(name = "单月上限", sort = 3)
    private BigDecimal monthlyLimit;

    /**
     * 数量单位编码。
     */
    @Excel(name = "单位", sort = 4, converter = EnumExcelConverter.class, enumClass = OutsourcingQuotaUnit.class)
    private String unit;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 5, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 6, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 7, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 8, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 9, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}
