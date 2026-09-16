package com.hk.job.admin.scheduler.route.strategy;

import com.hk.job.admin.model.JobGroup;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import com.xxl.tool.response.Response;

import java.util.List;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteFailover extends ExecutorRouter {

    @Override
    public Response<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {

        List<String> addressList = jobGroup.getRegistryList();

        StringBuffer beatResultSB = new StringBuffer();
        for (String address : addressList) {
            // beat
            Response<String> beatResult = null;
            try {
                ExecutorBiz executorBiz = JobAdminBootstrap.getExecutorBiz(address, jobGroup);
                beatResult = executorBiz.beat();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                beatResult = Response.ofFail(e.getMessage() );
            }
            beatResultSB.append( (beatResultSB.length()>0)?"<br><br>":"")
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
        return Response.ofFail( beatResultSB.toString());

    }
}
