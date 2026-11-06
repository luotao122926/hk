package com.hk.job.admin.scheduler.route.strategy;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteRound extends ExecutorRouter {

    private static ConcurrentMap<Integer, AtomicInteger> routeCountEachJob = new ConcurrentHashMap<>();
    private static long CACHE_VALID_TIME = 0;

    private static int count(int jobId) {
        // cache clear
        if (System.currentTimeMillis() > CACHE_VALID_TIME) {
            routeCountEachJob.clear();
            CACHE_VALID_TIME = System.currentTimeMillis() + 1000 * 60 * 60 * 24;
        }

        AtomicInteger count = routeCountEachJob.get(jobId);
        if (count == null || count.get() > 1000000) {
            // 初始化时主动Random一次，缓解首次压力
            count = new AtomicInteger(new Random().nextInt(100));
        } else {
            // count++
            count.addAndGet(1);
        }
        routeCountEachJob.put(jobId, count);
        return count.get();
    }

    @Override
    public AjaxResult<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        List<String> addressList = jobGroup.getRegistryList();
        String address = addressList.get(count(triggerParam.getJobId()) % addressList.size());
        return AjaxResult.ok(address);
    }

}
