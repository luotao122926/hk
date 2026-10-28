package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class OperLogDTO extends BaseDTO {

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 操作日志标识。
     */
    private Long operId;

    /**
     * 操作模块标题。
     */
    private String title;

    /**
     * 业务操作类型。
     */
    private Integer businessType;

    /**
     * 业务操作类型集合。
     */
    private Integer[] businessTypes;

    /**
     * 调用方法。
     */
    private String method;

    /**
     * HTTP 请求方式。
     */
    private String requestMethod;

    /**
     * 操作人员类型。
     */
    private Integer operatorType;

    /**
     * 操作人员账号。
     */
    private String operName;

    /**
     * 操作人员部门名称。
     */
    private String deptName;

    /**
     * 请求地址。
     */
    private String operUrl;

    /**
     * 操作 IP 地址。
     */
    private String operIp;

    /**
     * 请求参数。
     */
    private String operParam;

    /**
     * 响应结果。
     */
    private String jsonResult;

    /**
     * 错误消息。
     */
    private String errorMsg;

    /**
     * 操作时间。
     */
    private Date operTime;

    /**
     * 操作时间范围开始值。
     */
    private Date operTimeStart;

    /**
     * 操作时间范围结束值。
     */
    private Date operTimeEnd;

    /**
     * 操作耗时，单位为毫秒。
     */
    private Long costTime;
}
