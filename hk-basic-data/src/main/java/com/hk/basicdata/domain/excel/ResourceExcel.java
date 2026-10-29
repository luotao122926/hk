package com.hk.basicdata.domain.excel;

import com.hk.basicdata.enums.ResourceType;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.ExcelEnumValue;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class ResourceExcel {

    /**
     * 资源编码。
     */
    @Excel(name = "资源编码", sort = 1)
    private String resourceCode;

    /**
     * 资源名称。
     */
    @Excel(name = "资源名称", sort = 2)
    private String resourceName;

    /**
     * 资源类型，人、设备、工装或产线。
     */
    @Excel(name = "资源类型", sort = 3, converter = EnumExcelConverter.class, enumClass = ResourceType.class)
    private String resourceType;

    /**
     * 资源池编码。
     */
    @Excel(name = "资源池编码", sort = 4)
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Excel(name = "资源池名称", sort = 5)
    private String poolName;

    /**
     * 数据状态，0启用、1停用。
     */
    @Excel(name = "数据状态", sort = 6, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 7)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 8, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 9)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 10, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 11)
    private String remark;
}
