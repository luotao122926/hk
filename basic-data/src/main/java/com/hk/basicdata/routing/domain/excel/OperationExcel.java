package com.hk.basicdata.routing.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.utils.DateUtils;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 工序导入导出行，不暴露内部主键。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Getter
@Setter
public class OperationExcel {

    /**
     * 工序编码。
     */
    @Excel(name = "工序编码", sort = 1)
    private String operationCode;

    /**
     * 工序名称。
     */
    @Excel(name = "工序名称", sort = 2)
    private String operationName;

    /**
     * 工序序号。
     */
    @Excel(name = "序号", sort = 3)
    private Integer seqNo;

    /**
     * 统一启停状态，仅供导出。
     */
    @Excel(name = "数据状态", sort = 4, converter = EnumExcelConverter.class, enumClass = CommonStatus.class, type = Excel.Type.EXPORT)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 5, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 6, type = Excel.Type.EXPORT, dateFormat = DateUtils.YYYY_MM_DD_HH_MM_SS)
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 7, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 8, type = Excel.Type.EXPORT, dateFormat = DateUtils.YYYY_MM_DD_HH_MM_SS)
    private Date updateTime;

    /**
     * 备注，仅供导出。
     */
    @Excel(name = "备注", sort = 9, type = Excel.Type.EXPORT)
    private String remark;
}
