package com.hk.job.admin.scheduler.route.strategy;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;

import java.util.List;
import java.util.Random;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteRandom extends ExecutorRouter {

    private static Random localRandom = new Random();

    @Override
    public AjaxResult<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        List<String> addressList = jobGroup.getRegistryList();
        String address = addressList.get(localRandom.nextInt(addressList.size()));
        return AjaxResult.ok(address);
    }

}
