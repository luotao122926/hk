package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.system.api.domain.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * SysOperLogDTO
 */
@Getter
@Setter
public class SysOperLogDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private String remark;

    private Long operId;

    private String title;

    private Integer businessType;

    /**
    * 涓氬姟绫诲瀷鏁扮粍
    */
    private Integer[] businessTypes;

    private String method;

    private String requestMethod;

    private Integer operatorType;

    private String operName;

    private String deptName;

    private String operUrl;

    private String operIp;

    private String operParam;

    private String jsonResult;

    private Integer status;

    private String errorMsg;

    private Date operTime;

    private Long costTime;
}
