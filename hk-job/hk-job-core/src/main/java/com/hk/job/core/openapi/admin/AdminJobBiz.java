package com.hk.job.core.openapi.admin;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.core.openapi.admin.dto.JobAddRequest;
import com.hk.job.core.openapi.admin.dto.JobOperateRequest;
import com.hk.job.core.openapi.admin.dto.JobTriggerRequest;
import com.hk.job.core.openapi.admin.dto.JobUpdateRequest;

/**
 * openapi admin job interface for job lifecycle management
 *
 * @author xuxueli
 */
public interface AdminJobBiz {

    /**
     * add a new job
     */
    AjaxResult<String> addJob(JobAddRequest request);

    /**
     * update existing job config
     */
    AjaxResult<String> updateJob(JobUpdateRequest request);

    /**
     * remove a job by id
     */
    AjaxResult<String> removeJob(JobOperateRequest request);

    /**
     * start / enable a scheduled job
     */
    AjaxResult<String> startJob(JobOperateRequest request);

    /**
     * stop / disable a scheduled job
     */
    AjaxResult<String> stopJob(JobOperateRequest request);

    /**
     * trigger a job manually once
     */
    AjaxResult<String> triggerJob(JobTriggerRequest request);

}
