package com.hk.job.domain.vo;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class SysJobLogVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long jobLogId;
    private String jobName;
    private String jobGroup;
    private String invokeTarget;
    private String jobMessage;
    private String status;
    private String exceptionInfo;
    private Date startTime;
    private Date endTime;
}
