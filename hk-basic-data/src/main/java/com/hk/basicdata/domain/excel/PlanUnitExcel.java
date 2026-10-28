package com.hk.basicdata.domain.excel;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.enums.PlanUnitGrowthRule;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;

/**
 * 计划单元独立导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanUnitExcel {

    /**
     * 计划单元编号。
     */
    @Excel(name = "计划单元编号", sort = 1)
    private String planUnitId;

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 2)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 3)
    private String itemName;

    /**
     * 计划地点代码。
     */
    @Excel(name = "计划地点代码", sort = 4)
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @Excel(name = "计划地点名称", sort = 5)
    private String planLocationName;

    /**
     * 建行规则。
     */
    @Excel(name = "建行规则", converter = EnumExcelConverter.class, enumClass = PlanUnitGrowthRule.class, sort = 6)
    private String growthRule;

    /**
     * 启停状态。
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class, enumClass = CommonStatus.class, sort = 7)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 8)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 9)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 10)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 11)
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;
}

