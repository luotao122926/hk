package com.hk.common.log.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志视图对象。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Getter
@Setter
public class OperLogVO extends BaseVO {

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
     * 调用方法。
     */
    private String method;

    /**
     * 请求方式。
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
     * 操作地点。
     */
    private String operLocation;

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
