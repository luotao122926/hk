package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料主数据导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ItemExcel {

    /**
     * 序号。
     */
    @Excel(name = "物料编码", sort = 2)
    private String materialCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 3)
    private String materialName;

    /**
     * 产品组编码。
     */
    @Excel(name = "产品组编码", sort = 5)
    private String productGroupCode;

    /**
     * 制造属性。
     */
    @Excel(name = "制造属性", sort = 7)
    private String manufacturingEnabled;

    /**
     * 采购属性。
     */
    @Excel(name = "采购属性", sort = 8)
    private String purchasingEnabled;

    /**
     * 物料类别。
     */
    @Excel(name = "物料类别", converter = EnumExcelConverter.class,
            args = {"com.hk.common.core.enums.MaterialCategory"}, sort = 9)
    private String materialCategory;

    /**
     * 计量单位。
     */
    @Excel(name = "计量单位", sort = 10)
    private String unit;

    /**
     * 等级。
     */
    @Excel(name = "等级", converter = NumericExcelConverter.class, sort = 11)
    private Integer grade;

    /**
     * 包装类型。
     */
    @Excel(name = "制造周期", converter = NumericExcelConverter.class, sort = 13)
    private Integer manufacturingCycle;

    /**
     * 制造周期。
     */
    @Excel(name = "采购周期", converter = NumericExcelConverter.class, sort = 14)
    private Integer purchasingCycle;

    /**
     * 自定义规格。
     */
    @Excel(name = "自定义规格", sort = 16)
    private String customSpecEnabled;

    /**
     * 优先级。
     */
    @Excel(name = "优先级", converter = NumericExcelConverter.class, sort = 17)
    private Integer priority;

    /**
     * 有效期开始时间。
     */
    @Excel(name = "有效期开始时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 18)
    private LocalDateTime validStartTime;

    /**
     * 数据状态。
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class,
            args = {"com.hk.common.core.enums.CommonStatus"}, sort = 20)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 21)
    private String remark;
}





