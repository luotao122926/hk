package com.hk.mps.outsourcing.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.outsourcing.enums.OutsourcingQuotaUnit;
import com.hk.mps.outsourcing.enums.OutsourcingCapacityType;
import com.hk.mps.outsourcing.excel.CapacityValueExcelConverter;
import java.util.Date;

/**
 * 外协产能导入导出行。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Getter
@Setter
public class OutsourcingCapacityExcel {

    /**
     * 厂家编码快照。
     */
    @Excel(name = "厂家编码", sort = 1)
    private String supplierCode;

    /**
     * 厂家名称快照。
     */
    @Excel(name = "厂家名称", sort = 2, type = Excel.Type.EXPORT)
    private String supplierName;

    /**
     * 厂家所属组织编码快照，导入时用于区分重码厂家。
     */
    @Excel(name = "厂家组织编码", sort = 3)
    private String supplierOrgCode;

    /**
     * 厂家所属组织名称快照。
     */
    @Excel(name = "厂家组织名称", sort = 4, type = Excel.Type.EXPORT)
    private String supplierOrgName;

    /**
     * 产能类型枚举编码。
     */
    @Excel(name = "产能类型", sort = 5, converter = EnumExcelConverter.class, enumClass = OutsourcingCapacityType.class)
    private String capacityType;

    /**
     * 每日产能数量，无限产能为空。
     */
    @Excel(name = "产能值（天）", sort = 6, converter = CapacityValueExcelConverter.class)
    private BigDecimal capacityValue;

    /**
     * 产能计量单位，无限产能为空。
     */
    @Excel(name = "单位", sort = 7, converter = EnumExcelConverter.class, enumClass = OutsourcingQuotaUnit.class)
    private String unit;

    /**
     * 交付周期天数，零表示当天。
     */
    @Excel(name = "周期（天）", sort = 8)
    private Integer leadTimeDays;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 9, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 10, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 11, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 12, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 13, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 14)
    private String remark;
}
