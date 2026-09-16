package com.hk.job.admin.scheduler.route.strategy;

import com.hk.job.admin.model.JobGroup;
import com.hk.job.admin.scheduler.config.JobAdminBootstrap;
import com.hk.job.admin.scheduler.route.ExecutorRouter;
import com.hk.job.admin.util.I18nUtil;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.openapi.executor.dto.IdleBeatRequest;
import com.hk.job.core.openapi.executor.dto.TriggerRequest;
import com.xxl.tool.response.Response;

import java.util.List;

/**
 * Created by xuxueli on 17/3/10.
 */
public class ExecutorRouteBusyover extends ExecutorRouter {

    @Override
    public Response<String> route(TriggerRequest triggerParam, JobGroup jobGroup) {
        List<String> addressList = jobGroup.getRegistryList();

        StringBuffer idleBeatResultSB = new StringBuffer();
        for (String address : addressList) {
            // beat
            Response<String> idleBeatResult = null;
            try {
                ExecutorBiz executorBiz = JobAdminBootstrap.getExecutorBiz(address, jobGroup);
                idleBeatResult = executorBiz.idleBeat(new IdleBeatRequest(triggerParam.getJobId()));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                idleBeatResult = Response.ofFail( ""+e );
            }
            idleBeatResultSB.append( (idleBeatResultSB.length()>0)?"<br><br>":"")
                    .append(I18nUtil.getString("jobconf_idleBeat") + "：")
                    .append("<br>address：").append(address)
                    .append("<br>code：").append(idleBeatResult.getCode())
                    .append("<br>msg：").append(idleBeatResult.getMsg());

            // beat success
            if (idleBeatResult.isSuccess()) {
                idleBeatResult.setMsg(idleBeatResultSB.toString());
                idleBeatResult.setData(address);
                return idleBeatResult;
            }
        }

        return Response.ofFail( idleBeatResultSB.toString());
    }

}
