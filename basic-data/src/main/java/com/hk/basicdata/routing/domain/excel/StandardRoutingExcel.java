package com.hk.basicdata.routing.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 标准工序导入导出行，不暴露内部主键。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
public class StandardRoutingExcel {

    /**
     * 标准工序编码。
     */
    @Excel(name = "标准工序编码", sort = 1)
    private String standardRoutingCode;

    /**
     * 标准工序名称。
     */
    @Excel(name = "标准工序名称", sort = 2)
    private String standardRoutingName;

    /**
     * 统一启停状态。
     */
    @Excel(name = "数据状态", sort = 3, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 4, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 5, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 6, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 7, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 8)
    private String remark;
}
