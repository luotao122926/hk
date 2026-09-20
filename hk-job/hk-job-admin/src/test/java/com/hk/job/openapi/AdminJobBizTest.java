package com.hk.job.openapi;

import com.hk.job.core.constant.Const;
import com.hk.job.core.openapi.admin.AdminJobBiz;
import com.hk.job.core.openapi.admin.dto.JobAddRequest;
import com.hk.job.core.openapi.admin.dto.JobOperateRequest;
import com.hk.job.core.openapi.admin.dto.JobTriggerRequest;
import com.hk.job.core.openapi.admin.dto.JobUpdateRequest;
import com.hk.job.core.util.JobHttpClient;
import com.hk.common.core.web.domain.AjaxResult;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * admin job api test
 *
 * @author xuxueli
 */
public class AdminJobBizTest {
    private static final Logger logger = LoggerFactory.getLogger(AdminJobBizTest.class);

    private static String addressUrl = "http://127.0.0.1:8080";
    private static String accessToken = "default_token";
    private static String appname = "hk-job-executor-sample";

    private AdminJobBiz buildClient() {
        String finalUrl = addressUrl + "/api";

        return JobHttpClient.create()
                .url(finalUrl)
                .timeout(3 * 1000)
                .header(Const.JOB_ACCESS_TOKEN, accessToken)
                .header(Const.JOB_APPNAME, appname)
                .proxy(AdminJobBiz.class);
    }

    private int jobId = 10;

    @Test
    public void jobAdd() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        JobAddRequest request = new JobAddRequest();
        request.setJobGroup(1);
        request.setName("openapi test job");
        request.setAuthor("openapi");
        request.setScheduleType("CRON");
        request.setScheduleConf("0/20 * * * * ?");
        request.setMisfireStrategy("DO_NOTHING");
        request.setExecutorRouteStrategy("FIRST");
        request.setExecutorHandler("demoJobHandler");
        request.setExecutorBlockStrategy("SERIAL_EXECUTION");
        request.setExecutorTimeout(0);
        request.setExecutorFailRetryCount(0);
        request.setGlueType("BEAN");

        AjaxResult<String> returnT = adminJobBiz.addJob(request);
        assertTrue(returnT.isSuccess());
        assertNotNull(returnT.getData());
        jobId = Integer.parseInt(returnT.getData());
        logger.info("addJob jobId: {}", jobId);
    }

    @Test
    public void jobUpdate() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        // update the job created by jobAdd (id should exist in test env)
        JobUpdateRequest request = new JobUpdateRequest();
        request.setId(jobId);
        request.setName("openapi test job update");
        request.setAuthor("openapi");
        request.setScheduleType("CRON");
        request.setScheduleConf("0/10 * * * * ?");
        request.setMisfireStrategy("DO_NOTHING");
        request.setExecutorRouteStrategy("FIRST");
        request.setExecutorHandler("demoJobHandler");
        request.setExecutorBlockStrategy("SERIAL_EXECUTION");
        request.setExecutorTimeout(0);
        request.setExecutorFailRetryCount(0);
        request.setGlueType("BEAN");

        AjaxResult<String> returnT = adminJobBiz.updateJob(request);
        logger.info("updateJob response: {}", returnT);
        assertTrue(returnT.isSuccess());
    }

    @Test
    public void jobStart() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        JobOperateRequest request = new JobOperateRequest();
        request.setId(jobId);

        AjaxResult<String> returnT = adminJobBiz.startJob(request);
        logger.info("startJob response: {}", returnT);
        assertTrue(returnT.isSuccess());
    }

    @Test
    public void jobStop() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        JobOperateRequest request = new JobOperateRequest();
        request.setId(jobId);

        AjaxResult<String> returnT = adminJobBiz.stopJob(request);
        logger.info("stopJob response: {}", returnT);
        assertTrue(returnT.isSuccess());
    }

    @Test
    public void jobTrigger() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        JobTriggerRequest request = new JobTriggerRequest();
        request.setId(jobId);

        AjaxResult<String> returnT = adminJobBiz.triggerJob(request);
        logger.info("triggerJob response: {}", returnT);
        assertTrue(returnT.isSuccess());
    }

    @Test
    public void jobRemove() throws Exception {
        AdminJobBiz adminJobBiz = buildClient();

        JobOperateRequest request = new JobOperateRequest();
        request.setId(jobId);

        AjaxResult<String> returnT = adminJobBiz.removeJob(request);
        logger.info("removeJob response: {}", returnT);
        assertTrue(returnT.isSuccess());
    }

}
