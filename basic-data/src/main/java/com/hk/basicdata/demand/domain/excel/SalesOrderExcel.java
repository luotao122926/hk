package com.hk.basicdata.demand.domain.excel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.BooleanFlag;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 客户订单行导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class SalesOrderExcel {

    /**
     * 订单编码。
     */
    @Excel(name = "订单编码", sort = 1)
    private String orderCode;

    /**
     * 订单行号，同一订单编码内唯一。
     */
    @Excel(name = "订单行号", sort = 2)
    private String orderLineNo;

    /**
     * 客户编码。
     */
    @Excel(name = "客户编码", sort = 3)
    private String customerCode;

    /**
     * 客户名称。
     */
    @Excel(name = "客户名称", sort = 4)
    private String customerName;

    /**
     * 计划单元标识。
     */
    @Excel(name = "计划单元标识", sort = 5)
    private Long planUnitId;

    /**
     * 订单数量。
     */
    @Excel(name = "订单数量", sort = 6)
    private BigDecimal orderQty;

    /**
     * 交付日期。
     */
    @Excel(name = "交付日期", sort = 7, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryDate;

    /**
     * 优先级。
     */
    @Excel(name = "优先级", sort = 8)
    private Integer priority;

    /**
     * 是否接受提前。
     */
    @Excel(name = "是否接受提前", sort = 9, converter = EnumExcelConverter.class, enumClass = BooleanFlag.class)
    private Boolean acceptEarlyFlag;

    /**
     * 提前交付时长。
     */
    @Excel(name = "提前交付时长", sort = 10)
    private Integer earlyToleranceDays;

    /**
     * 延迟交付时长。
     */
    @Excel(name = "延迟交付时长", sort = 11)
    private Integer lateToleranceDays;

    /**
     * 延迟成本率。
     */
    @Excel(name = "延迟成本率", sort = 12)
    private BigDecimal delayCostRate;

    /**
     * 客户订单号。
     */
    @Excel(name = "客户订单号", sort = 13)
    private String customerOrderNo;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 14, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 15)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 16, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 17)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 18, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 19)
    private String remark;
}
