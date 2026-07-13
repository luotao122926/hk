package com.hk.system.api.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.hk.system.api.domain.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

/**
 * SysOperLogVO
 */
@Getter
@Setter
public class SysOperLogVO extends BaseVO {
    private static final long serialVersionUID = 1L;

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
