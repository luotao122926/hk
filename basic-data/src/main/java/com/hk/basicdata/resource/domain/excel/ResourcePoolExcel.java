package com.hk.basicdata.resource.domain.excel;

import com.hk.basicdata.resource.enums.ResourcePoolType;
import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.enums.ExcelEnumValue;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 资源池导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class ResourcePoolExcel {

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
     * 资源池类型，设备组、产线或外协。
     */
    @Excel(name = "资源池类型", sort = 3, converter = EnumExcelConverter.class, enumClass = ResourcePoolType.class)
    private String poolType;

    /**
     * 计划地点编码。
     */
    @Excel(name = "计划地点编码", sort = 4)
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @Excel(name = "计划地点名称", sort = 5)
    private String planLocationName;

    /**
     * 是否关键资源，决定是否参与粗能力验算。
     */
    @Excel(name = "是否关键资源", sort = 6, converter = EnumExcelConverter.class, enumClass = YesOrNo.class, enumValue = ExcelEnumValue.VALUE)
    private String criticalResourceFlag;

    /**
     * 数据状态，0启用、1停用。
     */
    @Excel(name = "数据状态", sort = 7, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 8)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 10)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;
}
