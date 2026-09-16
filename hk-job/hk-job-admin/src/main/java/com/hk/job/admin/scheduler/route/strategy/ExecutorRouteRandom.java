package com.hk.job.admin.scheduler.route.strategy;

import com.hk.job.admin.model.JobGroup;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import com.xxl.tool.response.Response;

import java.util.List;
import java.util.Random;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteRandom extends ExecutorRouter {

    private static Random localRandom = new Random();

    @Override
    public Response<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        List<String> addressList = jobGroup.getRegistryList();
        String address = addressList.get(localRandom.nextInt(addressList.size()));
        return Response.ofSuccess(address);
    }

}
