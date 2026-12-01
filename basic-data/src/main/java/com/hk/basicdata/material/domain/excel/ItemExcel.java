package com.hk.basicdata.material.domain.excel;

import com.hk.basicdata.material.enums.ItemMakeOrBuy;
import com.hk.basicdata.material.enums.ProductType;
import com.hk.basicdata.material.enums.ProcessType;
import com.hk.basicdata.material.enums.MaterialCategory;
import com.hk.basicdata.material.enums.ItemMaterial;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.BooleanFlag;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.enums.ExcelEnumValue;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.excel.converter.TextExcelConverter;
import com.hk.basicdata.material.convert.ItemGroupCountExcelConverter;
import lombok.Getter;
import lombok.Setter;

import com.hk.common.core.utils.DateUtils;
import java.math.BigDecimal;
import java.time.LocalDate;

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
     * 图号。
     */
    @Excel(name = "图号", sort = 30)
    private String drawingNo;

    /**
     * 产品类型。
     */
    @Excel(name = "产品类型", sort = 31, converter = EnumExcelConverter.class, enumClass = ProductType.class)
    private ProductType productType;

    /**
     * 工艺类型。
     */
    @Excel(name = "工艺类型", sort = 32, converter = EnumExcelConverter.class, enumClass = ProcessType.class)
    private ProcessType processType;

    /**
     * 规格。
     */
    @Excel(name = "规格", sort = 33)
    private String specification;

    /**
     * 型号。
     */
    @Excel(name = "型号", sort = 34)
    private String model;

    /**
     * 单件重量。
     */
    @Excel(name = "单件重量", sort = 35, converter = NumericExcelConverter.class)
    private BigDecimal unitWeight;

    /**
     * 材料。
     */
    @Excel(name = "材料", sort = 36, converter = EnumExcelConverter.class, enumClass = ItemMaterial.class)
    private ItemMaterial material;

    /**
     * 组数。
     */
    @Excel(name = "组数", sort = 37, converter = ItemGroupCountExcelConverter.class)
    private Integer groupCount;

    /**
     * 合格率。
     */
    @Excel(name = "合格率", sort = 38, converter = NumericExcelConverter.class)
    private BigDecimal yieldRate;

    /**
     * 订单可串。
     */
    @Excel(name = "订单可串", sort = 39, converter = EnumExcelConverter.class, enumClass = YesOrNo.class)
    private String orderMergeFlag;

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
     * 产品大类编码快照。
     */
    @Excel(name = "产品大类编码")
    private String itemFamilyCode;

    /**
     * 产品大类名称快照。
     */
    @Excel(name = "产品大类名称", type = Excel.Type.EXPORT)
    private String itemFamilyName;

    /**
     * 物料类型。
     */
    @Excel(name = "物料类型", sort = 4, converter = EnumExcelConverter.class)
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
    @Excel(name = "维护有效期起", sort = 9, dateFormat = DateUtils.YYYY_MM_DD)
    private LocalDate maintainValidFrom;

    /**
     * 维护有效期止。
     */
    @Excel(name = "维护有效期止", sort = 10, dateFormat = DateUtils.YYYY_MM_DD)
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
     * 虚拟件。
     */
    @Excel(name = "虚拟件", sort = 13, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean phantomFlag;

    /**
     * 包装类型标识。
     */
    @Excel(name = "包装类型标识", sort = 14, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean packagingFlag;

    /**
     * 关键物料。
     */
    @Excel(name = "关键物料", sort = 15, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean criticalItemFlag;

    /**
     * 过期成本率（元/件·天）。
     */
    @Excel(name = "过期成本率（元/件·天）", sort = 16, converter = TextExcelConverter.class)
    private BigDecimal expiryCostRate;

    /**
     * 单位生产成本（元/件）。
     */
    @Excel(name = "单位生产成本（元/件）", sort = 17, converter = TextExcelConverter.class)
    private BigDecimal unitCost;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 18, type = Excel.Type.EXPORT, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 19, type = Excel.Type.EXPORT)
    private String remark;

}





