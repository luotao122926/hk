package com.hk.basicdata.routing.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.utils.DateUtils;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 工艺路径步骤导入导出模型，不展示技术主键，基础字段仅导出。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Getter
@Setter
public class RoutingStepExcel {

    /**
     * 工艺路径编码。
     */
    @Excel(name = "工艺路径编码", sort = 1)
    private String routingCode;

    /**
     * 工艺路径名称，仅供导出。
     */
    @Excel(name = "工艺路径名称", sort = 2, type = Excel.Type.EXPORT)
    private String routingName;

    /**
     * 顺序号。
     */
    @Excel(name = "顺序号", sort = 3)
    private Integer seqNo;

    /**
     * 喷砂层数。
     */
    @Excel(name = "喷砂层数", sort = 12)
    private Integer sandblastingNumber;

    /**
     * 喷砂时间（分钟）。
     */
    @Excel(name = "喷砂时间（分钟）", sort = 13)
    private Integer sandblastingTime;

    /**
     * 干燥时间（小时）。
     */
    @Excel(name = "干燥时间（小时）", sort = 14)
    private Integer dryTime;

    /**
     * 工序编码，导入时用于解析关联主键。
     */
    @Excel(name = "工序编码", sort = 4)
    private String operationCode;

    /**
     * 工序名称，仅供导出。
     */
    @Excel(name = "工序名称", sort = 5, type = Excel.Type.EXPORT)
    private String operationName;

    /**
     * 数据状态，仅供导出。
     */
    @Excel(name = "数据状态", sort = 6, type = Excel.Type.EXPORT, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人，仅供导出。
     */
    @Excel(name = "创建人", sort = 7, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间，仅供导出。
     */
    @Excel(name = "创建时间", sort = 8, type = Excel.Type.EXPORT, dateFormat = DateUtils.YYYY_MM_DD_HH_MM_SS)
    private Date createTime;

    /**
     * 更新人，仅供导出。
     */
    @Excel(name = "更新人", sort = 9, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间，仅供导出。
     */
    @Excel(name = "更新时间", sort = 10, type = Excel.Type.EXPORT, dateFormat = DateUtils.YYYY_MM_DD_HH_MM_SS)
    private Date updateTime;

    /**
     * 备注，仅供导出。
     */
    @Excel(name = "备注", sort = 11, type = Excel.Type.EXPORT)
    private String remark;
}
