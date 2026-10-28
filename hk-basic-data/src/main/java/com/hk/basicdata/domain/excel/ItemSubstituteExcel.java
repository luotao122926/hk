package com.hk.basicdata.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

/**
 * 替代料导入导出模型。
 *
 * @author hk
 * @date 2026-10-27 14:30:00
 */
@Getter
@Setter
public class ItemSubstituteExcel {

    /**
     * 主物料代码。
     */
    @Excel(name = "主物料代码", sort = 1)
    private String primaryItemCode;

    /**
     * 主物料名称快照。
     */
    @Excel(name = "主物料名称")
    private String primaryItemName;

    /**
     * 替代物料代码。
     */
    @Excel(name = "替代物料代码", sort = 2)
    private String substituteItemCode;

    /**
     * 替代物料名称快照。
     */
    @Excel(name = "替代物料名称")
    private String substituteItemName;

    /**
     * 优先序，数值越小越优先。
     */
    @Excel(name = "优先序", sort = 3)
    private Integer altPriority;

    /**
     * 用量比例，必须大于零。
     */
    @Excel(name = "用量比例", sort = 4)
    private BigDecimal drawQty;

    /**
     * 需求用法字典编码。
     */
    @Excel(name = "需求用法字典编码", sort = 5)
    private String dmdUsageRule;

    /**
     * 生效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期", sort = 6, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 失效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "失效日期", sort = 7, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 是否启用，取值为是或否。
     */
    @Excel(name = "是否启用", sort = 8, converter = EnumExcelConverter.class,
            enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String enabledFlag;

    /**
     * 替代附加成本，允许为空。
     */
    @Excel(name = "替代附加成本", sort = 9)
    private BigDecimal subExtraCost;

    /**
     * 数据状态。
     */
    @Excel(name = "状态", sort = 10)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 11)
    private String remark;

}


