package com.hk.job.admin.scheduler.route.strategy;

import com.hk.job.admin.model.JobGroup;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import com.xxl.tool.response.Response;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteLast extends ExecutorRouter {

    @Override
    public Response<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        return Response.ofSuccess(jobGroup.getRegistryList().get(jobGroup.getRegistryList().size()-1));
    }

}
