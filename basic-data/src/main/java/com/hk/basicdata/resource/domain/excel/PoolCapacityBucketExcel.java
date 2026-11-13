package com.hk.basicdata.resource.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.planning.enums.PlanBucketGranularity;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 池产能桶独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
public class PoolCapacityBucketExcel {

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
     * 时桶起始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "时桶起始日期", sort = 3, dateFormat = "yyyy-MM-dd")
    private LocalDate bucketStartDate;

    /**
     * 时桶粒度。
     */
    @Excel(name = "时桶粒度", sort = 4, converter = EnumExcelConverter.class, enumClass = PlanBucketGranularity.class)
    private String bucketGranularity;

    /**
     * 可用量（小时）。
     */
    @Excel(name = "可用量（小时）", sort = 5)
    private BigDecimal availableHours;

    /**
     * 来源。
     */
    @Excel(name = "来源", sort = 6)
    private String sourceType;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 8)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 10)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;

}
