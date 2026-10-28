package com.hk.basicdata.domain.excel;

import com.hk.basicdata.api.enums.ItemMakeOrBuy;
import com.hk.basicdata.api.enums.MaterialCategory;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.BooleanFlag;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.excel.converter.TextExcelConverter;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料主数据导入导出模型。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
@Getter
@Setter
public class ItemExcel {

    /**
     * 物料代码。
     */
    @Excel(name = "物料代码", sort = 1)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 2)
    private String itemName;

    /**
     * 产品组标识。
     */
    @Excel(name = "产品组标识", sort = 3)
    private String productFamilyId;

    /**
     * 产品组编码快照。
     */
    @Excel(name = "产品组编码")
    private String productFamilyCode;

    /**
     * 产品组名称快照。
     */
    @Excel(name = "产品组名称")
    private String productFamilyName;

    /**
     * 物料类别。
     */
    @Excel(name = "物料类别", sort = 4, converter = EnumExcelConverter.class)
    private MaterialCategory itemCategory;

    /**
     * 计量单位编码。
     */
    @Excel(name = "计量单位编码", sort = 5)
    private String uom;

    /**
     * 获取方式。
     */
    @Excel(name = "获取方式", sort = 6, converter = EnumExcelConverter.class)
    private ItemMakeOrBuy makeOrBuy;

    /**
     * 制造周期（天）。
     */
    @Excel(name = "制造周期（天）", sort = 7, converter = NumericExcelConverter.class)
    private Integer mfgLeadTimeDays;

    /**
     * 采购周期（天）。
     */
    @Excel(name = "采购周期（天）", sort = 8, converter = NumericExcelConverter.class)
    private Integer purLeadTimeDays;

    /**
     * 维护有效期起。
     */
    @Excel(name = "维护有效期起", sort = 9, dateFormat = "yyyy-MM-dd")
    private LocalDate maintainValidFrom;

    /**
     * 维护有效期止。
     */
    @Excel(name = "维护有效期止", sort = 10, dateFormat = "yyyy-MM-dd")
    private LocalDate maintainValidTo;

    /**
     * 替代标识。
     */
    @Excel(name = "替代标识", sort = 11, converter = EnumExcelConverter.class, enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String substituteFlag;

    /**
     * 保质期。
     */
    @Excel(name = "保质期", sort = 12)
    private String shelfLife;

    /**
     * 是否启用。
     */
    @Excel(name = "是否启用", sort = 13, converter = EnumExcelConverter.class, enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String enabledFlag;

    /**
     * 虚拟件。
     */
    @Excel(name = "虚拟件", sort = 14, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean phantomFlag;

    /**
     * 包装类型标识。
     */
    @Excel(name = "包装类型标识", sort = 15, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean packagingFlag;

    /**
     * 关键物料。
     */
    @Excel(name = "关键物料", sort = 16, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean criticalItemFlag;

    /**
     * 过期成本率（元/件·天）。
     */
    @Excel(name = "过期成本率（元/件·天）", sort = 17, converter = TextExcelConverter.class)
    private BigDecimal expiryCostRate;

    /**
     * 单位生产成本（元/件）。
     */
    @Excel(name = "单位生产成本（元/件）", sort = 18, converter = TextExcelConverter.class)
    private BigDecimal unitCost;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 19, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 20)
    private String remark;

}





