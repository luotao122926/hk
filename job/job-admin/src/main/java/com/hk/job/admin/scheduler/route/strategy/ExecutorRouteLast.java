package com.hk.job.admin.scheduler.route.strategy;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteLast extends ExecutorRouter {

    @Override
    public AjaxResult<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        return AjaxResult.ok(jobGroup.getRegistryList().get(jobGroup.getRegistryList().size() - 1));
    }

}
