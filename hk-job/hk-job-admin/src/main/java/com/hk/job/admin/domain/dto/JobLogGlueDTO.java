package com.hk.job.admin.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 任务 GLUE 请求数据传输对象。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
public class JobLogGlueDTO extends BaseQueryDTO {

    /**
     * 任务标识。
     */
    private Integer jobId;

    /**
     * 任务名称快照。
     */
    private String jobName;

    /**
     * GLUE 源代码。
     */
    private String glueSource;

    /**
     * GLUE 备注。
     */
    private String glueRemark;

}
