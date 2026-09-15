package com.xxl.job.admin.business.scheduler.config;

import com.xxl.job.admin.business.mapper.*;
import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.scheduler.complete.JobCompleter;
import com.xxl.job.admin.business.scheduler.thread.*;
import com.xxl.job.admin.business.scheduler.trigger.JobTrigger;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.xxl.job.core.constant.Const;
import com.xxl.job.core.openapi.executor.ExecutorBiz;
import com.xxl.tool.core.StringTool;
import com.xxl.tool.http.HttpTool;
import jakarta.annotation.Resource;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * xxl-job config
 *
 * @author xuxueli 2017-04-28
 */

@Component
public class XxlJobAdminBootstrap implements InitializingBean, DisposableBean {
    private static final Logger logger = LoggerFactory.getLogger(XxlJobAdminBootstrap.class);

    // ---------------------- instance ----------------------

    private static XxlJobAdminBootstrap adminConfig = null;
    public static XxlJobAdminBootstrap getInstance() {
        return adminConfig;
    }


    // ---------------------- start / stop ----------------------

    @Override
    public void afterPropertiesSet() throws Exception {
        // init instance
        adminConfig = this;

        // start
        doStart();
    }

    @Override
    public void destroy() throws Exception {
        // stop
        doStop();
    }

    // job module
    @Getter
    private JobTriggerPoolHelper jobTriggerPoolHelper;

    @Getter
    private JobRegistryHelper jobRegistryHelper;

    private JobFailAlarmMonitorHelper jobFailAlarmMonitorHelper;

    @Getter
    private JobCompleteHelper jobCompleteHelper;

    private JobLogReportHelper jobLogReportHelper;

    private JobScheduleHelper jobScheduleHelper;

    /**
     * do start
     */
    private void doStart() throws Exception {
        // trigger-pool start
        jobTriggerPoolHelper = new JobTriggerPoolHelper();
        jobTriggerPoolHelper.start();

        // registry monitor start
        jobRegistryHelper = new JobRegistryHelper();
        jobRegistryHelper.start();

        // fail-alarm monitor start
        jobFailAlarmMonitorHelper = new JobFailAlarmMonitorHelper(messagePublisher);
        jobFailAlarmMonitorHelper.start();

        // job complete start  ( depend on JobTriggerPoolHelper ) for callback and result-lost
        jobCompleteHelper = new JobCompleteHelper();
        jobCompleteHelper.start();

        // log-report start
        jobLogReportHelper = new JobLogReportHelper();
        jobLogReportHelper.start();

        // job-schedule start  ( depend on JobTriggerPoolHelper )
        jobScheduleHelper = new JobScheduleHelper();
        jobScheduleHelper.start();

        logger.info(">>>>>>>>> xxl-job admin start success.");
    }

    /**
     * do stop
     */
    private void doStop(){
        // job-schedule stop
        jobScheduleHelper.stop();

        // log-report stop
        jobLogReportHelper.stop();

        // job complete stop
        jobCompleteHelper.stop();

        // fail-alarm monitor stop
        jobFailAlarmMonitorHelper.stop();

        // registry monitor stop
        jobRegistryHelper.stop();

        // trigger-pool stop
        jobTriggerPoolHelper.stop();

        logger.info(">>>>>>>>> xxl-job admin stopped.");
    }


    // ---------------------- executor-client ----------------------

    private static final ConcurrentMap<String, ExecutorBiz> executorBizRepository = new ConcurrentHashMap<>();
    private static final int EXECUTOR_BIZ_CACHE_MAX_SIZE = 1000;

    /**
     * get executor-client
     */
    public static ExecutorBiz getExecutorBiz(String address, XxlJobGroup xxlJobGroup) throws Exception {
        // valid
        if (StringTool.isBlank(address) || xxlJobGroup == null) {
            return null;
        }
        address = address.trim();
        String accessToken = xxlJobGroup.getAccessToken();
        String appname = xxlJobGroup.getAppname();

        // load-cache
        String cacheKey = address + "|" + accessToken + "|" + appname;
        ExecutorBiz executorBiz = executorBizRepository.get(cacheKey);
        if (executorBiz != null) {
            return executorBiz;
        }

        // new client
        executorBiz = HttpTool.createClient()
                .url(address)
                .timeout(XxlJobAdminBootstrap.getInstance().getTimeout() * 1000)
                .header(Const.XXL_JOB_ACCESS_TOKEN, accessToken)
                .header(Const.XXL_JOB_APPNAME, appname)
                .proxy(ExecutorBiz.class);
        executorBizRepository.put(cacheKey, executorBiz);

        // avoid unbounded growth
        if (executorBizRepository.size() > EXECUTOR_BIZ_CACHE_MAX_SIZE) {
            executorBizRepository.clear();
        }
        return executorBiz;
    }

    @Value("${xxl.job.i18n}")
    private String i18n;

    @Getter
    @Value("${xxl.job.timeout}")
    private int timeout;

    @Value("${xxl.job.triggerpool.fast.max}")
    private int triggerPoolFastMax;

    @Value("${xxl.job.triggerpool.slow.max}")
    private int triggerPoolSlowMax;

    @Value("${xxl.job.schedule.batchsize}")
    private int scheduleBatchSize;

    @Value("${xxl.job.logretentiondays}")
    private int logretentiondays;

    @Getter
    @Resource
    private XxlJobLogMapper xxlJobLogMapper;

    @Getter
    @Resource
    private XxlJobInfoMapper xxlJobInfoMapper;

    @Getter
    @Resource
    private XxlJobRegistryMapper xxlJobRegistryMapper;

    @Getter
    @Resource
    private XxlJobGroupMapper xxlJobGroupMapper;

    @Getter
    @Resource
    private XxlJobLogReportMapper xxlJobLogReportMapper;

    @Getter
    @Resource
    private XxlJobLockMapper xxlJobLockMapper;

    @Getter
    @Resource
    private PlatformTransactionManager transactionManager;

    @Getter
    @Resource
    private MessagePublisher messagePublisher;

    @Getter
    @Resource
    private JobTrigger jobTrigger;

    @Getter
    @Resource
    private JobCompleter jobCompleter;


    public String getI18n() {
        if (!Arrays.asList("zh_CN", "zh_TC", "en").contains(i18n)) {
            return "zh_CN";
        }
        return i18n;
    }

    public int getTriggerPoolFastMax() {
        if (triggerPoolFastMax < 200) {
            return 200;
        }
        return triggerPoolFastMax;
    }

    public int getTriggerPoolSlowMax() {
        if (triggerPoolSlowMax < 100) {
            return 100;
        }
        return triggerPoolSlowMax;
    }

    public int getScheduleBatchSize() {
        if (!(scheduleBatchSize >=50 && scheduleBatchSize <= 500)) {
            return 100;
        }
        return scheduleBatchSize;
    }

    public int getLogretentiondays() {
        if (logretentiondays < 3) {
            return -1;  // Limit greater than or equal to 3, otherwise close
        }
        return logretentiondays;
    }

}
