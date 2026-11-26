package com.hk.mps.routing.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import java.util.Date;

/**
 * 物料工艺路线导入导出行。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Getter
@Setter
public class ItemRoutingStageExcel {

    /**
     * 物料编码，来源物料主数据。
     */
    @Excel(name = "物料编码", sort = 1)
    private String itemCode;

    /**
     * 物料名称快照。
     */
    @Excel(name = "物料名称", sort = 2, type = Excel.Type.EXPORT)
    private String itemName;

    /**
     * 工艺路线版本，同一物料可维护多个版本。
     */
    @Excel(name = "工艺路线版本", sort = 3)
    private String routingVersion;

    /**
     * 工艺段编码，来源工艺段主数据。
     */
    @Excel(name = "工艺段编码", sort = 4)
    private String processSegmentCode;

    /**
     * 工艺段名称快照。
     */
    @Excel(name = "工艺段名称", sort = 5, type = Excel.Type.EXPORT)
    private String processSegmentName;

    /**
     * 该物料在当前工艺段的周期天数，支持小数。
     */
    @Excel(name = "周期（天）", sort = 6)
    private BigDecimal cycleDays;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 8, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 9, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 10, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 11, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;
}
