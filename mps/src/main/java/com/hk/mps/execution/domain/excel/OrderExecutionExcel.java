package com.hk.mps.execution.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.TextExcelConverter;
import com.hk.mps.execution.enums.OrderExecutionStatus;
import com.hk.mps.execution.enums.OrderExecutionDataSource;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单行执行导入导出模型，使用订单行标识定位来源并回填业务快照。
 *
 * @author hk
 * @date 2026-11-09 16:00:00
 */
@Getter
@Setter
public class OrderExecutionExcel {

    /**
     * 订单编码。
     */
    @Excel(name = "订单编码", sort = 1, type = Excel.Type.EXPORT)
    private String orderCode;

    /**
     * 订单行号。
     */
    @Excel(name = "订单行号", sort = 2, type = Excel.Type.EXPORT)
    private String orderLineNo;

    /**
     * 物料编码快照。
     */
    @Excel(name = "物料编码快照", sort = 3, type = Excel.Type.EXPORT)
    private String itemCode;

    /**
     * 物料名称快照。
     */
    @Excel(name = "物料名称快照", sort = 4, type = Excel.Type.EXPORT)
    private String itemName;

    /**
     * 计划地点编码快照。
     */
    @Excel(name = "计划地点编码快照", sort = 5, type = Excel.Type.EXPORT)
    private String planLocationCode;

    /**
     * 计划地点名称快照。
     */
    @Excel(name = "计划地点名称快照", sort = 6, type = Excel.Type.EXPORT)
    private String planLocationName;

    /**
     * 累计实际完成数量。
     */
    @Excel(name = "实际完成数量", sort = 7, converter = TextExcelConverter.class, prompt = "最多20位非负整数，请使用文本格式录入")
    private BigDecimal actualCompletedQty;

    /**
     * 实际开工日期。
     */
    @Excel(name = "实际开工日期", sort = 9, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualStartDate;

    /**
     * 预计完工日期。
     */
    @Excel(name = "预计完工日期", sort = 10, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expectedFinishDate;

    /**
     * 实际完工日期。
     */
    @Excel(name = "实际完工日期", sort = 11, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date actualFinishDate;

    /**
     * 执行事实回传渠道。
     */
    @Excel(name = "执行事实回传渠道", sort = 12, converter = EnumExcelConverter.class, enumClass = OrderExecutionDataSource.class)
    private String dataSource;

    /**
     * 执行状态。
     */
    @Excel(name = "执行状态", sort = 13, converter = EnumExcelConverter.class, enumClass = OrderExecutionStatus.class)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 14)
    private String remark;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss", type = Excel.Type.EXPORT)
    private Date createTime;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss", type = Excel.Type.EXPORT)
    private Date updateTime;

    /**
     * 来源客户订单行标识，导入时必须提供，以文本格式录入技术主键。
     */
    @Excel(name = "订单行ID", sort = 0, converter = TextExcelConverter.class)
    private Long orderLineId;

    /**
     * 计划单元查询标识。
     */
    private Long planUnitId;

    /**
     * 执行记录查询标识。
     */
    private Long id;

}
