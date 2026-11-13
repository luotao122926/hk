package com.hk.job.admin.scheduler.config;

import com.hk.job.admin.mapper.JobGroupMapper;
import com.hk.job.admin.mapper.JobInfoMapper;
import com.hk.job.admin.mapper.JobLockMapper;
import com.hk.job.admin.mapper.JobLogMapper;
import com.hk.job.admin.mapper.JobLogReportMapper;
import com.hk.job.admin.mapper.JobRegistryMapper;
import com.hk.job.admin.scheduler.thread.JobCompleteHelper;
import com.hk.job.admin.scheduler.thread.JobFailAlarmMonitorHelper;
import com.hk.job.admin.scheduler.thread.JobLogReportHelper;
import com.hk.job.admin.scheduler.thread.JobRegistryHelper;
import com.hk.job.admin.scheduler.thread.JobScheduleHelper;
import com.hk.job.admin.scheduler.thread.JobTriggerPoolHelper;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.job.admin.domain.JobGroup;
import com.hk.job.admin.mapper.*;
import com.hk.job.admin.scheduler.complete.JobCompleter;
import com.hk.job.admin.scheduler.thread.*;
import com.hk.job.admin.scheduler.trigger.JobTrigger;
import com.hk.job.core.constant.Const;
import com.hk.job.core.openapi.executor.ExecutorBiz;
import com.hk.job.core.util.JobHttpClient;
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
 * job config
 *
 * @author xuxueli 2017-04-28
 */

@Component
public class JobAdminBootstrap implements InitializingBean, DisposableBean {
    private static final Logger logger = LoggerFactory.getLogger(JobAdminBootstrap.class);

    // ---------------------- instance ----------------------
    private static final ConcurrentMap<String, ExecutorBiz> executorBizRepository = new ConcurrentHashMap<>();
    private static final int EXECUTOR_BIZ_CACHE_MAX_SIZE = 1000;


    // ---------------------- start / stop ----------------------
    private static JobAdminBootstrap adminConfig = null;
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
    @Value("${hk.job.i18n}")
    private String i18n;
    @Getter
    @Value("${hk.job.timeout}")
    private int timeout;
    @Value("${hk.job.triggerpool.fast.max}")
    private int triggerPoolFastMax;


    // ---------------------- executor-client ----------------------
    @Value("${hk.job.triggerpool.slow.max}")
    private int triggerPoolSlowMax;
    @Value("${hk.job.schedule.batchsize}")
    private int scheduleBatchSize;
    @Value("${hk.job.logretentiondays}")
    private int logretentiondays;
    @Getter
    @Resource
    private JobLogMapper jobLogMapper;
    @Getter
    @Resource
    private JobInfoMapper jobInfoMapper;
    @Getter
    @Resource
    private JobRegistryMapper jobRegistryMapper;
    @Getter
    @Resource
    private JobGroupMapper jobGroupMapper;
    @Getter
    @Resource
    private JobLogReportMapper jobLogReportMapper;
    @Getter
    @Resource
    private JobLockMapper jobLockMapper;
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

    public static JobAdminBootstrap getInstance() {
        return adminConfig;
    }

    /**
     * get executor-client
     */
    public static ExecutorBiz getExecutorBiz(String address, JobGroup jobGroup) throws Exception {
        // valid
        if (StringUtils.isBlank(address) || jobGroup == null) {
            return null;
        }
        address = address.trim();
        String accessToken = jobGroup.getAccessToken();
        String appname = jobGroup.getAppname();

        // load-cache
        String cacheKey = address + "|" + accessToken + "|" + appname;
        ExecutorBiz executorBiz = executorBizRepository.get(cacheKey);
        if (executorBiz != null) {
            return executorBiz;
        }

        // new client
        executorBiz = JobHttpClient.create()
                .url(address)
                .timeout(JobAdminBootstrap.getInstance().getTimeout() * 1000)
                .header(Const.JOB_ACCESS_TOKEN, accessToken)
                .header(Const.JOB_APPNAME, appname)
                .proxy(ExecutorBiz.class);
        executorBizRepository.put(cacheKey, executorBiz);

        // avoid unbounded growth
        if (executorBizRepository.size() > EXECUTOR_BIZ_CACHE_MAX_SIZE) {
            executorBizRepository.clear();
        }
        return executorBiz;
    }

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

        logger.info(">>>>>>>>> job admin start success.");
    }

    /**
     * do stop
     */
    private void doStop() {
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

        logger.info(">>>>>>>>> job admin stopped.");
    }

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
        if (!(scheduleBatchSize >= 50 && scheduleBatchSize <= 500)) {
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
