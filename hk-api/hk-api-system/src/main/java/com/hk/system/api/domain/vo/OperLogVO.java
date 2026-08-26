package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志视图对象。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
public class OperLogVO extends BaseVO {
    private static final long serialVersionUID = 1L;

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
     * 操作人员名称。
     */
    private String operName;

    /**
     * 部门名称。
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
     * 返回结果。
     */
    private String jsonResult;

    /**
     * 操作状态。
     */
    private Integer status;

    /**
     * 错误消息。
     */
    private String errorMsg;

    /**
     * 操作时间。
     */
    private Date operTime;

    /**
     * 操作耗时，单位毫秒。
     */
    private Long costTime;
}
