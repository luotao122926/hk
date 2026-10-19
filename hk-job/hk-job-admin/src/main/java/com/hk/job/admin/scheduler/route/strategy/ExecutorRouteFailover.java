package com.hk.job.admin.scheduler.route.strategy;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;

import java.util.List;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteFailover extends ExecutorRouter {

    @Override
    public AjaxResult<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {

        List<String> addressList = jobGroup.getRegistryList();

        StringBuffer beatResultSB = new StringBuffer();
        for (String address : addressList) {
            // beat
            AjaxResult<String> beatResult = null;
            try {
                ExecutorBiz executorBiz = JobAdminBootstrap.getExecutorBiz(address, jobGroup);
                beatResult = executorBiz.beat();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                beatResult = AjaxResult.fail(e.getMessage());
            }
            beatResultSB.append((beatResultSB.length() > 0) ? "<br><br>" : "")
                    .append(I18nUtil.getString("jobconf_beat") + "：")
                    .append("<br>address：").append(address)
                    .append("<br>code：").append(beatResult.getCode())
                    .append("<br>msg：").append(beatResult.getMsg());

            // beat success
            if (beatResult.isSuccess()) {

                beatResult.setMsg(beatResultSB.toString());
                beatResult.setData(address);
                return beatResult;
            }
        }
        return AjaxResult.fail(beatResultSB.toString());

    }
}
