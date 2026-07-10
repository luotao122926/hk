package com.hk.job.domain.vo;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SysJobVO extends BaseEntity {
    private static final long serialVersionUID = 1L;
    private Long jobId;
    private String jobName;
    private String jobGroup;
    private String invokeTarget;
    private String cronExpression;
    private String misfirePolicy;
    private String concurrent;
    private String status;
}
