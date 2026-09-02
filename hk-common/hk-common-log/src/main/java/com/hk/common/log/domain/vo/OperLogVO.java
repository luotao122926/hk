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
    private Long operId; private String title; private Integer businessType; private String method;
    private String requestMethod; private Integer operatorType; private String operName; private String deptName;
    private String operUrl; private String operIp; private String operLocation; private String operParam;
    private String jsonResult; private Integer status; private String errorMsg; private Date operTime; private Long costTime;
}
