package com.hk.job.openapi;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.job.core.constant.Const;
import com.hk.job.core.constant.RegistTypeEnum;
import com.hk.job.core.context.JobContext;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.openapi.admin.dto.CallbackData;
import com.hk.job.core.openapi.admin.dto.CallbackRequest;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;
import com.hk.job.core.util.JobHttpClient;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * admin api test
 *
 * @author xuxueli 2017-07-28 22:14:52
 */
public class AdminBizTest {
    private static final Logger logger = LoggerFactory.getLogger(AdminBizTest.class);

    private static String addressUrl = "http://127.0.0.1:8080";
    private static String accessToken = "default_token";
    private static String appname = "hk-job-executor-sample";

    private AdminBiz buildClient() {
        String finalUrl = addressUrl + "/api";

        return JobHttpClient.create()
                .url(finalUrl)
                .timeout(3 * 1000)
                .header(Const.JOB_ACCESS_TOKEN, accessToken)
                .header(Const.JOB_APPNAME, appname)
                .proxy(AdminBiz.class);
    }

    @Test
    public void callback() throws Exception {
        AdminBiz adminBiz = buildClient();

        CallbackData param = new CallbackData();
        param.setLogId(1);
        param.setHandleCode(JobContext.HANDLE_CODE_SUCCESS);

        CallbackRequest callbackParam = new CallbackRequest(List.of(param));

        AjaxResult<String> returnT = adminBiz.callback(callbackParam);
        assertTrue(returnT.isSuccess());
    }

    /**
     * registry executor
     *
     * @throws Exception
     */
    @Test
    public void registry() throws Exception {
        AdminBiz adminBiz = buildClient();

        RegistryRequest registryParam = new RegistryRequest(RegistTypeEnum.EXECUTOR.name(), "hk-job-executor-sample", "127.0.0.1:9999");

        AjaxResult<String> returnT = adminBiz.registry(registryParam);
        assertTrue(returnT.isSuccess());
    }

    /**
     * registry executor remove
     *
     * @throws Exception
     */
    @Test
    public void registryRemove() throws Exception {
        AdminBiz adminBiz = buildClient();

        RegistryRequest registryParam = new RegistryRequest(RegistTypeEnum.EXECUTOR.name(), "hk-job-executor-sample", "127.0.0.1:9999");

        AjaxResult<String> returnT = adminBiz.registryRemove(registryParam);
        assertTrue(returnT.isSuccess());

    }

    // ---------------------- job opt ----------------------

    @Test
    public void jobManage() throws Exception {
        // jobAdd、jobUpdate、jobRemove、jobStart、jobStop
    }

}
