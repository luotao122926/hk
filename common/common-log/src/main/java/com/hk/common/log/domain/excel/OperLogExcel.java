package com.hk.common.log.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.log.enums.BusinessStatus;
import com.hk.common.log.enums.BusinessType;
import com.hk.common.log.enums.OperatorType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:10:00
 */
@Getter
@Setter
public class OperLogExcel {

    /**
     * 日志标识。
     */

    /**
     * 模块标题。
     */
    @Excel(name = "模块标题", sort = 2)
    private String title;

    /**
     * 业务类型。
     */
    @Excel(name = "业务类型", converter = EnumExcelConverter.class,
            enumClass = BusinessType.class, sort = 3)
    private Integer businessType;

    /**
     * 请求方式。
     */

    /**
     * 请求方法。
     */
    @Excel(name = "请求方法", sort = 4)
    private String method;

    /**
     * 请求方式。
     */
    @Excel(name = "请求方式", sort = 5)
    private String requestMethod;

    /**
     * 操作类别。
     */
    @Excel(name = "操作类别", converter = EnumExcelConverter.class,
            enumClass = OperatorType.class, sort = 6)
    private Integer operatorType;

    /**
     * 操作人员。
     */
    @Excel(name = "操作人员", sort = 7)
    private String operName;

    /**
     * 部门名称。
     */
    @Excel(name = "部门名称", sort = 8)
    private String deptName;

    /**
     * 请求地址。
     */
    @Excel(name = "请求地址", sort = 9)
    private String operUrl;

    /**
     * 操作地址。
     */
    @Excel(name = "操作地址", sort = 10)
    private String operIp;

    /**
     * 操作地点。
     */
    @Excel(name = "操作地点", sort = 11)
    private String operLocation;

    /**
     * 请求参数。
     */
    @Excel(name = "请求参数", sort = 12)
    private String operParam;

    /**
     * 返回结果。
     */
    @Excel(name = "返回结果", sort = 13)
    private String jsonResult;

    /**
     * 操作状态。
     */
    @Excel(name = "操作状态", converter = EnumExcelConverter.class,
            enumClass = BusinessStatus.class, sort = 14)
    private Integer status;

    /**
     * 错误消息。
     */
    @Excel(name = "错误消息", sort = 15)
    private String errorMsg;

    /**
     * 操作时间。
     */
    @Excel(name = "操作时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 16)
    private Date operTime;

    /**
     * 消耗时间。
     */
    @Excel(name = "消耗时间", converter = NumericExcelConverter.class, sort = 17)
    private Long costTime;
}


