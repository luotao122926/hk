package com.hk.basicdata.routing.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.utils.DateUtils;
import com.hk.basicdata.routing.enums.OperationPoolPriority;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 工序资源池导入导出模型，使用业务编码关联。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Getter
@Setter
public class OperationResourcePoolExcel {

    /**
     * 工序编码。
     */
    @Excel(name = "工序编码", sort = 1)
    private String operationCode;

    /**
     * 工序名称。
     */
    @Excel(name = "工序名称", sort = 2, type = Excel.Type.EXPORT)
    private String operationName;

    /**
     * 资源池编码。
     */
    @Excel(name = "资源池编码", sort = 3)
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Excel(name = "资源池名称", sort = 4, type = Excel.Type.EXPORT)
    private String poolName;

    /**
     * 优先级。
     */
    @Excel(name = "优先级", sort = 5, converter = EnumExcelConverter.class, enumClass = OperationPoolPriority.class)
    private String priorityFlag;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 6, type = Excel.Type.EXPORT, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 7, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 8, type = Excel.Type.EXPORT, dateFormat = DateUtils.YYYY_MM_DD_HH_MM_SS)
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 9, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 10, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 11, type = Excel.Type.EXPORT)
    private String remark;
}
