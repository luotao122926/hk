package com.hk.mps.tool.domain.excel;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.tool.enums.ToolType;
import java.util.Date;

/**
 * 模具工装导入导出行。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Getter
@Setter
public class ToolExcel {

    /**
     * 类型。
     */
    @Excel(name = "类型", sort = 1, converter = EnumExcelConverter.class, enumClass = ToolType.class)
    private String toolType;

    /**
     * 编码。
     */
    @Excel(name = "编码", sort = 2)
    private String toolCode;

    /**
     * 名称。
     */
    @Excel(name = "名称", sort = 3)
    private String toolName;

    /**
     * 可用数量。
     */
    @Excel(name = "可用数量", sort = 4)
    private Integer availableQty;

    /**
     * 投产比，可空。
     */
    @Excel(name = "投产比", sort = 5)
    private BigDecimal productionRatio;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 6, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 7, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 8, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 9, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 10, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 11)
    private String remark;
}
