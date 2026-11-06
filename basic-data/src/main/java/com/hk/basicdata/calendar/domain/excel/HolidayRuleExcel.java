package com.hk.basicdata.calendar.domain.excel;

import com.hk.common.core.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesNoFlag;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 假日规则独立导入导出模型，不包含技术主键。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class HolidayRuleExcel {

    /**
     * 组织编码。
     */
    @Excel(name = "组织编码", sort = 1)
    private String orgCode;

    /**
     * 组织名称。
     */
    @Excel(name = "组织名称", sort = 2)
    private String orgName;

    /**
     * 规则。
     */
    @Excel(name = "规则", sort = 3)
    private String holidayRule;

    /**
     * 是否假日。
     */
    @Excel(name = "是否假日", sort = 4, converter = EnumExcelConverter.class, enumClass = YesNoFlag.class)
    private String isHolidayFlag;

    /**
     * 启停状态。
     */
    @Excel(name = "启停状态", sort = 5, converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 6)
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 7, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 8)
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}
