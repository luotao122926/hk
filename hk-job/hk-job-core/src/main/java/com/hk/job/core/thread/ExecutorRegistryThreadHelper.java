package com.hk.job.core.thread;

import com.hk.job.core.constant.Const;
import com.hk.job.core.constant.RegistTypeEnum;
import com.hk.job.core.executor.JobExecutor;
import com.hk.job.core.openapi.admin.AdminBiz;
import com.hk.job.core.openapi.admin.dto.RegistryRequest;
import com.xxl.tool.concurrent.CyclicThread;
import com.xxl.tool.core.CollectionTool;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by xuxueli on 17/3/2.
 */
public class ExecutorRegistryThreadHelper {
    private static final Logger logger = LoggerFactory.getLogger(ExecutorRegistryThreadHelper.class);


    /**
     * registry thread
     */
    private CyclicThread registryThread;

    /**
     * start
     */
    public void start(final JobExecutor jobExecutor) {

        if (StringTool.isBlank(jobExecutor.getAppname())) {
            logger.warn(">>>>>>>>>>> hk-job, executor registry config fail, appname is null.");
            return;
        }
        if (CollectionTool.isEmpty(jobExecutor.getAdminBizList())) {
            logger.warn(">>>>>>>>>>> hk-job, executor registry config fail, adminAddresses is null.");
            return;
        }


        registryThread = new CyclicThread("ExecutorRegistryThread#registryThread", true, new Runnable() {
            @Override
            public void run() {
                RegistryRequest registryParam = new RegistryRequest(RegistTypeEnum.EXECUTOR.name(), jobExecutor.getAppname(), jobExecutor.getAddress());
                for (AdminBiz adminBiz : jobExecutor.getAdminBizList()) {
                    try {
                        Response<String> registryResult = adminBiz.registry(registryParam);
                        if (registryResult != null && registryResult.isSuccess()) {
                            registryResult = Response.ofSuccess();
                            logger.debug(">>>>>>>>>>> hk-job registry success, registryParam:{}, registryResult:{}", new Object[]{registryParam, registryResult});
                            break;
                        } else {
                            logger.info(">>>>>>>>>>> hk-job registry fail, registryParam:{}, registryResult:{}", new Object[]{registryParam, registryResult});
                        }
                    } catch (Throwable e) {
                        logger.info(">>>>>>>>>>> hk-job registry error, registryParam:{}", registryParam, e);
                    }

                }
            }
        }, Const.BEAT_TIMEOUT * 1000L, true);
        registryThread.start();

    }

    /**
     * stop
     */
    public void stop(final JobExecutor jobExecutor) {

        if (registryThread != null) {
            registryThread.stop();
        }

        registryRemove(jobExecutor);
    }

    private void registryRemove(final JobExecutor jobExecutor) {
        RegistryRequest registryParam = new RegistryRequest(RegistTypeEnum.EXECUTOR.name(), jobExecutor.getAppname(), jobExecutor.getAddress());
        for (AdminBiz adminBiz : jobExecutor.getAdminBizList()) {
            try {
                Response<String> registryResult = adminBiz.registryRemove(registryParam);
                if (registryResult != null && registryResult.isSuccess()) {
                    registryResult = Response.ofSuccess();
                    logger.info(">>>>>>>>>>> hk-job registry-remove success, registryParam:{}, registryResult:{}", new Object[]{registryParam, registryResult});
                    break;
                } else {
                    logger.info(">>>>>>>>>>> hk-job registry-remove fail, registryParam:{}, registryResult:{}", new Object[]{registryParam, registryResult});
                }
            } catch (Throwable e) {
                logger.warn(">>>>>>>>>>> hk-job registry-remove error, registryParam:{}, error:{}", registryParam, e.getMessage());
            }
        }
    }

}
