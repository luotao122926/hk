package com.hk.job.admin.scheduler.route;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by xuxueli on 17/3/10.
 */
public abstract class ExecutorRouter {
    protected static Logger logger = LoggerFactory.getLogger(ExecutorRouter.class);

    /**
     * route address
     *
     * @param triggerRequest trigger request
     * @param jobGroup       executor group
     * @return ReturnT.content=address
     */
    public abstract AjaxResult<String> route(TriggerRequest triggerRequest, JobGroup jobGroup);

}
