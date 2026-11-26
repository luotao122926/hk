package com.hk.mps.process.domain.excel;

import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import java.util.Date;

/**
 * 工艺段导入导出行。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Getter
@Setter
public class ProcessSegmentExcel {

    /**
     * 所属生产组织编码。
     */
    @Excel(name = "组织编码", sort = 1)
    private String orgCode;

    /**
     * 所属生产组织名称快照。
     */
    @Excel(name = "组织名称", sort = 2, type = Excel.Type.EXPORT)
    private String orgName;

    /**
     * 全局唯一的工艺段编码。
     */
    @Excel(name = "工艺段编码", sort = 3)
    private String processSegmentCode;

    /**
     * 工艺段名称。
     */
    @Excel(name = "工艺段名称", sort = 4)
    private String processSegmentName;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 5, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 6, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 7, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 8, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 9, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}
