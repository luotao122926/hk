package com.hk.basicdata.material.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesNoFlag;
import com.hk.basicdata.material.enums.SupplyMethodType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 物料供应方法独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Getter
@Setter
public class SupplyMethodExcel {

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 1)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 2)
    private String itemName;

    /**
     * BOM版本。
     */
    @Excel(name = "BOM版本", sort = 3)
    private String bomVersion;

    /**
     * 标准工艺路线编码。
     */
    @Excel(name = "标准工艺路线编码", sort = 4)
    private String standardRoutingId;

    /**
     * 计划地点编码。
     */
    @Excel(name = "计划地点编码", sort = 5)
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @Excel(name = "计划地点名称", sort = 6)
    private String planLocationName;

    /**
     * 方法类型。
     */
    @Excel(name = "方法类型", sort = 7, converter = EnumExcelConverter.class, enumClass = SupplyMethodType.class)
    private String methodType;

    /**
     * 来源编码。
     */
    @Excel(name = "来源编码", sort = 8)
    private String sourceCode;

    /**
     * 批量下限。
     */
    @Excel(name = "批量下限", sort = 9)
    private BigDecimal lotSizeMin;

    /**
     * 批量增量。
     */
    @Excel(name = "批量增量", sort = 10)
    private BigDecimal lotSizeInc;

    /**
     * 批量上限。
     */
    @Excel(name = "批量上限", sort = 11)
    private BigDecimal lotSizeMax;

    /**
     * 固定提前期（天）。
     */
    @Excel(name = "固定提前期（天）", sort = 12)
    private Integer fixedLeadTimeDays;

    /**
     * 产出率。
     */
    @Excel(name = "产出率", sort = 13)
    private BigDecimal yieldRate;

    /**
     * 生效日期起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期起", sort = 14, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效日期止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期止", sort = 15, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 优先级。
     */
    @Excel(name = "优先级", sort = 16)
    private Integer methodPriority;

    /**
     * 是否默认。
     */
    @Excel(name = "是否默认", sort = 17, converter = EnumExcelConverter.class, enumClass = YesNoFlag.class)
    private String defaultFlag;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 18, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 19)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 20)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 21)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 22)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 23)
    private String remark;
}

