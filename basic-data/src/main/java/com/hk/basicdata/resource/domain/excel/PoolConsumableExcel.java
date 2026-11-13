package com.hk.basicdata.resource.domain.excel;

import com.hk.basicdata.resource.enums.ConsumptionBaseType;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 资源池耗材消耗独立导入导出模型，不包含技术主键。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Getter
@Setter
public class PoolConsumableExcel {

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
     * 产出物料编码。
     */
    @Excel(name = "产出物料编码", sort = 3)
    private String outputItemCode;

    /**
     * 产出物料名称。
     */
    @Excel(name = "产出物料名称", sort = 4)
    private String outputItemName;

    /**
     * 耗材备件编码。
     */
    @Excel(name = "耗材备件编码", sort = 5)
    private String consumableItemCode;

    /**
     * 耗材备件名称。
     */
    @Excel(name = "耗材备件名称", sort = 6)
    private String consumableItemName;

    /**
     * 消耗基数类型。
     */
    @Excel(name = "消耗基数类型", sort = 7, converter = EnumExcelConverter.class, enumClass = ConsumptionBaseType.class)
    private String consumptionBaseType;

    /**
     * 消耗系数。
     */
    @Excel(name = "消耗系数", sort = 8)
    private BigDecimal consumptionRate;

    /**
     * 生效日期起。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期起", sort = 9, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 生效日期止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生效日期止", sort = 10, dateFormat = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 11, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 12)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 13, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 14)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 15, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 16)
    private String remark;

}
