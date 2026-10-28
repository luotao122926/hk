package com.hk.common.log.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志实体。
 *
 * @author hk
 * @date 2026-08-31 11:30:00
 */
@Getter
@Setter
@TableName("sys_oper_log")
public class OperLog extends BaseEntity {

    /**
     * 日志主键。
     */
    @TableId(value = "oper_id", type = IdType.AUTO)
    private Long operId;

    /**
     * 操作模块。
     */
    private String title;

    /**
     * 业务类型。
     */
    private Integer businessType;

    /**
     * 请求方法。
     */
    private String method;

    /**
     * 请求方式。
     */
    private String requestMethod;

    /**
     * 操作类别。
     */
    private Integer operatorType;

    /**
     * 操作人员。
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
     * 操作地址。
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
     * 返回参数。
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
     * 消耗时间。
     */
    private Long costTime;
}
