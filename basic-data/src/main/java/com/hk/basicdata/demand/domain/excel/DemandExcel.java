package com.hk.basicdata.demand.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 其他需求导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class DemandExcel {

    /**
     * 需求行编号。
     */
    @Excel(name = "需求行编号", sort = 1)
    private String demandRowId;

    /**
     * 计划单元标识。
     */
    @Excel(name = "计划单元标识", sort = 2)
    private Long planUnitId;

    /**
     * 需求版本。
     */
    @Excel(name = "需求版本", sort = 3)
    private String demandVersion;

    /**
     * 需求开始时间。
     */
    @Excel(name = "需求开始时间", sort = 4, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDate;

    /**
     * 需求完成时间。
     */
    @Excel(name = "需求完成时间", sort = 5, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDate;

    /**
     * 需求数量。
     */
    @Excel(name = "需求数量", sort = 6)
    private BigDecimal demandQty;

    /**
     * 客户信息。
     */
    @Excel(name = "客户信息", sort = 7)
    private String customerRef;

    /**
     * 优先级。
     */
    @Excel(name = "优先级", sort = 8)
    private Integer priority;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 9, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 10)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 12)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 13, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 14)
    private String remark;
}
