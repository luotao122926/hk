package com.hk.job.executor.config;

import com.hk.job.core.executor.impl.JobSpringExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * hk-job config
 *
 * @author xuxueli 2017-04-28
 */
@Configuration
public class JobConfig {
    private static final Logger logger = LoggerFactory.getLogger(JobConfig.class);

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.admin.timeout}")
    private int timeout;

    @Value("${xxl.job.executor.enabled}")
    private Boolean enabled;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.accessToken}")
    private String accessToken;

    @Value("${xxl.job.executor.ip}")
    private String ip;

    @Value("${xxl.job.executor.port}")
    private int port;

    @Value("${xxl.job.executor.address}")
    private String address;

    @Value("${xxl.job.executor.logpath}")
    private String logPath;

    @Value("${xxl.job.executor.logretentiondays}")
    private int logRetentionDays;

    @Value("${xxl.job.executor.excludedpackage}")
    private String excludedPackage;

    @Value("${xxl.job.executor.glueenabled:true}")
    private Boolean glueEnabled;

    @Bean
    public JobSpringExecutor jobExecutor() {
        logger.info(">>>>>>>>>>> hk-job config init.");
        JobSpringExecutor jobSpringExecutor = new JobSpringExecutor();
        jobSpringExecutor.setAdminAddresses(adminAddresses);
        jobSpringExecutor.setTimeout(timeout);
        jobSpringExecutor.setEnabled(enabled);
        jobSpringExecutor.setAppname(appname);
        jobSpringExecutor.setAccessToken(accessToken);
        jobSpringExecutor.setIp(ip);
        jobSpringExecutor.setPort(port);
        jobSpringExecutor.setAddress(address);
        jobSpringExecutor.setLogPath(logPath);
        jobSpringExecutor.setLogRetentionDays(logRetentionDays);
        jobSpringExecutor.setExcludedPackage(excludedPackage);
        jobSpringExecutor.setGlueEnabled(glueEnabled);

        return jobSpringExecutor;
    }

}