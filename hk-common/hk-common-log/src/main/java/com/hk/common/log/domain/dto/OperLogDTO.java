package com.hk.common.log.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 操作日志查询及写入数据传输对象。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Getter
@Setter
public class OperLogDTO extends BaseDTO {
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    private Long operId;
    private String title;
    private Integer businessType;
    private Integer[] businessTypes;
    private String method;
    private String requestMethod;
    private Integer operatorType;
    private String operName;
    private String deptName;
    private String operUrl;
    private String operIp;
    private String operParam;

    /**
     * 操作地点。
     */
    private String operLocation;
    private String jsonResult;
    private String errorMsg;
    private Date operTime;
    private Date operTimeStart;
    private Date operTimeEnd;
    private Long costTime;
}
