package com.hk.basicdata.resource.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消耗矩阵独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
public class PoolItemMatrixExcel {

    /**
     * 资源池编码。
     */
    @Excel(name = "资源池编码", sort = 1)
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Excel(name = "资源池名称", sort = 2)
    private String poolName;

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 3)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 4)
    private String itemName;

    /**
     * 单件标准工时。
     */
    @Excel(name = "单件标准工时", sort = 5)
    private BigDecimal stdHoursPerUnit;

    /**
     * 准备时间。
     */
    @Excel(name = "准备时间", sort = 6)
    private BigDecimal setupTime;

    /**
     * 良率。
     */
    @Excel(name = "良率", sort = 7)
    private BigDecimal yieldRate;

    /**
     * 换型成本。
     */
    @Excel(name = "换型成本", sort = 8)
    private BigDecimal changeoverCost;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 9, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 10)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 12)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 13, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 14)
    private String remark;

}
