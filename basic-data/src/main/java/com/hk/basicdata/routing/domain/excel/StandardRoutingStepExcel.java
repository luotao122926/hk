package com.hk.basicdata.routing.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

/**
 * 标准工艺路径步骤导入导出模型，使用标准工序编码关联，不暴露技术主键
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Getter
@Setter
public class StandardRoutingStepExcel {

    /**
     * 标准工艺路径编号。
     */
    @Excel(name = "标准工艺路径编号", sort = 1)
    private String standardRoutingStepCode;

    /**
     * 顺序号。
     */
    @Excel(name = "顺序号", sort = 2)
    private Integer seqNo;

    /**
     * 标准工序编码。
     */
    @Excel(name = "标准工序编码", sort = 3)
    private String standardRoutingCode;

    /**
     * 标准工序名称。
     */
    @Excel(name = "标准工序名称", sort = 4, type = Excel.Type.EXPORT)
    private String standardRoutingName;

    /**
     * 数据状态。
     */
    @Excel(name = "数据状态", sort = 5, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 6, type = Excel.Type.EXPORT)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 7, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 8, type = Excel.Type.EXPORT)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 9, type = Excel.Type.EXPORT, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}
